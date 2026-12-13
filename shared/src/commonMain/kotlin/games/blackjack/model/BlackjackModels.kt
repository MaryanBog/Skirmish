package games.blackjack.model

import common.model.ClassicCard
import games.blackjack.engine.BlackjackRules

enum class BlackjackPhase {
    BETTING,
    DEALING,
    PLAYER_TURN,
    DEALER_TURN,
    ROUND_OVER,
    SESSION_WIN,
    SESSION_LOSE
}

enum class BlackjackOutcome {
    NONE,
    BLACKJACK,
    WIN,
    PUSH,
    BUST,
    LOSE
}

data class BlackjackState(
    val credits: Int = 1000,
    val targetCredits: Int = 5000,
    val currentBet: Int = 100,
    val lastDelta: Int = 0,
    val shoe: List<ClassicCard> = emptyList(),
    val pendingDealQueue: List<ClassicCard> = emptyList(),
    val playerHand: List<ClassicCard> = emptyList(),
    val dealerHand: List<ClassicCard> = emptyList(),
    val hideDealerHoleCard: Boolean = false,
    val phase: BlackjackPhase = BlackjackPhase.BETTING,
    val outcome: BlackjackOutcome = BlackjackOutcome.NONE
) {
    val playerScore: Int get() = BlackjackRules.calculateScore(playerHand)
    val dealerFullScore: Int get() = BlackjackRules.calculateScore(dealerHand)
    val dealerVisibleScore: Int
        get() = if (hideDealerHoleCard && dealerHand.isNotEmpty()) {
            BlackjackRules.calculateScore(listOf(dealerHand.first()))
        } else {
            dealerFullScore
        }

    val canDouble: Boolean
        get() = phase == BlackjackPhase.PLAYER_TURN &&
                playerHand.size == 2 &&
                credits >= currentBet
}
