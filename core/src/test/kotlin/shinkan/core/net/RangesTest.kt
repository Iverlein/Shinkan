package shinkan.core.net

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RangesTest {
    /** Reads a stream of [size] bytes from [from] through [Ranges] as the player's data source does; the ranges asked for. */
    private fun fetch(size: Long, from: Long, length: Long?, chunk: Long, knownTotal: Boolean = true): List<LongRange> {
        val ranges = Ranges(from, length?.let { from + it }, chunk)
        val asked = mutableListOf<LongRange>()
        fun open(): Long {
            val n = ranges.next()
            val served = minOf(n, size - ranges.position).coerceAtLeast(0)
            asked += ranges.position until ranges.position + n
            return served
        }
        var left = open()
        if (knownTotal) ranges.total(size)
        while (true) {
            if (left > 0) {
                val n = minOf(left, 3000L).toInt()
                ranges.read(n)
                left -= n
                continue
            }
            if (ranges.done()) break
            left = open()
        }
        assertEquals(length?.let { from + it } ?: size, ranges.position)
        return asked
    }

    @Test fun `an open request is asked for in bounded ranges to the stream's end`() {
        assertEquals(listOf(0L until 10_000L, 10_000L until 20_000L, 20_000L until 25_000L), fetch(25_000, 0, null, 10_000))
    }

    @Test fun `a request from the middle starts there`() {
        assertEquals(listOf(12_345L until 22_345L, 22_345L until 25_000L), fetch(25_000, 12_345, null, 10_000))
    }

    @Test fun `a bounded request never asks past its end`() {
        assertEquals(listOf(100L until 4_100L, 4_100L until 5_100L), fetch(25_000, 100, 5_000, 4_000))
    }

    @Test fun `without a total the stream ends at the first range cut short`() {
        assertEquals(listOf(0L until 10_000L, 10_000L until 20_000L, 20_000L until 30_000L), fetch(25_000, 0, null, 10_000, knownTotal = false))
    }

    @Test fun `a stream that is a whole number of ranges ends without an empty one`() {
        assertEquals(listOf(0L until 10_000L, 10_000L until 20_000L), fetch(20_000, 0, null, 10_000))
    }

    @Test fun `a range that gave out before its end is not the last`() {
        val ranges = Ranges(0, null, 10)
        assertEquals(10, ranges.next())
        ranges.total(100)
        ranges.read(10)
        assertFalse(ranges.done())
        assertEquals(10, ranges.next())
        ranges.read(4)
        assertTrue(ranges.done())
    }

    @Test fun `the total is read from a Content-Range`() {
        assertEquals(221_841_618L, Ranges.total("bytes 0-221841617/221841618"))
        assertNull(Ranges.total("bytes 0-99/*"))
        assertNull(Ranges.total(null))
        assertNull(Ranges.total("garbage"))
    }
}
