package shinkan.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.iverlein.shinkan.R
import shinkan.app.LauncherIcon
import shinkan.app.admin.DeviceHold
import shinkan.app.admin.PolicyStore
import shinkan.app.plan.PlanClock
import shinkan.app.ui.parent.AppsPage
import shinkan.app.ui.parent.BlocklistPage
import shinkan.app.ui.parent.SegmentsPage
import shinkan.app.ui.parent.problem
import shinkan.app.ui.parent.segmentsSummary
import shinkan.app.ui.parent.blocklistSummary
import shinkan.app.ui.parent.FormPage
import shinkan.app.ui.parent.GamesListPage
import shinkan.app.ui.parent.GrantDialog
import shinkan.app.ui.parent.GrantLines
import shinkan.app.ui.parent.PlansPage
import shinkan.app.ui.parent.RestrictionsPage
import shinkan.app.ui.parent.StartPage
import shinkan.app.ui.parent.TextPage
import shinkan.app.ui.parent.ThemePage
import shinkan.app.ui.parent.VolumesPage
import shinkan.core.Door
import shinkan.core.Mode
import shinkan.core.PlanState
import shinkan.core.Policy
import shinkan.core.PolicyText
import shinkan.core.Restriction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The three tabs of the parent door (SPEC §8.2). */
private enum class DoorTab(val title: Int) {
    NOW(R.string.tab_now),
    RULES(R.string.tab_rules),
    DEVICE(R.string.tab_device),
}

/** The sections of the policy (SPEC §8.2), each a page of its own, in the order of their tab. */
private enum class Section(val title: Int, val tab: DoorTab) {
    PLANS(R.string.section_plans, DoorTab.RULES),
    GAMES(R.string.section_games, DoorTab.RULES),
    APPS(R.string.section_apps, DoorTab.RULES),
    BLOCKLIST(R.string.section_blocklist, DoorTab.RULES),
    SEGMENTS(R.string.section_segments, DoorTab.RULES),
    BROWSER(R.string.section_browser, DoorTab.RULES),
    VOLUMES(R.string.section_volumes, DoorTab.RULES),
    FORM(R.string.section_form, DoorTab.DEVICE),
    RESTRICTIONS(R.string.section_restrictions, DoorTab.DEVICE),
    THEME(R.string.section_theme, DoorTab.DEVICE),
    TEXT(R.string.section_text, DoorTab.DEVICE),
    ;

    /** Whether the section means anything on [policy]'s form: the closed apps are the open device's alone (SPEC §4.1). */
    fun shown(policy: Policy): Boolean = this != APPS || policy.mode == Mode.OPEN
}

/**
 * The parent door (SPEC §8.2) in three tabs: *Now* (the battery, the day plan now
 * with its counters, the time given), *Rules* (what the child may use and when)
 * and *Device* (the form, the restrictions, the look, the policy as text,
 * *Release this device*); *Close* beside the title.
 *
 * Every change holds at once: checked by its own text ([PolicyText.problem], so
 * the editor and a pasted text meet one parser), stored and applied to the hold.
 * A change the parser refuses is not stored and the section says why. A changed
 * day plan takes over where the old one stood: the minutes used and a rest under
 * way in the span of this moment are measured by the new budgets
 * ([Policy.takeOver]). The theme is not part of the policy and is pinned at once.
 */
@Composable
fun ParentPage(
    hold: DeviceHold,
    store: PolicyStore,
    counted: PlanState,
    theme: ThemePin,
    onTheme: (ThemePin) -> Unit,
    onApplied: () -> Unit,
    onBack: () -> Unit,
    onRelease: () -> Unit,
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    var stored by remember { mutableStateOf(store.policy) }
    var tab by rememberSaveable { mutableStateOf(DoorTab.NOW) }
    var section by remember { mutableStateOf<Section?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    /** Checks [next] by its text, stores it and applies the hold; false, with the reason shown, when the parser refuses it. */
    fun commit(next: Policy): Boolean {
        val problem = PolicyText.problem(next)
        if (problem != null) {
            message = resources.getString(R.string.edit_problem, problem.line, resources.problem(problem.problem, problem.detail))
            return false
        }
        message = null
        val clean = PolicyText.parse(PolicyText.render(next))
        if (clean == store.policy) return true
        if (clean.plans != store.policy.plans) {
            // The use so far counted under the plan it was used under, then carried into the new one (SPEC §8.2).
            PlanClock.flush(context)
            val now = LocalDateTime.now()
            store.planState = clean.takeOver(store.policy, now, store.planState)
        }
        store.policy = clean
        stored = clean
        hold.apply()
        PlanClock.refresh(context)
        onApplied()
        return true
    }

    /** A change to the plan state from the *Now* tab: what was in use counted first, then [change], then the hold. */
    fun planNow(change: (Policy, LocalDateTime, PlanState) -> PlanState) {
        PlanClock.flush(context)
        val now = LocalDateTime.now()
        store.planState = change(store.policy, now, store.planState)
        hold.apply(now)
        PlanClock.refresh(context)
    }

    val open = section
    if (open != null) {
        BackHandler { section = null }
        Column(Modifier.verticalScroll(rememberScrollState())) {
            TextButton(onClick = { section = null }) { Text(stringResource(R.string.edit_back)) }
            Text(stringResource(open.title), style = MaterialTheme.typography.headlineSmall)
            message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            Spacer(Modifier.height(16.dp))
            val edit: (Policy) -> Unit = { commit(it) }
            when (open) {
                Section.FORM -> FormPage(stored, edit)
                Section.PLANS -> PlansPage(stored, edit)
                Section.APPS -> AppsPage(stored, hold, edit)
                Section.GAMES -> GamesListPage(stored, hold, edit)
                Section.VOLUMES -> VolumesPage(stored, edit)
                Section.BROWSER -> StartPage(stored, edit)
                Section.RESTRICTIONS -> RestrictionsPage(stored, edit)
                Section.BLOCKLIST -> BlocklistPage()
                Section.SEGMENTS -> SegmentsPage()
                Section.THEME -> ThemePage(theme, onTheme)
                Section.TEXT -> TextPage(stored, edit)
            }
            Spacer(Modifier.height(24.dp))
        }
        return
    }

    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.parent_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.door_close)) }
        }
        Spacer(Modifier.height(8.dp))
        PrimaryTabRow(selectedTabIndex = tab.ordinal, containerColor = MaterialTheme.colorScheme.background) {
            DoorTab.entries.forEach { t ->
                Tab(selected = t == tab, onClick = { tab = t }, text = { Text(stringResource(t.title)) })
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp)) {
            when (tab) {
                DoorTab.NOW -> {
                    BatteryLine()
                    Spacer(Modifier.height(16.dp))
                    PlanNow(
                        stored, counted,
                        // *Open now* (SPEC §8.2): the rests end, their budgets fill, the hold follows.
                        onOpenNow = { planNow { p, now, s -> p.openNow(now, p.resolve(now, s)) } },
                        // *Reset the counters* (SPEC §8.2): the seconds under way counted first, so they go with the rest.
                        onReset = { planNow { p, now, s -> p.resetUse(now, s) } },
                        // *Give time now* (SPEC §4.9): what was in use before the tap counted under the plan first.
                        onGive = { minutes -> planNow { p, now, s -> p.grant(now, s, minutes) } },
                        onEnd = { door -> planNow { p, now, s -> p.endGrant(now, s, door) } },
                    )
                }
                DoorTab.RULES, DoorTab.DEVICE -> {
                    Section.entries.filter { it.tab == tab && it.shown(stored) }.forEach { s ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    section = s
                                    message = null
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(stringResource(s.title), style = MaterialTheme.typography.titleSmall)
                            Text(summary(s, stored, theme), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (tab == DoorTab.DEVICE) {
                        Spacer(Modifier.height(24.dp))
                        IconChoice(store)
                        Spacer(Modifier.height(32.dp))
                        OutlinedButton(onClick = onRelease) {
                            Text(stringResource(R.string.release_button), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** One line under a section's name: what the policy holds there. */
@Composable
private fun summary(section: Section, policy: Policy, theme: ThemePin): String = when (section) {
    Section.FORM -> stringResource(if (policy.mode == Mode.CLOSED) R.string.summary_form_closed else R.string.summary_form_open)
    Section.PLANS -> if (policy.plans.isEmpty()) {
        stringResource(R.string.summary_plans_none)
    } else {
        pluralStringResource(R.plurals.summary_plans, policy.plans.size, policy.plans.size)
    }
    Section.APPS -> pluralStringResource(R.plurals.summary_apps, policy.closed.size, policy.closed.size)
    Section.GAMES -> if (policy.games.isEmpty()) {
        stringResource(R.string.summary_games_none)
    } else {
        pluralStringResource(R.plurals.summary_games, policy.games.size, policy.games.size)
    }
    Section.VOLUMES -> if (policy.volumes.isEmpty()) {
        stringResource(R.string.summary_volumes_none)
    } else {
        val parts = mutableListOf<String>()
        policy.volumes.forEach { (door, percent) -> parts += stringResource(R.string.summary_volume, stringResource(doorLabel(door)), percent) }
        parts.joinToString(", ")
    }
    Section.RESTRICTIONS -> if (policy.restrictions == Restriction.DEFAULT) {
        stringResource(R.string.summary_restrictions_default)
    } else {
        stringResource(R.string.summary_restrictions_count, policy.restrictions.size, Restriction.entries.size)
    }
    Section.BLOCKLIST -> blocklistSummary()
    Section.SEGMENTS -> segmentsSummary()
    Section.BROWSER -> policy.start ?: stringResource(R.string.start_summary_none)
    Section.THEME -> stringResource(theme.label)
    Section.TEXT -> stringResource(R.string.summary_text)
}

/**
 * The day plan's current span, what is left of its budgets, *Open now* during a rest and
 * *Reset the counters* once anything of the span is counted (SPEC §8.2, §4.7).
 */
@Composable
private fun PlanNow(
    policy: Policy,
    counted: PlanState,
    onOpenNow: () -> Unit,
    onReset: () -> Unit,
    onGive: (Map<Door, Int>) -> Unit,
    onEnd: (Door) -> Unit,
) {
    var giving by remember { mutableStateOf(false) }
    val now = LocalDateTime.now()
    val state = policy.resolve(now, counted)
    val span = state.day?.let { policy.planFor(it) }?.spans?.getOrNull(state.span)
    when {
        policy.plans.isEmpty() -> Text(stringResource(R.string.plan_none))
        span == null -> Text(stringResource(R.string.plan_done))
        else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.plan_now))
            SpanLine(span)
        }
    }
    policy.budgets(now, state).forEach { b ->
        val end = b.restEnd
        val left = b.left
        val words = when {
            b.restParent -> stringResource(R.string.plan_rest_parent)
            end != null -> stringResource(R.string.plan_rest_until, end.toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)))
            left != null -> stringResource(R.string.plan_left, (left + 59) / 60)
            else -> stringResource(R.string.home_depleted)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DoorMarks(b.budget.doors)
            GameMarks(b.budget.games)
            Text(words)
        }
    }
    // Time a parent gave, beside the budgets it lifts (SPEC §4.9).
    GrantLines(policy, state, onEnd)
    val grantable = policy.grantable
    if (state.uses.isNotEmpty() || grantable.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        // A row that wraps: the buttons in Russian are wider than a phone.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.resting) Button(onClick = onOpenNow) { Text(stringResource(R.string.plan_open_now)) }
            if (state.uses.isNotEmpty()) OutlinedButton(onClick = onReset) { Text(stringResource(R.string.plan_reset)) }
            if (grantable.isNotEmpty()) OutlinedButton(onClick = { giving = true }) { Text(stringResource(R.string.grant_give_now)) }
        }
    }
    if (giving) {
        GrantDialog(policy, grantable, onDismiss = { giving = false }) {
            giving = false
            onGive(it)
        }
    }
}

/** The launcher icon (SPEC §8.5): each shown as the launcher's round mask shows it. */
@Composable
private fun IconChoice(store: PolicyStore) {
    var chosen by remember { mutableStateOf(LauncherIcon.chosen(store)) }
    Text(stringResource(R.string.parent_icon), style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    // Equal columns: a long name in one language must not squeeze another into broken words.
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        LauncherIcon.entries.forEach { icon ->
            val selected = icon == chosen
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(selected = selected, role = Role.RadioButton) {
                        store.icon = icon.key
                        chosen = icon
                    }
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val ring = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.paper))
                        .border(if (selected) 2.dp else 1.dp, ring, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    // An adaptive icon shows the middle 66 of its 108 units: draw the foreground larger than the circle.
                    Image(painterResource(icon.foreground), contentDescription = null, Modifier.requiredSize(92.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(stringResource(icon.label), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.parent_icon_hint), style = MaterialTheme.typography.bodySmall)
}
