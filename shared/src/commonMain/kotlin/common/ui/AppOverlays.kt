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
    SOLITAIRE_GAME
}

@Composable
fun AppCollectionRouter(
    currentScreen: AppScreen,
    durakUse52Cards: Boolean,
    onClose: () -> Unit
) {
    when (currentScreen) {
        AppScreen.BRIDGE_GAME -> {
            DurakCollectionScreen(
                use52Cards = false,
                onBack = onClose
            )
        }
        AppScreen.BLACKJACK_GAME, AppScreen.POKER_GAME, AppScreen.SOLITAIRE_GAME -> {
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
    onToggleLanguage: () -> Unit,
    onExitMatch: () -> Unit,
    onBackToHub: () -> Unit,
    onExitApp: () -> Unit
) {
    val isHub = currentScreen == AppScreen.HUB
    val isDurakContext = currentScreen == AppScreen.DURAK_MENU || currentScreen == AppScreen.DURAK_GAME
    val isBlackjack = currentScreen == AppScreen.BLACKJACK_GAME
    val isPoker = currentScreen == AppScreen.POKER_GAME
    val isBridge = currentScreen == AppScreen.BRIDGE_GAME
    val isSolitaire = currentScreen == AppScreen.SOLITAIRE_GAME

    val inGame = currentScreen in listOf(
        AppScreen.SKIRMISH_GAME,
        AppScreen.DURAK_GAME,
        AppScreen.BLACKJACK_GAME,
        AppScreen.POKER_GAME,
        AppScreen.BRIDGE_GAME,
        AppScreen.SOLITAIRE_GAME
    )

    val canBackToHub = currentScreen in listOf(
        AppScreen.SKIRMISH_MENU,
        AppScreen.DURAK_MENU,
        AppScreen.BLACKJACK_GAME,
        AppScreen.POKER_GAME,
        AppScreen.BRIDGE_GAME,
        AppScreen.SOLITAIRE_GAME
    )

    if (showMenu) {
        SettingsMenuDialog(
            isHub = isHub,
            isDurak = isDurakContext,
            isBlackjack = isBlackjack,
            isPoker = isPoker,
            isBridge = isBridge,
            isSolitaire = isSolitaire,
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
            onToggleLanguage = onToggleLanguage,
            onExitMatch = onExitMatch,
            onBackToHub = onBackToHub,
            onExitApp = onExitApp
        )
    }

    if (showQuickRules) {
        when (currentScreen) {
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
