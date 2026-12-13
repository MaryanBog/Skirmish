package games.bridge.engine

import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.bridge.model.BridgeState

object BridgeRules {

    fun canPlayCard(card: ClassicCard, state: BridgeState): Boolean {
        val top = state.topDiscard ?: return true

        // Если игрок уже положил карту в этот ход, дальше можно докидывать только карты того же достоинства
        val stacked = state.stackedRankValue
        if (stacked != null) {
            return card.rank.value == stacked
        }

        // Даму можно класть на любую карту
        if (card.rank == CardRank.QUEEN) {
            return true
        }

        // Совпадение по заказанной (текущей) масти или по достоинству верхней карты сброса
        return card.suit == state.activeSuit || card.rank == top.rank
    }

    fun getValidCards(hand: List<ClassicCard>, state: BridgeState): List<ClassicCard> {
        return hand.filter { canPlayCard(it, state) }
    }

    fun cardPenaltyPoints(card: ClassicCard): Int {
        return when (card.rank) {
            CardRank.ACE -> 11
            CardRank.KING -> 4
            CardRank.QUEEN -> 3
            CardRank.JACK -> 2
            else -> card.rank.value
        }
    }

    fun handPenaltyPoints(hand: List<ClassicCard>, finishedWithQueen: Boolean, finishedWithSpadeQueen: Boolean): Int {
        if (hand.isEmpty()) return 0
        val base = hand.sumOf { cardPenaltyPoints(it) }
        val queenBonus = when {
            finishedWithSpadeQueen -> 40
            finishedWithQueen -> 20
            else -> 0
        }
        return base + queenBonus
    }

    fun applyScoreWith101Rule(currentScore: Int, addedPoints: Int): Int {
        val total = currentScore + addedPoints
        return if (total == 101) 0 else total
    }

    fun isKingOfSpades(card: ClassicCard): Boolean {
        return card.suit == CardSuit.SPADES && card.rank == CardRank.KING
    }
}
