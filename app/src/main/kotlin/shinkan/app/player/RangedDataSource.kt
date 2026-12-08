package shinkan.app.player

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import shinkan.core.net.Ranges

/**
 * A stream fetched in bounded ranges (SPEC §7.2, [Ranges]): Media3 asks for a
 * stream from a position to its end, which the platform paces at about twice the
 * stream's bitrate; this asks [upstream] for one range of [Ranges.CHUNK] at a time
 * and opens the next as the last one is read out, so the player sees one stream.
 */
@UnstableApi
class RangedDataSource(private val upstream: DataSource) : DataSource {
    private var spec: DataSpec? = null
    private var ranges: Ranges? = null
    private var open = false

    override fun addTransferListener(transferListener: TransferListener) = upstream.addTransferListener(transferListener)

    override fun open(dataSpec: DataSpec): Long {
        val end = if (dataSpec.length == C.LENGTH_UNSET.toLong()) null else dataSpec.position + dataSpec.length
        val ranges = Ranges(dataSpec.position, end)
        spec = dataSpec
        this.ranges = ranges
        openNext(dataSpec, ranges)
        ranges.total(Ranges.total(header("Content-Range")))
        return ranges.end?.let { it - dataSpec.position } ?: C.LENGTH_UNSET.toLong()
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        val spec = spec ?: return C.RESULT_END_OF_INPUT
        val ranges = ranges ?: return C.RESULT_END_OF_INPUT
        while (true) {
            if (!open) return C.RESULT_END_OF_INPUT
            val n = upstream.read(buffer, offset, length)
            if (n != C.RESULT_END_OF_INPUT) {
                ranges.read(n)
                return n
            }
            if (ranges.done()) return C.RESULT_END_OF_INPUT
            upstream.close()
            openNext(spec, ranges)
        }
    }

    private fun openNext(spec: DataSpec, ranges: Ranges) {
        val length = ranges.next()
        open = length > 0
        if (open) upstream.open(spec.subrange(ranges.position - spec.position, length))
    }

    private fun header(name: String): String? =
        upstream.responseHeaders.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()

    override fun getUri(): Uri? = upstream.uri

    override fun getResponseHeaders(): Map<String, List<String>> = upstream.responseHeaders

    override fun close() {
        spec = null
        ranges = null
        open = false
        upstream.close()
    }

    class Factory(private val upstream: DataSource.Factory) : DataSource.Factory {
        override fun createDataSource(): DataSource = RangedDataSource(upstream.createDataSource())
    }
}
