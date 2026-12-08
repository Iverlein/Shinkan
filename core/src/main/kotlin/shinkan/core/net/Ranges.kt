package shinkan.core.net

/**
 * The byte ranges the player fetches a stream in (SPEC §7.2). The platform paces
 * an open-ended request (`bytes=0-`) at about twice the stream's average bitrate,
 * too little to keep up through the denser parts of a video or to refill after a
 * seek, while a bounded range comes at the speed of the line (found 2026-12-08).
 * So a stream is asked for [CHUNK] bytes at a time, the next range opened as the
 * last one is read out, until the stream's end.
 *
 * One request for the bytes from [position] to [end] (exclusive; null while the
 * stream's length is unknown): [next] gives the length of each range to ask for,
 * [read] counts what came, [done] says whether a range that gave out was the last.
 */
class Ranges(position: Long, end: Long?, private val chunk: Long = CHUNK) {
    /** Where the next byte is read from. */
    var position: Long = position
        private set

    /** Where the request ends, exclusive; null while unknown. */
    var end: Long? = end
        private set

    private var asked = 0L
    private var got = 0L

    /** The length of the next range, from [position]: at most [chunk], 0 when nothing is left. */
    fun next(): Long {
        val e = end
        asked = if (e == null) chunk else minOf(chunk, e - position).coerceAtLeast(0)
        got = 0
        return asked
    }

    /** The first answer told the stream's [total] length (from its Content-Range); it ends the request where none was set. */
    fun total(total: Long?) {
        if (end == null && total != null) end = total
    }

    /** [n] bytes came from the range open. */
    fun read(n: Int) {
        position += n
        got += n
    }

    /** The range open gave out: true when the request has nothing more, false when the next range is to be opened. */
    fun done(): Boolean {
        val e = end
        // A range that brought less than asked was cut by the stream's own end.
        return got < asked || (e != null && position >= e)
    }

    companion object {
        /** Ten MiB a range, as yt-dlp takes YouTube's streams. */
        const val CHUNK: Long = 10L shl 20

        /** The total length in a Content-Range header (`bytes 0-1023/4096`); null when absent or unknown (`*`). */
        fun total(contentRange: String?): Long? =
            contentRange?.substringAfterLast('/', "")?.trim()?.toLongOrNull()
    }
}
