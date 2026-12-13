package games.poker.engine

import common.model.CardRank
import common.model.ClassicCard
import games.poker.model.EvaluatedPokerHand
import games.poker.model.PokerHandRank

object PokerHandEvaluator {

    fun evaluateBestHand(cards: List<ClassicCard>): EvaluatedPokerHand {
        if (cards.size < 5) {
            val sorted = cards.map { it.rank.value }.sortedDescending()
            return EvaluatedPokerHand(PokerHandRank.HIGH_CARD, sorted)
        }

        var best: EvaluatedPokerHand? = null
        val n = cards.size
        for (i in 0 until n - 4) {
            for (j in i + 1 until n - 3) {
                for (k in j + 1 until n - 2) {
                    for (l in k + 1 until n - 1) {
                        for (m in l + 1 until n) {
                            val combo = listOf(cards[i], cards[j], cards[k], cards[l], cards[m])
                            val evaluated = evaluateFiveCards(combo)
                            if (best == null || evaluated > best) {
                                best = evaluated
                            }
                        }
                    }
                }
            }
        }
        return best!!
    }

    private fun evaluateFiveCards(cards: List<ClassicCard>): EvaluatedPokerHand {
        val sortedValues = cards.map { it.rank.value }.sortedDescending()
        val isFlush = cards.all { it.suit == cards.first().suit }
        val straightHigh = getStraightHighCard(sortedValues)

        if (isFlush && straightHigh > 0) {
            return EvaluatedPokerHand(PokerHandRank.STRAIGHT_FLUSH, listOf(straightHigh))
        }

        val groups = sortedValues
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key })

        val counts = groups.map { it.value }
        val valuesByGroup = groups.map { it.key }

        if (counts == listOf(4, 1)) {
            return EvaluatedPokerHand(PokerHandRank.FOUR_OF_A_KIND, valuesByGroup)
        }

        if (counts == listOf(3, 2)) {
            return EvaluatedPokerHand(PokerHandRank.FULL_HOUSE, valuesByGroup)
        }

        if (isFlush) {
            return EvaluatedPokerHand(PokerHandRank.FLUSH, sortedValues)
        }

        if (straightHigh > 0) {
            return EvaluatedPokerHand(PokerHandRank.STRAIGHT, listOf(straightHigh))
        }

        if (counts == listOf(3, 1, 1)) {
            return EvaluatedPokerHand(PokerHandRank.THREE_OF_A_KIND, valuesByGroup)
        }

        if (counts == listOf(2, 2, 1)) {
            return EvaluatedPokerHand(PokerHandRank.TWO_PAIR, valuesByGroup)
        }

        if (counts == listOf(2, 1, 1, 1)) {
            return EvaluatedPokerHand(PokerHandRank.ONE_PAIR, valuesByGroup)
        }

        return EvaluatedPokerHand(PokerHandRank.HIGH_CARD, sortedValues)
    }

    private fun getStraightHighCard(sortedDesc: List<Int>): Int {
        val unique = sortedDesc.distinct()
        if (unique.size != 5) return 0
        if (unique[0] - unique[4] == 4) {
            return unique[0]
        }
        // Младший стрит A-2-3-4-5 ("колесо")
        if (unique == listOf(CardRank.ACE.value, 5, 4, 3, 2)) {
            return 5
        }
        return 0
    }

    fun evaluatePreflopStrength(hole: List<ClassicCard>): Float {
        if (hole.size < 2) return 0.3f
        val v1 = maxOf(hole[0].rank.value, hole[1].rank.value)
        val v2 = minOf(hole[0].rank.value, hole[1].rank.value)
        val isPair = v1 == v2
        val isSuited = hole[0].suit == hole[1].suit
        val gap = v1 - v2

        var score = (v1 + v2) / 28f
        if (isPair) score += 0.35f + (v1 / 40f)
        if (isSuited) score += 0.08f
        if (gap == 1) score += 0.05f
        return score.coerceIn(0f, 1f)
    }
}
