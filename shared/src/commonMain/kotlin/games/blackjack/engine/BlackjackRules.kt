package games.blackjack.engine

import common.model.CardRank
import common.model.ClassicCard

object BlackjackRules {
    fun calculateScore(hand: List<ClassicCard>): Int {
        var total = 0
        var aces = 0
        for (card in hand) {
            when (card.rank) {
                CardRank.ACE -> {
                    aces++
                    total += 11
                }
                CardRank.KING, CardRank.QUEEN, CardRank.JACK, CardRank.TEN -> total += 10
                else -> total += card.rank.value
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10
            aces--
        }
        return total
    }

    fun isNaturalBlackjack(hand: List<ClassicCard>): Boolean {
        return hand.size == 2 && calculateScore(hand) == 21
    }

    fun buildShuffledShoe(deckCount: Int = 4): List<ClassicCard> {
        return (1..deckCount).flatMap { ClassicCard.buildDeck(use52Cards = true) }.shuffled()
    }
}
