package shinkan.app.ui.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.iverlein.shinkan.R
import shinkan.app.ui.DoorMarks
import shinkan.app.ui.clock
import shinkan.app.ui.doorLabel
import shinkan.app.ui.doorMark
import shinkan.core.Door
import shinkan.core.Mode
import shinkan.core.PlanState
import shinkan.core.Policy

/** The longest time a parent may give a door at once: a day. */
private const val MAX_GRANT_MINUTES = 24 * 60

/**
 * The time a parent gave that still runs (SPEC §4.9, §8.2), a line per door as the
 * budgets' lines: its mark, until when, and *End*. [state] is resolved.
 */
@Composable
fun GrantLines(policy: Policy, state: PlanState, onEnd: (Door) -> Unit) {
    policy.grantable.filter { it in state.grants }.forEach { door ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DoorMarks(setOf(door))
            Text(stringResource(R.string.grant_until, clock(state.grants.getValue(door))), Modifier.weight(1f, fill = false))
            TextButton(onClick = { onEnd(door) }) { Text(stringResource(R.string.grant_end)) }
        }
    }
}

/**
 * *Give time now*: every door this form's plan can shut ([doors]), each checked on
 * its own with its own minutes; [onGive] gets the checked ones.
 */
@Composable
fun GrantDialog(policy: Policy, doors: List<Door>, onDismiss: () -> Unit, onGive: (Map<Door, Int>) -> Unit) {
    var chosen by remember { mutableStateOf(emptySet<Door>()) }
    var minutes by remember { mutableStateOf(doors.associateWith { "30" }) }
    val parsed = chosen.associateWith { minutes.getValue(it).trim().toIntOrNull()?.takeIf { m -> m in 1..MAX_GRANT_MINUTES } }
    val bad = parsed.values.any { it == null }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.grant_give_now)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // On the open device the screen's own budget covers every door: only its grant lifts it.
                val hint = if (policy.mode == Mode.OPEN) R.string.grant_hint_open else R.string.grant_hint
                Text(stringResource(hint), style = MaterialTheme.typography.bodyMedium)
                doors.forEach { door ->
                    CheckRow(stringResource(doorLabel(door)), door in chosen, doorMark(door)) { on -> chosen = if (on) chosen + door else chosen - door }
                    if (door in chosen) {
                        NumberField(stringResource(R.string.grant_minutes), minutes.getValue(door), Modifier.fillMaxWidth().padding(start = 40.dp)) {
                            minutes = minutes + (door to it)
                        }
                    }
                }
                if (bad) Text(stringResource(R.string.grant_bad_minutes, MAX_GRANT_MINUTES), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(enabled = chosen.isNotEmpty() && !bad, onClick = { onGive(parsed.mapValues { it.value!! }) }) {
                Text(stringResource(R.string.grant_give))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.edit_cancel)) } },
    )
}
