package shinkan.app.ui

import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.iverlein.shinkan.R
import kotlinx.coroutines.delay
import shinkan.app.admin.PolicyStore
import shinkan.core.Door
import shinkan.core.PlanState
import java.time.Duration
import java.time.LocalDateTime

/**
 * Behind the Games door (SPEC §4.8, §8.1): each game of the policy that is on the
 * device, by its own icon and name, with what is left of its budget, or greyed with
 * when it opens. A tap starts its session ([onPlay]); Back and *Close* return to
 * the home. Nothing counts here: a game's time is its session's.
 */
@Composable
fun GamesPage(store: PolicyStore, counted: PlanState, onPlay: (String) -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val policy = remember(now, counted) { store.policy }
    val state = policy.resolve(now, counted)
    val pm = LocalContext.current.packageManager
    val games = remember(policy.games) { policy.games.filter { installed(pm, it) } }

    LaunchedEffect(now) {
        val next = policy.nextChange(now, state)
        val wait = next?.let { Duration.between(LocalDateTime.now(), it).toMillis() } ?: Long.MAX_VALUE
        delay(wait.coerceIn(1_000, if (state.resting) 5_000 else 60_000))
        now = LocalDateTime.now()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { now = LocalDateTime.now() }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.door_games), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onClose) { Text(stringResource(R.string.door_close)) }
        }
        Spacer(Modifier.height(24.dp))
        if (games.isEmpty()) Text(stringResource(R.string.games_none_here), style = MaterialTheme.typography.bodyLarge)
        FlowRow(
            Modifier.verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            games.forEach { pkg ->
                val open = policy.gameOpenAt(pkg, now, state)
                val budget = policy.budgetOf(policy.gameUse(pkg), now, state)
                val rest = budget?.let { restMark(it, now) }
                // Time a parent gave the Games door opens every game to its end (SPEC §4.9).
                val until = state.grants[Door.GAMES]
                val note = when {
                    open && until != null -> stringResource(R.string.home_until, clock(until))
                    open -> budget?.left?.let { stringResource(R.string.home_left, (it + 59) / 60) }
                    rest != null -> rest.minutes?.let { stringResource(R.string.home_resting, it) }
                        ?: stringResource(R.string.home_resting_parent)
                    budget?.depleted == true || policy.depletedAt(now, state) ->
                        stringResource(R.string.home_depleted) + "\n" + opensNote(policy.nextGameOpening(pkg, now, state), now)
                    else -> opensNote(policy.nextGameOpening(pkg, now, state), now)
                }
                Button(
                    onClick = { onPlay(pkg) },
                    enabled = open,
                    modifier = Modifier.width(220.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Column(Modifier.padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        GameIcon(pkg, 96.dp, open)
                        Spacer(Modifier.height(12.dp))
                        Text(gameLabel(pm, pkg), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        if (note != null) {
                            Text(note, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * A game's own launcher icon, as its package carries it: the Games door and the
 * editor show the games by the pictures the child knows them by. Greyed with the
 * door when [enabled] is false.
 */
@Composable
fun GameIcon(pkg: String, size: Dp, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val pm = LocalContext.current.packageManager
    val image = remember(pkg) {
        runCatching { pm.getApplicationIcon(pkg).toBitmap(192, 192).asImageBitmap() }.getOrNull()
    } ?: return
    Image(
        image,
        contentDescription = gameLabel(pm, pkg),
        modifier = modifier.size(size).alpha(if (enabled) 1f else 0.45f),
        colorFilter = if (enabled) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
    )
}

/** A game's name as its package gives it, or the package when it is not on the device. */
fun gameLabel(pm: PackageManager, pkg: String): String =
    runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

/** Whether [pkg] is on the device with a launcher entry, so that a session can open it. */
fun installed(pm: PackageManager, pkg: String): Boolean = pm.getLaunchIntentForPackage(pkg) != null
