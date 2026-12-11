package shinkan.app.player

import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.linkhandler.LinkHandler
import org.schabi.newpipe.extractor.services.youtube.ItagItem
import org.schabi.newpipe.extractor.services.youtube.YoutubeParsingHelper
import org.schabi.newpipe.extractor.services.youtube.extractors.YoutubeStreamExtractor
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.Stream
import org.schabi.newpipe.extractor.stream.VideoStream
import org.json.JSONObject
import java.io.IOException

/**
 * The platform's iOS producer client (SPEC §7.2): the streams of a video made for kids.
 * The visionOS client, the extractor's one source of separate pictures and sounds,
 * is answered "This video is not available" for every video made for kids since
 * 2026-12-11, and so is the Android VR one; the iOS producer client is answered with
 * H.264 pictures up to 1080p and AAC sound, served to the end without a
 * proof-of-origin token and without the platform's player script (found 2026-12-11,
 * the client yt-dlp falls back to for the same refusal). When the platform closes
 * this door too, this is the one file to rebuild.
 */
object Producer {
    private const val NAME = "IOS_PRODUCER"
    private const val ID = "92"
    private const val VERSION = "0.147.945"
    const val USER_AGENT = "com.google.ios.youtubeproducer/$VERSION (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"
    private const val PLAYER = "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false"
    private val OWN = Regex("[?&]c=$NAME(&|$)")

    class Streams(val videos: List<VideoStream>, val sounds: List<AudioStream>) {
        companion object {
            val NONE = Streams(emptyList(), emptyList())
        }
    }

    /** Whether a stream address is this client's: it names its client in `c=`. */
    fun isOwn(url: String): Boolean = OWN.containsMatchIn(url)

    /** The video's separate pictures and sounds as this client is given them; none when it is refused. */
    fun fetch(videoId: String): Streams {
        val localization = NewPipe.getPreferredLocalization()
        val client = JSONObject()
            .put("clientName", NAME)
            .put("clientVersion", VERSION)
            .put("deviceMake", "Apple")
            .put("deviceModel", "iPhone16,2")
            .put("osName", "iPhone")
            .put("osVersion", "18.3.2.22D82")
            .put("hl", localization.localizationCode)
            .put("gl", NewPipe.getPreferredContentCountry().countryCode)
        val body = JSONObject()
            .put("context", JSONObject().put("client", client))
            .put("videoId", videoId)
            .put("contentCheckOk", true)
            .put("racyCheckOk", true)
            .toString()
        val headers = mapOf(
            "User-Agent" to listOf(USER_AGENT),
            "X-YouTube-Client-Name" to listOf(ID),
            "X-YouTube-Client-Version" to listOf(VERSION),
        )
        val response = NewPipe.getDownloader().postWithContentTypeJson(PLAYER, headers, body.toByteArray(), localization)
        if (response.responseCode() != 200) throw IOException("$NAME player: HTTP ${response.responseCode()}")
        return parse(JSONObject(response.responseBody()), videoId)
    }

    /** The answer's separate streams with addresses; none when it is not this video's or not playable. */
    fun parse(answer: JSONObject, videoId: String): Streams {
        if (answer.optJSONObject("playabilityStatus")?.optString("status") != "OK") return Streams.NONE
        if (answer.optJSONObject("videoDetails")?.optString("videoId") != videoId) return Streams.NONE
        val videos = mutableListOf<VideoStream>()
        val sounds = mutableListOf<AudioStream>()
        val formats = answer.optJSONObject("streamingData")?.optJSONArray("adaptiveFormats") ?: return Streams.NONE
        for (i in 0 until formats.length()) {
            val format = formats.optJSONObject(i) ?: continue
            val url = format.optString("url").ifEmpty { null } ?: continue
            val number = format.optInt("itag", -1)
            if (!ItagItem.isSupported(number)) continue
            val itag = item(number, format)
            val type = format.optString("mimeType")
            when {
                type.startsWith("video/") -> videos += VideoStream.Builder()
                    .setId(number.toString())
                    .setContent(url, true)
                    .setMediaFormat(itag.mediaFormat)
                    .setDeliveryMethod(DeliveryMethod.PROGRESSIVE_HTTP)
                    .setIsVideoOnly(true)
                    .setResolution(format.optString("qualityLabel").ifEmpty { "${itag.height}p" })
                    .setItagItem(itag)
                    .build()
                type.startsWith("audio/") -> sounds += AudioStream.Builder()
                    .setId(number.toString())
                    .setContent(url, true)
                    .setMediaFormat(itag.mediaFormat)
                    .setDeliveryMethod(DeliveryMethod.PROGRESSIVE_HTTP)
                    .setAverageBitrate(format.optInt("averageBitrate", format.optInt("bitrate")) / 1000)
                    .setItagItem(itag)
                    .build()
            }
        }
        return Streams(videos, sounds)
    }

    /** The extractor's description of an itag, filled in from the answer as the extractor fills its own. */
    private fun item(number: Int, format: JSONObject): ItagItem = ItagItem.getItag(number).apply {
        bitrate = format.optInt("bitrate")
        width = format.optInt("width")
        height = format.optInt("height")
        format.optInt("fps").takeIf { it > 0 }?.let { fps = it }
        format.optJSONObject("initRange")?.let {
            initStart = it.optString("start").toIntOrNull() ?: -1
            initEnd = it.optString("end").toIntOrNull() ?: -1
        }
        format.optJSONObject("indexRange")?.let {
            indexStart = it.optString("start").toIntOrNull() ?: -1
            indexEnd = it.optString("end").toIntOrNull() ?: -1
        }
        quality = format.optString("quality")
        codec = format.optString("mimeType").substringAfter("codecs=\"", "").substringBefore('"')
        contentLength = format.optString("contentLength").toLongOrNull() ?: -1
        approxDurationMs = format.optString("approxDurationMs").toLongOrNull() ?: -1
        format.optString("audioSampleRate").toIntOrNull()?.let { sampleRate = it }
        format.optInt("audioChannels").takeIf { it > 0 }?.let { audioChannels = it }
    }

    /**
     * The extractor's YouTube stream extractor with this client's streams added when the
     * visionOS client gave no picture alone or no sound (SPEC §7.2). The streams of the
     * iOS and Android clients the extractor offers in their place stop with 403 after
     * the first megabytes, so they do not count. Asked for once per video, and only then.
     */
    class Fallback(handler: LinkHandler) : YoutubeStreamExtractor(ServiceList.YouTube, handler) {
        private val own by lazy {
            runCatching { fetch(id) }.getOrElse {
                if (io.github.iverlein.shinkan.BuildConfig.DEBUG) android.util.Log.w("Player", "$NAME failed: $it")
                Streams.NONE
            }
        }

        private fun fromVisionOs(streams: List<Stream>) =
            streams.any { it.isUrl && YoutubeParsingHelper.isVisionOsStreamingUrl(it.content) }

        override fun getVideoOnlyStreams(): List<VideoStream> {
            val theirs = runCatching { super.getVideoOnlyStreams() }.getOrDefault(emptyList())
            return if (fromVisionOs(theirs)) theirs else theirs + own.videos
        }

        override fun getAudioStreams(): List<AudioStream> {
            val theirs = runCatching { super.getAudioStreams() }.getOrDefault(emptyList())
            return if (fromVisionOs(theirs)) theirs else theirs + own.sounds
        }
    }
}
