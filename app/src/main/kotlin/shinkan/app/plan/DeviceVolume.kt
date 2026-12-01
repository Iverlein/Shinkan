package shinkan.app.plan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import shinkan.app.admin.PolicyStore
import shinkan.core.Volume

/**
 * The open device's ceiling (SPEC §4.6): one for the whole device, since no policy
 * says which app is in front, and a clamp, since no policy stops the change. The
 * filter's foreground service registers this for as long as it runs. The broadcast
 * is the platform's own, unnamed in its public API, and the only word of a change.
 */
class DeviceVolume : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (isMusic(intent)) clamp(context)
    }

    companion object {
        private const val CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        private const val EXTRA_STREAM = "android.media.EXTRA_VOLUME_STREAM_TYPE"

        val filter = IntentFilter(CHANGED)

        /** Whether a [CHANGED] broadcast is about the media stream. */
        fun isMusic(intent: Intent): Boolean = intent.getIntExtra(EXTRA_STREAM, -1) == AudioManager.STREAM_MUSIC

        /** Brings the media stream down to the device's ceiling, when there is one and it is above. */
        fun clamp(context: Context) = clamp(context, PolicyStore(context).policy.deviceCeiling)

        /**
         * A ceiling of [percent] held while something other than the keys of a door may
         * move the stream (SPEC §4.6): the stream brought down now and after every change,
         * until the returned receiver is given to [unwatch]. A door holds it while in
         * front (a headset's buttons), a game's session for as long as it runs (§4.8).
         */
        fun watch(context: Context, percent: Int): BroadcastReceiver {
            clamp(context, percent)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    if (isMusic(intent)) clamp(context, percent)
                }
            }
            context.applicationContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            return receiver
        }

        fun unwatch(context: Context, receiver: BroadcastReceiver) {
            runCatching { context.applicationContext.unregisterReceiver(receiver) }
        }

        /** Brings the media stream down to a ceiling of [percent], when there is one and it is above. */
        fun clamp(context: Context, percent: Int?) {
            percent ?: return
            val audio = context.getSystemService(AudioManager::class.java)
            val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            val allowed = Volume.opening(current, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC), percent)
            if (allowed != current) audio.setStreamVolume(AudioManager.STREAM_MUSIC, allowed, 0)
        }
    }
}
