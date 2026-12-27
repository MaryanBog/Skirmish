package common.ui

import androidx.compose.runtime.Composable
import games.durak.ui.DurakCollectionScreen
import games.skirmish.ui.CollectionScreen

enum class AppScreen {
    HUB,
    SKIRMISH_MENU,
    SKIRMISH_GAME,
    DURAK_MENU,
    DURAK_GAME,
    BLACKJACK_GAME,
    POKER_GAME,
    BRIDGE_GAME,
    SOLITAIRE_GAME,
    HEARTS_GAME,
    THOUSAND_GAME
}

@Composable
fun AppCollectionRouter(
    currentScreen: AppScreen,
    durakUse52Cards: Boolean,
    onClose: () -> Unit
) {
    when (currentScreen) {
        AppScreen.BRIDGE_GAME, AppScreen.THOUSAND_GAME -> {
            DurakCollectionScreen(
                use52Cards = false,
                onBack = onClose
            )
        }
        AppScreen.BLACKJACK_GAME, AppScreen.POKER_GAME, AppScreen.SOLITAIRE_GAME, AppScreen.HEARTS_GAME -> {
            DurakCollectionScreen(
                use52Cards = true,
                onBack = onClose
            )
        }
        AppScreen.DURAK_MENU, AppScreen.DURAK_GAME -> {
            DurakCollectionScreen(
                use52Cards = durakUse52Cards,
                onBack = onClose
            )
        }
        else -> {
            CollectionScreen(onBack = onClose)
        }
    }
}

@Composable
fun AppDialogsHost(
    currentScreen: AppScreen,
    durakUse52Cards: Boolean,
    showMenu: Boolean,
    showQuickRules: Boolean,
    showFullRules: Boolean,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onDismissMenu: () -> Unit,
    onOpenQuickRules: () -> Unit,
    onOpenFullRules: () -> Unit,
    onOpenCollection: () -> Unit,
    onDismissQuickRules: () -> Unit,
    onDismissFullRules: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    visibleGames: Set<HubGameType> = HubGameType.entries.toSet(),
    onVisibleGamesChange: (Set<HubGameType>) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    appVersion: String = "2.3",
    onToggleLanguage: () -> Unit,
    onExitMatch: () -> Unit,
    onBackToHub: () -> Unit,
    onExitApp: () -> Unit,
    deskLayout: HubDeskLayout = HubDeskLayout.NORMAL,
    onDeskLayoutChange: (HubDeskLayout) -> Unit = {}
) {
    val isHub = currentScreen == AppScreen.HUB
    val isDurakContext = currentScreen == AppScreen.DURAK_MENU || currentScreen == AppScreen.DURAK_GAME
    val isBlackjack = currentScreen == AppScreen.BLACKJACK_GAME
    val isPoker = currentScreen == AppScreen.POKER_GAME
    val isBridge = currentScreen == AppScreen.BRIDGE_GAME
    val isSolitaire = currentScreen == AppScreen.SOLITAIRE_GAME
    val isHearts = currentScreen == AppScreen.HEARTS_GAME
    val isThousand = currentScreen == AppScreen.THOUSAND_GAME

    val inGame = currentScreen in listOf(
        AppScreen.SKIRMISH_GAME,
        AppScreen.DURAK_GAME,
        AppScreen.BLACKJACK_GAME,
        AppScreen.POKER_GAME,
        AppScreen.BRIDGE_GAME,
        AppScreen.SOLITAIRE_GAME,
        AppScreen.HEARTS_GAME,
        AppScreen.THOUSAND_GAME
    )

    val canBackToHub = currentScreen in listOf(
        AppScreen.SKIRMISH_MENU,
        AppScreen.DURAK_MENU,
        AppScreen.BLACKJACK_GAME,
        AppScreen.POKER_GAME,
        AppScreen.BRIDGE_GAME,
        AppScreen.SOLITAIRE_GAME,
        AppScreen.HEARTS_GAME,
        AppScreen.THOUSAND_GAME
    )

    if (showMenu) {
        SettingsScreen(
            isHub = isHub,
            isDurak = isDurakContext,
            isBlackjack = isBlackjack,
            isPoker = isPoker,
            isBridge = isBridge,
            isSolitaire = isSolitaire,
            isHearts = isHearts,
            isThousand = isThousand,
            use52Cards = durakUse52Cards,
            inGame = inGame,
            canBackToHub = canBackToHub,
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            onDismiss = onDismissMenu,
            onOpenQuickRules = onOpenQuickRules,
            onOpenFullRules = onOpenFullRules,
            onOpenCollection = onOpenCollection,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
            visibleGames = visibleGames,
            onVisibleGamesChange = onVisibleGamesChange,
            deskLayout = deskLayout,
            onDeskLayoutChange = onDeskLayoutChange,
            onSelectLanguage = onSelectLanguage,
            appVersion = appVersion,
            onToggleLanguage = onToggleLanguage,
            onExitMatch = onExitMatch,
            onBackToHub = onBackToHub,
            onExitApp = onExitApp
        )
    }

    if (showQuickRules) {
        when (currentScreen) {
            AppScreen.THOUSAND_GAME -> ThousandQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.HEARTS_GAME -> HeartsQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.SOLITAIRE_GAME -> SolitaireQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.BRIDGE_GAME -> BridgeQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.POKER_GAME -> PokerQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.BLACKJACK_GAME -> BlackjackQuickRulesDialog(onDismiss = onDismissQuickRules)
            AppScreen.DURAK_MENU, AppScreen.DURAK_GAME -> DurakQuickRulesDialog(onDismiss = onDismissQuickRules)
            else -> QuickRulesDialog(onDismiss = onDismissQuickRules)
        }
    }

    if (showFullRules) {
        FullRulesDialog(onDismiss = onDismissFullRules)
    }
}
