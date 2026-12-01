package shinkan.app.plan

import android.app.Activity
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import shinkan.app.admin.DeviceHold
import shinkan.app.admin.PolicyStore
import java.time.LocalDateTime

/**
 * A game played from the Games door (SPEC §4.8). A game is suspended but while
 * its session runs. [start] makes the game the one other package lock task may
 * hold (`setLockTaskPackages`, through [DeviceHold.apply]), resumes it, pins the
 * task on the open device too, and opens the game in a task of its own: with no
 * home, no recents and no status bar in lock task the child leaves the game only
 * by Back, into Shinkan, which ends the session ([end]). The session's time is
 * the game's use, counted by [PlanClock]. When the plan shuts the game, the
 * hold takes it out of lock task, the system ends its task, and the session
 * ends as Shinkan comes back. Kept in memory alone: a session does not outlive
 * Shinkan's process, and the hold applied after it suspends the game again.
 *
 * The game's keys are its own, so the games ceiling (`volume games`, SPEC §4.6) is
 * held for the session by the clamp of [DeviceVolume.watch]: the stream brought
 * down as the game opens and pulled back after every change until the session ends.
 */
object GameSession {
    /** The package of the game being played, or null. */
    @Volatile
    var game: String? = null
        private set

    /** The clamp of the session's ceiling, while one runs. */
    private var volume: BroadcastReceiver? = null

    /** Starts a session of [pkg] from [activity], Shinkan's own; false when the plan keeps the game shut or it cannot be opened. */
    fun start(activity: Activity, pkg: String): Boolean {
        val store = PolicyStore(activity)
        val policy = store.policy
        val now = LocalDateTime.now()
        if (!policy.gameOpenAt(pkg, now, policy.resolve(now, store.planState))) return false
        val launch = activity.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        PlanClock.flush(activity)
        game = pkg
        policy.gameCeiling?.let { volume = DeviceVolume.watch(activity, it) }
        // The game resumed and permitted in lock task, then counted from now.
        DeviceHold(activity).apply(now)
        if (activity.getSystemService(ActivityManager::class.java).lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
            runCatching { activity.startLockTask() }.onFailure { Log.w(TAG, "lock task not started: $it") }
        }
        return try {
            activity.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            PlanClock.watch(activity)
            true
        } catch (e: Exception) {
            Log.w(TAG, "game not opened: $e")
            end(activity)
            false
        }
    }

    /** Ends the session under way, if any: its seconds counted, the game suspended and out of lock task again. */
    fun end(context: Context) {
        if (game == null) return
        PlanClock.flush(context)
        game = null
        volume?.let { DeviceVolume.unwatch(context, it) }
        volume = null
        GameKeys.sessionEnded()
        DeviceHold(context.applicationContext).apply()
    }

    private const val TAG = "GameSession"
}
