import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import engine.SkirmishBot
import engine.SkirmishEngine
import kotlinx.coroutines.delay
import model.TurnPhase
import theme.AppColors
import theme.AppStyles
import theme.AppTypography
import ui.CollectionScreen
import ui.FullRulesDialog
import ui.GameTableScreen
import ui.HudTourOverlay
import ui.MainMenuScreen
import ui.QuickRulesDialog
import ui.RoundOverDialog
import ui.SettingsMenuDialog

@Composable
fun App(
    soundEnabled: Boolean = true,
    musicEnabled: Boolean = true,
    trophies: Int = 0,
    seenHudTour: Boolean = true,
    onHudTourCompleted: () -> Unit = {},
    onTrophyEarned: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onToggleMusic: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    onExitApp: () -> Unit = {}
) {
    val engine = remember { SkirmishEngine() }
    val inGame = rememberSaveable { mutableStateOf(false) }
    val selectedPlayers = rememberSaveable { mutableStateOf(2) }
    val lastAwardedMatchKey = rememberSaveable { mutableStateOf("") }
    val seenQuickRules = rememberSaveable { mutableStateOf(false) }

    val showMenu = rememberSaveable { mutableStateOf(false) }
    val showQuickRules = rememberSaveable { mutableStateOf(false) }
    val showFullRules = rememberSaveable { mutableStateOf(false) }
    val showCollection = rememberSaveable { mutableStateOf(false) }
    val showHudTour = rememberSaveable { mutableStateOf(false) }

    val state = engine.state
    val anyDialogOpen = showMenu.value || showQuickRules.value || showFullRules.value || showCollection.value || showHudTour.value

    LaunchedEffect(state.phase, state.matchWinnerIndex, state.roundNumber) {
        if (state.phase == TurnPhase.ROUND_OVER && state.matchWinnerIndex == 0) {
            val total = state.players.firstOrNull { it.isHuman }?.totalCredits ?: 0
            val key = "${state.roundNumber}_$total"
            if (lastAwardedMatchKey.value != key) {
                lastAwardedMatchKey.value = key
                onTrophyEarned()
            }
        }
    }

    LaunchedEffect(inGame.value, state.activePlayerIndex, state.phase, state.table.size, state.roundNumber, anyDialogOpen) {
        if (!inGame.value || anyDialogOpen) return@LaunchedEffect
        if (state.phase == TurnPhase.BOUT_CLEANUP) {
            delay(1400)
            engine.completeBoutCleanup()
        } else if (!state.isHumanTurn && state.phase != TurnPhase.ROUND_OVER) {
            delay(950)
            SkirmishBot.chooseCardOrPass(engine)
        }
    }

    MaterialTheme(
        colors = AppStyles.MaterialPalette,
        typography = AppTypography.MaterialTypography
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Background) {
            if (showCollection.value) {
                CollectionScreen(onBack = { showCollection.value = false })
            } else if (!inGame.value) {
                MainMenuScreen(
                    selectedPlayers = selectedPlayers.value,
                    trophies = trophies,
                    onOpenMenu = { showMenu.value = true },
                    onSelectPlayers = { selectedPlayers.value = it },
                    onStartGame = {
                        SkirmishBot.shufflePersonas()
                        engine.startNewMatch(selectedPlayers.value)
                        inGame.value = true
                        if (!seenQuickRules.value) {
                            seenQuickRules.value = true
                            showQuickRules.value = true
                        }
                        if (!seenHudTour) {
                            showHudTour.value = true
                        }
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    GameTableScreen(engine = engine, onOpenMenu = { showMenu.value = true })
                    if (state.phase == TurnPhase.ROUND_OVER) {
                        RoundOverDialog(
                            state = state,
                            onNextRound = { engine.startNextRound() },
                            onNewMatch = {
                                SkirmishBot.shufflePersonas()
                                engine.startNewMatch(selectedPlayers.value)
                            },
                            onExitToMenu = { inGame.value = false }
                        )
                    }
                    if (showHudTour.value && !showQuickRules.value) {
                        HudTourOverlay(
                            onFinish = {
                                showHudTour.value = false
                                onHudTourCompleted()
                            }
                        )
                    }
                }
            }

            if (showMenu.value) {
                SettingsMenuDialog(
                    inGame = inGame.value,
                    soundEnabled = soundEnabled,
                    musicEnabled = musicEnabled,
                    onDismiss = { showMenu.value = false },
                    onOpenQuickRules = { showQuickRules.value = true },
                    onOpenFullRules = { showFullRules.value = true },
                    onOpenCollection = { showCollection.value = true },
                    onToggleSound = onToggleSound,
                    onToggleMusic = onToggleMusic,
                    onToggleLanguage = onToggleLanguage,
                    onExitMatch = { inGame.value = false },
                    onExitApp = onExitApp
                )
            }

            if (showQuickRules.value) {
                QuickRulesDialog(onDismiss = { showQuickRules.value = false })
            }

            if (showFullRules.value) {
                FullRulesDialog(onDismiss = { showFullRules.value = false })
            }
        }
    }
}
