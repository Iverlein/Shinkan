package shinkan.app.ui.parent

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.iverlein.shinkan.R
import shinkan.app.admin.DeviceHold
import shinkan.app.ui.GameIcon
import shinkan.app.ui.gameLabel
import shinkan.core.Policy

/**
 * The games behind the Games door (SPEC §4.8, §8.2): every launchable package by
 * its icon and name, with a check to make it a game. A game is added at the end
 * of the list the child sees; one taken off leaves every budget that named it,
 * and a budget left with nothing to count goes with it.
 */
@Composable
fun GamesListPage(policy: Policy, hold: DeviceHold, onChange: (Policy) -> Unit) {
    val pm = LocalContext.current.packageManager
    val apps = remember {
        val launchable = hold.launchablePackages()
        (launchable + policy.games.filter { it !in launchable })
            .map { it to gameLabel(pm, it) }
            .sortedBy { it.second.lowercase() }
    }
    Text(stringResource(R.string.games_intro))
    Spacer(Modifier.height(12.dp))
    apps.forEach { (pkg, name) ->
        CheckRow(name, pkg in policy.games, leading = { GameIcon(pkg, 32.dp, modifier = Modifier.padding(end = 8.dp)) }) { on ->
            onChange(if (on) policy.copy(games = policy.games + pkg) else withoutGame(policy, pkg))
        }
    }
}

/** [policy] with the game [pkg] taken off its list and out of every budget. */
private fun withoutGame(policy: Policy, pkg: String): Policy = policy.copy(
    games = policy.games - pkg,
    plans = policy.plans.map { plan ->
        plan.copy(
            spans = plan.spans.map { span ->
                span.copy(
                    budgets = span.budgets.mapNotNull { b ->
                        val games = b.games - pkg
                        if (b.doors.isEmpty() && games.isEmpty()) null else b.copy(games = games)
                    },
                )
            },
        )
    },
)
