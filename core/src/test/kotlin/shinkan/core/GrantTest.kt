package shinkan.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.LocalTime

/** Time a parent gives a door now, on the wall clock, on top of the day plan (SPEC §4.9). */
class GrantTest {
    private val closed = PolicyText.parse(
        """
        mode closed
        plan mon,tue,wed,thu,fri
          06:00-10:00 browser player
          12:00-14:00 player 30
          15:00-19:00 browser 30 player 60 rest 30
        """.trimIndent(),
    )

    // 2026-11-02 is a Monday.
    private fun at(day: Int, time: String) = LocalDateTime.of(2026, 11, day, 0, 0).with(LocalTime.parse(time))

    /** Uses [use] for [minutes] from [start], a minute at a time, as the app's counter would. */
    private fun use(p: Policy, start: LocalDateTime, state: PlanState, use: InUse, minutes: Int): PlanState {
        var s = state
        for (m in 1..minutes) s = p.count(start.plusMinutes(m.toLong()), s, use, 60)
        return s
    }

    private fun door(d: Door) = InUse(setOf(d))

    @Test fun `a grant opens a door outside every span, and closes it at its end`() {
        val s = closed.grant(at(2, "11:00"), PlanState(), mapOf(Door.PLAYER to 30))
        assertEquals(setOf(Door.PLAYER), closed.openAt(at(2, "11:00"), s))
        assertEquals(setOf(Door.PLAYER), closed.openAt(at(2, "11:29"), s))
        assertEquals(emptySet<Door>(), closed.openAt(at(2, "11:30"), s))
        assertEquals(at(2, "11:30"), closed.nextChange(at(2, "11:00"), s))
        assertEquals(at(2, "11:30"), closed.grantedUntil(Door.PLAYER, at(2, "11:10"), s))
        assertNull(closed.grantedUntil(Door.PLAYER, at(2, "11:30"), s))
    }

    @Test fun `each door has its own minutes`() {
        val s = closed.grant(at(2, "11:00"), PlanState(), mapOf(Door.BROWSER to 10, Door.PLAYER to 40))
        assertEquals(setOf(Door.BROWSER, Door.PLAYER), closed.openAt(at(2, "11:05"), s))
        assertEquals(setOf(Door.PLAYER), closed.openAt(at(2, "11:10"), s))
        assertEquals(emptySet<Door>(), closed.openAt(at(2, "11:40"), s))
    }

    @Test fun `a grant during a rest opens the door and the rest runs on by the clock`() {
        val start = at(2, "15:00")
        val spent = use(closed, start, closed.resolve(start, PlanState()), door(Door.PLAYER), 60)
        assertEquals(setOf(Door.BROWSER), closed.openAt(at(2, "16:05"), spent))
        val s = closed.grant(at(2, "16:05"), spent, mapOf(Door.PLAYER to 15))
        assertEquals(setOf(Door.BROWSER, Door.PLAYER), closed.openAt(at(2, "16:05"), s))
        // The grant ends before the rest does: the door rests again until 16:30.
        assertEquals(setOf(Door.BROWSER), closed.openAt(at(2, "16:20"), s))
        assertEquals(setOf(Door.BROWSER, Door.PLAYER), closed.openAt(at(2, "16:30"), s))
    }

    @Test fun `granted time is not counted by the plan's budgets`() {
        val start = at(2, "12:00")
        val s = closed.grant(start, closed.resolve(start, PlanState()), mapOf(Door.PLAYER to 20))
        val after = use(closed, start, s, door(Door.PLAYER), 20)
        assertEquals(1800L, closed.budgetLeft(at(2, "12:20"), after, Door.PLAYER))
        // From the grant's end the budget counts again.
        val later = use(closed, at(2, "12:20"), after, door(Door.PLAYER), 10)
        assertEquals(1200L, closed.budgetLeft(at(2, "12:30"), later, Door.PLAYER))
    }

    @Test fun `seconds across a grant's end count from that end alone`() {
        val s = closed.grant(at(2, "12:00"), closed.resolve(at(2, "12:00"), PlanState()), mapOf(Door.PLAYER to 20))
        // One report of ten minutes at 12:25, begun at 12:15: five of them inside the grant.
        val after = closed.count(at(2, "12:25"), s, Door.PLAYER, 600)
        assertEquals(1500L, closed.budgetLeft(at(2, "12:25"), after, Door.PLAYER))
    }

    @Test fun `a grant of one door leaves the others counted`() {
        val start = at(2, "15:00")
        val s = closed.grant(start, closed.resolve(start, PlanState()), mapOf(Door.PLAYER to 60))
        val after = use(closed, start, s, door(Door.BROWSER), 10)
        assertEquals(1200L, closed.budgetLeft(at(2, "15:10"), after, Door.BROWSER))
    }

    @Test fun `a grant ended by a parent gives the door back to the plan`() {
        val s = closed.grant(at(2, "11:00"), PlanState(), mapOf(Door.PLAYER to 30, Door.BROWSER to 30))
        val ended = closed.endGrant(at(2, "11:10"), s, Door.PLAYER)
        assertEquals(setOf(Door.BROWSER), closed.openAt(at(2, "11:10"), ended))
    }

    @Test fun `a grant given again replaces the one running`() {
        val s = closed.grant(at(2, "11:00"), PlanState(), mapOf(Door.PLAYER to 30))
        val again = closed.grant(at(2, "11:20"), s, mapOf(Door.PLAYER to 5))
        assertEquals(at(2, "11:25"), closed.grantedUntil(Door.PLAYER, at(2, "11:20"), again))
    }

    @Test fun `a grant across midnight outlives the plan day`() {
        val s = closed.grant(at(2, "23:50"), PlanState(), mapOf(Door.BROWSER to 30))
        assertEquals(setOf(Door.BROWSER), closed.openAt(at(3, "00:10"), s))
        assertEquals(emptySet<Door>(), closed.openAt(at(3, "00:20"), s))
    }

    @Test fun `the Games door's grant opens every game past its own budget, and counts none`() {
        val p = PolicyText.parse(
            """
            plan mon
              10:00-18:00 browser,player,games 45 rest 30 games 20 com.a.puzzle 10
            game com.a.puzzle
            game com.b.blocks
            """.trimIndent(),
        )
        val start = at(2, "10:00")
        val spent = use(p, start, p.resolve(start, PlanState()), p.gameUse("com.a.puzzle"), 10)
        assertFalse(p.gameOpenAt("com.a.puzzle", at(2, "10:10"), spent))
        val s = p.grant(at(2, "10:10"), spent, mapOf(Door.GAMES to 15))
        assertTrue(p.gameOpenAt("com.a.puzzle", at(2, "10:10"), s))
        val after = use(p, at(2, "10:10"), s, p.gameUse("com.b.blocks"), 15)
        // The games' twenty still has the ten the puzzle left, the forty-five its thirty-five.
        assertEquals(600L, p.budgetLeft(at(2, "10:25"), after, InUse(setOf(Door.GAMES), "com.b.blocks")))
        assertEquals(2100L, p.budgetLeft(at(2, "10:25"), after, Door.BROWSER))
        assertFalse(p.gameOpenAt("com.a.puzzle", at(2, "10:25"), after))
    }

    private val open = PolicyText.parse(
        """
        mode open
        plan mon
          10:00-19:00 device 60 rest 30
        """.trimIndent(),
    )

    @Test fun `on the open device the screen's grant ends the pin of its rest and is not counted`() {
        val start = at(2, "10:00")
        val resting = use(open, start, open.resolve(start, PlanState()), door(Door.DEVICE), 60)
        assertTrue(open.pinnedAt(at(2, "11:05"), resting))
        val s = open.grant(at(2, "11:05"), resting, mapOf(Door.DEVICE to 10))
        assertFalse(open.pinnedAt(at(2, "11:05"), s))
        assertFalse(open.deviceRestingAt(at(2, "11:05"), s))
        assertEquals(setOf(Door.BROWSER, Door.PLAYER), open.doorsAt(at(2, "11:05"), s))
        assertTrue(open.pinnedAt(at(2, "11:15"), s))
    }

    @Test fun `on the open device a door's grant does not lift the screen's rest`() {
        val start = at(2, "10:00")
        val resting = use(open, start, open.resolve(start, PlanState()), door(Door.DEVICE), 60)
        val s = open.grant(at(2, "11:05"), resting, mapOf(Door.PLAYER to 10))
        assertTrue(open.pinnedAt(at(2, "11:05"), s))
        assertEquals(emptySet<Door>(), open.doorsAt(at(2, "11:05"), s))
    }

    @Test fun `on the open device a budget used up gives way to the screen's grant`() {
        val p = PolicyText.parse("mode open\nplan mon\n  10:00-19:00 device 60")
        val start = at(2, "10:00")
        val spent = use(p, start, p.resolve(start, PlanState()), door(Door.DEVICE), 60)
        assertTrue(p.depletedAt(at(2, "11:05"), spent))
        val s = p.grant(at(2, "11:05"), spent, mapOf(Door.DEVICE to 30))
        assertFalse(p.depletedAt(at(2, "11:05"), s))
        assertTrue(p.depletedAt(at(2, "11:35"), s))
    }

    @Test fun `the doors a parent may give time to`() {
        assertEquals(listOf(Door.BROWSER, Door.PLAYER), closed.grantable)
        assertEquals(listOf(Door.DEVICE, Door.BROWSER, Door.PLAYER, Door.GAMES), open.copy(games = listOf("com.a.puzzle")).grantable)
        assertEquals(emptyList<Door>(), Policy().grantable)
    }

    @Test fun `a grant is stored and read back, and an edited plan keeps it`() {
        val s = closed.grant(at(2, "12:00"), PlanState(), mapOf(Door.PLAYER to 30, Door.BROWSER to 5))
        val text = PolicyText.renderState(s)
        assertEquals("day=2026-11-02 span=1 g-browser=2026-11-02T12:05 g-player=2026-11-02T12:30", text)
        assertEquals(s, PolicyText.parseState(text))
        val edited = PolicyText.parse(PolicyText.render(closed).replace("player 30", "player 45"))
        assertEquals(s.grants, edited.takeOver(closed, at(2, "12:04"), s).grants)
        // A grant past its end is not carried.
        assertEquals(setOf(Door.PLAYER), edited.takeOver(closed, at(2, "12:10"), s).grants.keys)
    }
}
