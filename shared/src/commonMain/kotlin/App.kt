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
import common.ui.AppCollectionRouter
import common.ui.AppDialogsHost
import common.ui.AppScreen
import common.ui.GameHubScreen
import common.ui.HubGameType
import common.ui.HubDeskLayout
import games.blackjack.engine.BlackjackEngine
import games.blackjack.model.BlackjackPhase
import games.blackjack.ui.BlackjackTableScreen
import games.bridge.engine.BridgeEngine
import games.bridge.model.BridgePhase
import games.bridge.ui.BridgeTableScreen
import games.durak.engine.DurakEngine
import games.durak.ui.DurakMenuScreen
import games.durak.ui.DurakTableScreen
import games.poker.engine.PokerEngine
import games.poker.model.PokerStreet
import games.poker.ui.PokerTableScreen
import games.skirmish.engine.SkirmishBot
import games.skirmish.engine.SkirmishEngine
import games.skirmish.model.TurnPhase
import games.skirmish.ui.GameTableScreen
import games.skirmish.ui.HudTourOverlay
import games.skirmish.ui.MainMenuScreen
import games.skirmish.ui.RoundOverDialog
import games.solitaire.engine.SolitaireEngine
import games.solitaire.ui.SolitaireTableScreen
import games.hearts.engine.HeartsEngine
import games.hearts.model.HeartsPhase
import games.hearts.ui.HeartsTableScreen
import games.thousand.engine.ThousandEngine
import games.thousand.model.ThousandPhase
import games.thousand.ui.ThousandTableScreen
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import model.DurakPhase
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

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
    visibleGames: Set<HubGameType> = HubGameType.entries.toSet(),
    onVisibleGamesChange: (Set<HubGameType>) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    appVersion: String = "2.3",
    onToggleLanguage: () -> Unit = {},
    onExitApp: () -> Unit = {},
    deskLayout: HubDeskLayout = HubDeskLayout.NORMAL,
    onDeskLayoutChange: (HubDeskLayout) -> Unit = {}
) {
    val selectedDeskLayout = remember(deskLayout) { mutableStateOf(deskLayout) }
    val enabledGames = remember { mutableStateOf(visibleGames) }
    LaunchedEffect(visibleGames) { enabledGames.value = visibleGames }
    val skirmishEngine = remember { SkirmishEngine() }
    val durakEngine = remember { DurakEngine() }
    val blackjackEngine = remember { BlackjackEngine() }
    val pokerEngine = remember { PokerEngine() }
    val bridgeEngine = remember { BridgeEngine() }
    val solitaireEngine = remember { SolitaireEngine() }
    val heartsEngine = remember { HeartsEngine() }
    val thousandEngine = remember { ThousandEngine() }

    val currentScreen = rememberSaveable { mutableStateOf(AppScreen.HUB) }
    val selectedPlayers = rememberSaveable { mutableStateOf(2) }
    val durakPlayers = rememberSaveable { mutableStateOf(2) }
    val durakUse52Cards = rememberSaveable { mutableStateOf(true) }

    val lastAwardedMatchKey = rememberSaveable { mutableStateOf("") }
    val durakAwarded = rememberSaveable { mutableStateOf(false) }
    val blackjackAwarded = rememberSaveable { mutableStateOf(false) }
    val pokerAwarded = rememberSaveable { mutableStateOf(false) }
    val bridgeAwarded = rememberSaveable { mutableStateOf(false) }
    val solitaireAwarded = rememberSaveable { mutableStateOf(false) }
    val heartsAwarded = rememberSaveable { mutableStateOf(false) }
    val thousandAwarded = rememberSaveable { mutableStateOf(false) }

    val seenQuickRules = rememberSaveable { mutableStateOf(false) }
    val seenDurakRules = rememberSaveable { mutableStateOf(false) }
    val seenBlackjackRules = rememberSaveable { mutableStateOf(false) }
    val seenPokerRules = rememberSaveable { mutableStateOf(false) }
    val seenBridgeRules = rememberSaveable { mutableStateOf(false) }
    val seenSolitaireRules = rememberSaveable { mutableStateOf(false) }
    val seenHeartsRules = rememberSaveable { mutableStateOf(false) }
    val seenThousandRules = rememberSaveable { mutableStateOf(false) }

    val showMenu = rememberSaveable { mutableStateOf(false) }
    val showQuickRules = rememberSaveable { mutableStateOf(false) }
    val showFullRules = rememberSaveable { mutableStateOf(false) }
    val showCollection = rememberSaveable { mutableStateOf(false) }
    val showHudTour = rememberSaveable { mutableStateOf(false) }

    val state = skirmishEngine.state
    val durakState = durakEngine.state
    val blackjackState = blackjackEngine.state
    val pokerState = pokerEngine.state
    val bridgeState = bridgeEngine.state
    val solitaireState = solitaireEngine.state
    val heartsState = heartsEngine.state
    val thousandState = thousandEngine.state

    val anyDialogOpen = showMenu.value || showQuickRules.value || showFullRules.value || showCollection.value || showHudTour.value

    // Начисление трофеев за победу в каждом из 6 режимов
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
        if (durakState.phase == DurakPhase.GAME_OVER && durakState.firstOutIndex == 0 && durakState.loserIndex != null && !durakAwarded.value) {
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

    LaunchedEffect(bridgeState.phase) {
        if (bridgeState.phase == BridgePhase.MATCH_WIN && !bridgeAwarded.value) {
            bridgeAwarded.value = true
            onTrophyEarned()
        } else if (bridgeState.phase != BridgePhase.MATCH_WIN) {
            bridgeAwarded.value = false
        }
    }

    LaunchedEffect(thousandState.phase) {
        if (thousandState.phase == ThousandPhase.MATCH_WIN && !thousandAwarded.value) {
            thousandAwarded.value = true
            onTrophyEarned()
        } else if (thousandState.phase != ThousandPhase.MATCH_WIN) {
            thousandAwarded.value = false
        }
    }

    LaunchedEffect(heartsState.phase) {
        if (heartsState.phase == HeartsPhase.MATCH_WIN && !heartsAwarded.value) {
            heartsAwarded.value = true
            onTrophyEarned()
        } else if (heartsState.phase != HeartsPhase.MATCH_WIN) {
            heartsAwarded.value = false
        }
    }

    LaunchedEffect(solitaireState.isWon) {
        if (solitaireState.isWon && !solitaireAwarded.value) {
            solitaireAwarded.value = true
            onTrophyEarned()
        } else if (!solitaireState.isWon) {
            solitaireAwarded.value = false
        }
    }

    // Игровые циклы ботов и дилера
    LaunchedEffect(currentScreen.value, state.activePlayerIndex, state.phase, state.table.size, state.roundNumber, anyDialogOpen) {
        if (currentScreen.value != AppScreen.SKIRMISH_GAME || anyDialogOpen) return@LaunchedEffect
        if (state.phase == TurnPhase.BOUT_CLEANUP) {
            delay(1400.milliseconds)
            skirmishEngine.completeBoutCleanup()
        } else if (!state.isHumanTurn && state.phase != TurnPhase.ROUND_OVER) {
            delay(950.milliseconds)
            SkirmishBot.chooseCardOrPass(skirmishEngine)
        }
    }

    LaunchedEffect(currentScreen.value, durakState.phase, durakState.activePlayerIndex, durakState.table.size, durakState.passedThrowers.size, anyDialogOpen) {
        if (currentScreen.value != AppScreen.DURAK_GAME || anyDialogOpen) return@LaunchedEffect
        if (durakState.phase == DurakPhase.BOUT_CLEANUP) {
            delay(1100.milliseconds)
            durakEngine.completeBoutCleanup()
        } else if (!durakState.isHumanTurn && durakState.phase != DurakPhase.GAME_OVER) {
            delay(800.milliseconds)
            durakEngine.performBotStep()
        }
    }

    LaunchedEffect(currentScreen.value, blackjackState.phase, blackjackState.dealerHand.size, anyDialogOpen) {
        if (currentScreen.value == AppScreen.BLACKJACK_GAME && !anyDialogOpen && blackjackState.phase == BlackjackPhase.DEALER_TURN) {
            delay(700.milliseconds)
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
            if (showMenu.value) {
                // Settings replaces the game content instead of opening a modal.
            } else if (showCollection.value) {
                AppCollectionRouter(
                    currentScreen = currentScreen.value,
                    durakUse52Cards = durakUse52Cards.value,
                    onClose = { showCollection.value = false }
                )
            } else {
                when (currentScreen.value) {
                    AppScreen.HUB -> {
                        GameHubScreen(
                            visibleGames = enabledGames.value,
                            deskLayout = selectedDeskLayout.value,
                            trophies = trophies,
                            onOpenMenu = { showMenu.value = true },
                            onSelectGame = { game ->
                                when (game) {
                                    HubGameType.SKIRMISH -> currentScreen.value = AppScreen.SKIRMISH_MENU
                                    HubGameType.DURAK -> currentScreen.value = AppScreen.DURAK_MENU
                                    HubGameType.BLACKJACK -> {
                                        if (blackjackState.phase == BlackjackPhase.SESSION_WIN || blackjackState.phase == BlackjackPhase.SESSION_LOSE) {
                                            blackjackEngine.startNewSession()
                                        }
                                        currentScreen.value = AppScreen.BLACKJACK_GAME
                                        if (!seenBlackjackRules.value) {
                                            seenBlackjackRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.POKER -> {
                                        if (pokerState.street == PokerStreet.SESSION_WIN || pokerState.street == PokerStreet.SESSION_LOSE) {
                                            pokerEngine.startNewTournament()
                                        }
                                        currentScreen.value = AppScreen.POKER_GAME
                                        if (!seenPokerRules.value) {
                                            seenPokerRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.THOUSAND -> {
                                        if (thousandState.phase == ThousandPhase.MATCH_WIN || thousandState.phase == ThousandPhase.MATCH_LOSE) {
                                            thousandEngine.startNewMatch()
                                        }
                                        currentScreen.value = AppScreen.THOUSAND_GAME
                                        if (!seenThousandRules.value) {
                                            seenThousandRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.HEARTS -> {
                                        if (heartsState.phase == HeartsPhase.MATCH_WIN || heartsState.phase == HeartsPhase.MATCH_LOSE) {
                                            heartsEngine.startNewMatch()
                                        }
                                        currentScreen.value = AppScreen.HEARTS_GAME
                                        if (!seenHeartsRules.value) {
                                            seenHeartsRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.BRIDGE -> {
                                        if (bridgeState.phase == BridgePhase.MATCH_WIN || bridgeState.phase == BridgePhase.MATCH_LOSE) {
                                            bridgeEngine.startNewMatch()
                                        }
                                        currentScreen.value = AppScreen.BRIDGE_GAME
                                        if (!seenBridgeRules.value) {
                                            seenBridgeRules.value = true
                                            showQuickRules.value = true
                                        }
                                    }
                                    HubGameType.SOLITAIRE -> {
                                        if (solitaireState.isWon) {
                                            solitaireEngine.startNewGame()
                                        }
                                        currentScreen.value = AppScreen.SOLITAIRE_GAME
                                        if (!seenSolitaireRules.value) {
                                            seenSolitaireRules.value = true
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

                    AppScreen.BRIDGE_GAME -> {
                        BridgeTableScreen(
                            engine = bridgeEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }

                    AppScreen.THOUSAND_GAME -> {
                        ThousandTableScreen(
                            engine = thousandEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }

                    AppScreen.HEARTS_GAME -> {
                        HeartsTableScreen(
                            engine = heartsEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }

                    AppScreen.SOLITAIRE_GAME -> {
                        SolitaireTableScreen(
                            engine = solitaireEngine,
                            onOpenMenu = { showMenu.value = true }
                        )
                    }
                }
            }

            AppDialogsHost(
                currentScreen = currentScreen.value,
                durakUse52Cards = durakUse52Cards.value,
                showMenu = showMenu.value,
                showQuickRules = showQuickRules.value,
                showFullRules = showFullRules.value,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                onDismissMenu = { showMenu.value = false },
                onOpenQuickRules = { showQuickRules.value = true },
                onOpenFullRules = { showFullRules.value = true },
                onOpenCollection = { showCollection.value = true },
                onDismissQuickRules = { showQuickRules.value = false },
                onDismissFullRules = { showFullRules.value = false },
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                visibleGames = enabledGames.value,
                onVisibleGamesChange = { enabledGames.value = it; onVisibleGamesChange(it) },
                deskLayout = selectedDeskLayout.value,
                onDeskLayoutChange = { selectedDeskLayout.value = it; onDeskLayoutChange(it) },
                onSelectLanguage = onSelectLanguage,
                appVersion = appVersion,
                onToggleLanguage = onToggleLanguage,
                onExitMatch = {
                    currentScreen.value = when (currentScreen.value) {
                        AppScreen.SKIRMISH_GAME -> AppScreen.SKIRMISH_MENU
                        AppScreen.DURAK_GAME -> AppScreen.DURAK_MENU
                        else -> AppScreen.HUB
                    }
                },
                onBackToHub = { currentScreen.value = AppScreen.HUB },
                onExitApp = onExitApp
            )
        }
    }
}
