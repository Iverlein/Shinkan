package shinkan.app.plan

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.graphics.PixelFormat
import android.media.AudioManager
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import shinkan.app.admin.PolicyStore
import shinkan.app.ui.DoorVolume
import shinkan.app.ui.ShinkanTheme
import shinkan.app.ui.ThemePin
import shinkan.app.ui.VolumeBar
import shinkan.core.Volume

/**
 * The volume keys of a game's session (SPEC §4.6, §2.2). A game is another app, so
 * its keys never reach Shinkan's activity, and the system's panel they bring up has
 * a slider that passes the ceiling. This accessibility service filters key events
 * (`flagRequestFilterKeyEvents`) and does nothing else: no events, no window
 * content. While a session runs ([GameSession.game]) and the policy has a games
 * ceiling, it takes the two volume keys before the game and the system see them,
 * steps the media stream itself as a door does, never above the ceiling, and shows
 * the doors' own bar over the game in a window of its own
 * (`TYPE_ACCESSIBILITY_OVERLAY`, neither focusable nor touchable). Every other key,
 * and every key outside a session, passes untouched. With the service off the
 * session's clamp ([DeviceVolume.watch]) still holds.
 */
class GameKeys : AccessibilityService() {
    private var bar: ComposeView? = null
    private var owner: BarOwner? = null

    override fun onServiceConnected() {
        running = this
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        hideBar()
        running = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val up = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP
        if (!up && event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) return false
        if (GameSession.game == null) return false
        val ceiling = PolicyStore(this).policy.gameCeiling ?: return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            val audio = getSystemService(AudioManager::class.java)
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val next = Volume.step(audio.getStreamVolume(AudioManager.STREAM_MUSIC), max, ceiling, up)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
            showBar()
            DoorVolume.show(next, Volume.ceiling(ceiling, max))
        }
        return true
    }

    private fun showBar() {
        if (bar != null) return
        val owner = BarOwner().also { owner = it }
        val dark = ThemePin.of(PolicyStore(this).theme)
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent { ShinkanTheme(dark.dark(isSystemInDarkTheme())) { VolumeBar() } }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            x = (16 * resources.displayMetrics.density).toInt()
        }
        getSystemService(WindowManager::class.java).addView(view, params)
        bar = view
    }

    private fun hideBar() {
        bar?.let { runCatching { getSystemService(WindowManager::class.java).removeView(it) } }
        owner?.destroy()
        bar = null
        owner = null
    }

    /** The lifecycle and saved state a ComposeView needs outside an activity. */
    private class BarOwner : SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val saved = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = saved.savedStateRegistry

        init {
            saved.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun destroy() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }

    companion object {
        @Volatile
        private var running: GameKeys? = null

        /** Takes the bar off the screen as a session ends. */
        fun sessionEnded() {
            running?.let { it.bar?.post { it.hideBar() } }
        }

        /** Whether the parent has turned the service on (Settings, Accessibility). */
        fun enabled(context: Context): Boolean {
            val me = ComponentName(context, GameKeys::class.java).flattenToString()
            val on = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            return on.split(':').any { it.equals(me, ignoreCase = true) }
        }
    }
}
