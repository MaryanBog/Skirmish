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
import common.ui.BlackjackQuickRulesDialog
import common.ui.DurakQuickRulesDialog
import common.ui.FullRulesDialog
import common.ui.GameHubScreen
import common.ui.HubGameType
import common.ui.PokerQuickRulesDialog
import common.ui.QuickRulesDialog
import common.ui.SettingsMenuDialog
import games.blackjack.engine.BlackjackEngine
import games.blackjack.model.BlackjackPhase
import games.blackjack.ui.BlackjackTableScreen
import games.durak.engine.DurakEngine
import games.durak.ui.DurakCollectionScreen
import games.durak.ui.DurakMenuScreen
import games.durak.ui.DurakTableScreen
import games.poker.engine.PokerEngine
import games.poker.model.PokerStreet
import games.poker.ui.PokerTableScreen
import games.skirmish.engine.SkirmishBot
import games.skirmish.engine.SkirmishEngine
import games.skirmish.model.TurnPhase
import games.skirmish.ui.CollectionScreen
import games.skirmish.ui.GameTableScreen
import games.skirmish.ui.HudTourOverlay
import games.skirmish.ui.MainMenuScreen
import games.skirmish.ui.RoundOverDialog
import kotlinx.coroutines.delay
import model.DurakPhase
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

private enum class AppScreen {
    HUB,
    SKIRMISH_MENU,
    SKIRMISH_GAME,
    DURAK_MENU,
    DURAK_GAME,
    BLACKJACK_GAME,
    POKER_GAME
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
    val blackjackEngine = remember { BlackjackEngine() }
    val pokerEngine = remember { PokerEngine() }

    val currentScreen = rememberSaveable { mutableStateOf(AppScreen.HUB) }
    val selectedPlayers = rememberSaveable { mutableStateOf(2) }
    val durakPlayers = rememberSaveable { mutableStateOf(2) }
    val durakUse52Cards = rememberSaveable { mutableStateOf(true) }

    val lastAwardedMatchKey = rememberSaveable { mutableStateOf("") }
    val durakAwarded = rememberSaveable { mutableStateOf(false) }
    val blackjackAwarded = rememberSaveable { mutableStateOf(false) }
    val pokerAwarded = rememberSaveable { mutableStateOf(false) }
    val seenQuickRules = rememberSaveable { mutableStateOf(false) }
    val seenDurakRules = rememberSaveable { mutableStateOf(false) }
    val seenBlackjackRules = rememberSaveable { mutableStateOf(false) }
    val seenPokerRules = rememberSaveable { mutableStateOf(false) }

    val showMenu = rememberSaveable { mutableStateOf(false) }
    val showQuickRules = rememberSaveable { mutableStateOf(false) }
    val showFullRules = rememberSaveable { mutableStateOf(false) }
    val showCollection = rememberSaveable { mutableStateOf(false) }
    val showHudTour = rememberSaveable { mutableStateOf(false) }

    val state = skirmishEngine.state
    val durakState = durakEngine.state
    val blackjackState = blackjackEngine.state
    val pokerState = pokerEngine.state

    val isHub = currentScreen.value == AppScreen.HUB
    val isSkirmishMatch = currentScreen.value == AppScreen.SKIRMISH_GAME
    val isDurakMatch = currentScreen.value == AppScreen.DURAK_GAME
    val isBlackjackMatch = currentScreen.value == AppScreen.BLACKJACK_GAME
    val isPokerMatch = currentScreen.value == AppScreen.POKER_GAME
    val isDurakContext = currentScreen.value == AppScreen.DURAK_MENU || isDurakMatch
    val inAnyMatch = isSkirmishMatch || isDurakMatch || isBlackjackMatch || isPokerMatch
    val canBackToHub = currentScreen.value == AppScreen.SKIRMISH_MENU ||
            currentScreen.value == AppScreen.DURAK_MENU ||
            isBlackjackMatch ||
            isPokerMatch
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

    LaunchedEffect(blackjackState.phase) {
        if (blackjackState.phase == BlackjackPhase.SESSION_WIN && !blackjackAwarded.value) {
            blackjackAwarded.value = true
            onTrophyEarned()
        } else if (blackjackState.phase != BlackjackPhase.SESSION_WIN) {
            blackjackAwarded.value = false
        }
    }

    LaunchedEffect(pokerState.street) {
        if (pokerState.street == PokerStreet.SESSION_WIN && !pokerAwarded.value) {
            pokerAwarded.value = true
            onTrophyEarned()
        } else if (pokerState.street != PokerStreet.SESSION_WIN) {
            pokerAwarded.value = false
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

    LaunchedEffect(isBlackjackMatch, blackjackState.phase, blackjackState.dealerHand.size, anyDialogOpen) {
        if (!isBlackjackMatch || anyDialogOpen) return@LaunchedEffect
        if (blackjackState.phase == BlackjackPhase.DEALER_TURN) {
            delay(700)
            blackjackEngine.performDealerStep()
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
                when {
                    isBlackjackMatch || isPokerMatch -> {
                        DurakCollectionScreen(
                            use52Cards = true,
                            onBack = { showCollection.value = false }
                        )
                    }
                    isDurakContext -> {
                        DurakCollectionScreen(
                            use52Cards = durakUse52Cards.value,
                            onBack = { showCollection.value = false }
                        )
                    }
                    else -> {
                        CollectionScreen(onBack = { showCollection.value = false })
                    }
                }
            } else {
                when (currentScreen.value) {
                    AppScreen.HUB -> {
                        GameHubScreen(
                            trophies = trophies,
                            onOpenMenu = { showMenu.value = true },
                            onSelectGame = { game ->
                                when (game) {
                                    HubGameType.SKIRMISH -> currentScreen.value = AppScreen.SKIRMISH_MENU
                                    HubGameType.DURAK -> currentScreen.value = AppScreen.DURAK_MENU
                                    HubGameType.BLACKJACK -> {
                                        if (blackjackState.phase == BlackjackPhase.SESSION_WIN ||
                                            blackjackState.phase == BlackjackPhase.SESSION_LOSE
                                        ) {
                                            blackjackEngine.startNewSession()
                                        }
                                        currentScreen.value = AppScreen.BLACKJACK_GAME
                                        if (!seenBlackjackRules.value) {
                                            seenBlackjackRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.POKER -> {
                                        if (pokerState.street == PokerStreet.SESSION_WIN ||
                                            pokerState.street == PokerStreet.SESSION_LOSE
                                        ) {
                                            pokerEngine.startNewTournament()
                                        }
                                        currentScreen.value = AppScreen.POKER_GAME
                                        if (!seenPokerRules.value) {
                                            seenPokerRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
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

                    AppScreen.BLACKJACK_GAME -> {
                        BlackjackTableScreen(
                            engine = blackjackEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }

                    AppScreen.POKER_GAME -> {
                        PokerTableScreen(
                            engine = pokerEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }
                }
            }

            if (showMenu.value) {
                SettingsMenuDialog(
                    isHub = isHub,
                    isDurak = isDurakContext,
                    isBlackjack = isBlackjackMatch,
                    isPoker = isPokerMatch,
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
                        currentScreen.value = when {
                            isSkirmishMatch -> AppScreen.SKIRMISH_MENU
                            isDurakMatch -> AppScreen.DURAK_MENU
                            else -> AppScreen.HUB
                        }
                    },
                    onBackToHub = { currentScreen.value = AppScreen.HUB },
                    onExitApp = onExitApp
                )
            }

            if (showQuickRules.value) {
                when {
                    isPokerMatch -> PokerQuickRulesDialog(onDismiss = { showQuickRules.value = false })
                    isBlackjackMatch -> BlackjackQuickRulesDialog(onDismiss = { showQuickRules.value = false })
                    isDurakContext -> DurakQuickRulesDialog(onDismiss = { showQuickRules.value = false })
                    else -> QuickRulesDialog(onDismiss = { showQuickRules.value = false })
                }
            }

            if (showFullRules.value) {
                FullRulesDialog(onDismiss = { showFullRules.value = false })
            }
        }
    }
}
