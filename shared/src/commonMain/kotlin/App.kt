import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import games.durak.engine.DurakEngine
import games.durak.ui.DurakCollectionScreen
import games.skirmish.engine.SkirmishBot
import games.skirmish.engine.SkirmishEngine
import kotlinx.coroutines.delay
import model.DurakPhase
import games.skirmish.model.TurnPhase
import theme.AppColors
import theme.AppStyles
import theme.AppTypography
import games.skirmish.ui.CollectionScreen
import games.durak.ui.DurakMenuScreen
import common.ui.DurakQuickRulesDialog
import games.durak.ui.DurakTableScreen
import common.ui.FullRulesDialog
import common.ui.GameHubScreen
import games.skirmish.ui.GameTableScreen
import common.ui.HubGameType
import games.skirmish.ui.HudTourOverlay
import games.skirmish.ui.MainMenuScreen
import common.ui.QuickRulesDialog
import games.skirmish.ui.RoundOverDialog
import common.ui.SettingsMenuDialog
private enum class AppScreen {
    HUB,
    SKIRMISH_MENU,
    SKIRMISH_GAME,
    DURAK_MENU,
    DURAK_GAME
}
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
    val skirmishEngine = remember { SkirmishEngine() }
    val durakEngine = remember { DurakEngine() }
    val currentScreen = rememberSaveable { mutableStateOf(AppScreen.HUB) }
    val selectedPlayers = rememberSaveable { mutableStateOf(2) }
    val durakPlayers = rememberSaveable { mutableStateOf(2) }
    val durakUse52Cards = rememberSaveable { mutableStateOf(true) }
    val lastAwardedMatchKey = rememberSaveable { mutableStateOf("") }
    val durakAwarded = rememberSaveable { mutableStateOf(false) }
    val seenQuickRules = rememberSaveable { mutableStateOf(false) }
    val seenDurakRules = rememberSaveable { mutableStateOf(false) }
    val showMenu = rememberSaveable { mutableStateOf(false) }
    val showQuickRules = rememberSaveable { mutableStateOf(false) }
    val showFullRules = rememberSaveable { mutableStateOf(false) }
    val showCollection = rememberSaveable { mutableStateOf(false) }
    val showHudTour = rememberSaveable { mutableStateOf(false) }
    val state = skirmishEngine.state
    val durakState = durakEngine.state
    val isHub = currentScreen.value == AppScreen.HUB
    val isSkirmishMatch = currentScreen.value == AppScreen.SKIRMISH_GAME
    val isDurakMatch = currentScreen.value == AppScreen.DURAK_GAME
    val isDurakContext = currentScreen.value == AppScreen.DURAK_MENU || isDurakMatch
    val inAnyMatch = isSkirmishMatch || isDurakMatch
    val canBackToHub = currentScreen.value == AppScreen.SKIRMISH_MENU || currentScreen.value == AppScreen.DURAK_MENU
    val anyDialogOpen = showMenu.value || showQuickRules.value || showFullRules.value || showCollection.value || showHudTour.value
    LaunchedEffect(state.phase, state.matchWinnerIndex, state.roundNumber) {
        if (state.phase == TurnPhase.ROUND_OVER && state.matchWinnerIndex == 0) {
            val total = state.players.firstOrNull { it.isHuman }?.totalCredits ?: 0
            val key = "total"
            if (lastAwardedMatchKey.value != key) {
                lastAwardedMatchKey.value = key
                onTrophyEarned()
            }
        }
    }
    LaunchedEffect(durakState.phase, durakState.firstOutIndex, durakState.loserIndex) {
        if (
            durakState.phase == DurakPhase.GAME_OVER &&
            durakState.firstOutIndex == 0 &&
            durakState.loserIndex != null &&
            !durakAwarded.value
        ) {
            durakAwarded.value = true
            onTrophyEarned()
        } else if (durakState.phase != DurakPhase.GAME_OVER) {
            durakAwarded.value = false
        }
    }
    LaunchedEffect(isSkirmishMatch, state.activePlayerIndex, state.phase, state.table.size, state.roundNumber, anyDialogOpen) {
        if (!isSkirmishMatch || anyDialogOpen) return@LaunchedEffect
        if (state.phase == TurnPhase.BOUT_CLEANUP) {
            delay(1400)
            skirmishEngine.completeBoutCleanup()
        } else if (!state.isHumanTurn && state.phase != TurnPhase.ROUND_OVER) {
            delay(950)
            SkirmishBot.chooseCardOrPass(skirmishEngine)
        }
    }
    LaunchedEffect(
        isDurakMatch,
        durakState.phase,
        durakState.activePlayerIndex,
        durakState.table.size,
        durakState.passedThrowers.size,
        anyDialogOpen
    ) {
        if (!isDurakMatch || anyDialogOpen) return@LaunchedEffect
        if (durakState.phase == DurakPhase.BOUT_CLEANUP) {
            delay(1100)
            durakEngine.completeBoutCleanup()
        } else if (!durakState.isHumanTurn && durakState.phase != DurakPhase.GAME_OVER) {
            delay(800)
            durakEngine.performBotStep()
        }
    }
    MaterialTheme(
        colors = AppStyles.MaterialPalette,
        typography = AppTypography.MaterialTypography
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = AppColors.Background
        ) {
            if (showCollection.value) {
                if (isDurakContext) {
                    DurakCollectionScreen(
                        use52Cards = durakUse52Cards.value,
                        onBack = { showCollection.value = false }
                    )
                } else {
                    CollectionScreen(onBack = { showCollection.value = false })
                }
            } else {
                when (currentScreen.value) {
                    AppScreen.HUB -> {
                        GameHubScreen(
                            trophies = trophies,
                            onOpenMenu = { showMenu.value = true },
                            onSelectGame = { game ->
                                currentScreen.value = when (game) {
                                    HubGameType.SKIRMISH -> AppScreen.SKIRMISH_MENU
                                    HubGameType.DURAK -> AppScreen.DURAK_MENU
                                }
                            }
                        )
                    }
                    AppScreen.SKIRMISH_MENU -> {
                        MainMenuScreen(
                            selectedPlayers = selectedPlayers.value,
                            trophies = trophies,
                            onOpenMenu = { showMenu.value = true },
                            onSelectPlayers = { selectedPlayers.value = it },
                            onStartGame = {
                                SkirmishBot.shufflePersonas()
                                skirmishEngine.startNewMatch(selectedPlayers.value)
                                currentScreen.value = AppScreen.SKIRMISH_GAME
                                if (!seenQuickRules.value) {
                                    seenQuickRules.value = true
                                    showQuickRules.value = true
                                }
                                if (!seenHudTour) {
                                    showHudTour.value = true
                                }
                            }
                        )
                    }

                    AppScreen.SKIRMISH_GAME -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            GameTableScreen(
                                engine = skirmishEngine,
                                onOpenMenu = { showMenu.value = true }
                            )
                            if (state.phase == TurnPhase.ROUND_OVER) {
                                RoundOverDialog(
                                    state = state,
                                    onNextRound = { skirmishEngine.startNextRound() },
                                    onNewMatch = {
                                        SkirmishBot.shufflePersonas()
                                        skirmishEngine.startNewMatch(selectedPlayers.value)
                                    },
                                    onExitToMenu = { currentScreen.value = AppScreen.SKIRMISH_MENU }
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

                    AppScreen.DURAK_MENU -> {
                        DurakMenuScreen(
                            selectedPlayers = durakPlayers.value,
                            use52Cards = durakUse52Cards.value,
                            trophies = trophies,
                            onOpenMenu = { showMenu.value = true },
                            onSelectPlayers = { durakPlayers.value = it },
                            onSelectDeckSize = { durakUse52Cards.value = it },
                            onStartGame = {
                                SkirmishBot.shufflePersonas()
                                durakEngine.startNewGame(
                                    playerCount = durakPlayers.value,
                                    use52Cards = durakUse52Cards.value
                                )
                                currentScreen.value = AppScreen.DURAK_GAME
                                if (!seenDurakRules.value) {
                                    seenDurakRules.value = true
                                    showQuickRules.value = true
                                }
                            }
                        )
                    }

                    AppScreen.DURAK_GAME -> {
                        DurakTableScreen(
                            engine = durakEngine,
                            onOpenMenu = { showMenu.value = true },
                            onBackToHub = { currentScreen.value = AppScreen.HUB }
                        )
                    }
                }
            }

            if (showMenu.value) {
                SettingsMenuDialog(
                    isHub = isHub,
                    isDurak = isDurakContext,
                    use52Cards = durakUse52Cards.value,
                    inGame = inAnyMatch,
                    canBackToHub = canBackToHub,
                    soundEnabled = soundEnabled,
                    musicEnabled = musicEnabled,
                    onDismiss = { showMenu.value = false },
                    onOpenQuickRules = { showQuickRules.value = true },
                    onOpenFullRules = { showFullRules.value = true },
                    onOpenCollection = { showCollection.value = true },
                    onToggleSound = onToggleSound,
                    onToggleMusic = onToggleMusic,
                    onToggleLanguage = onToggleLanguage,
                    onExitMatch = {
                        currentScreen.value = if (isSkirmishMatch) AppScreen.SKIRMISH_MENU else AppScreen.DURAK_MENU
                    },
                    onBackToHub = { currentScreen.value = AppScreen.HUB },
                    onExitApp = onExitApp
                )
            }

            if (showQuickRules.value) {
                if (isDurakContext) {
                    DurakQuickRulesDialog(onDismiss = { showQuickRules.value = false })
                } else {
                    QuickRulesDialog(onDismiss = { showQuickRules.value = false })
                }
            }

            if (showFullRules.value) {
                FullRulesDialog(onDismiss = { showFullRules.value = false })
            }
        }
    }
}