package games.hearts.engine

import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.hearts.model.HeartsPlayer
import games.hearts.model.TrickCard

object HeartsRules {

    const val TARGET_END_SCORE = 100
    const val TOTAL_PENALTY_POINTS = 26

    fun isTwoOfClubs(card: ClassicCard): Boolean =
        !card.isJoker && card.suit == CardSuit.CLUBS && card.rank == CardRank.TWO

    fun isQueenOfSpades(card: ClassicCard): Boolean =
        !card.isJoker && card.suit == CardSuit.SPADES && card.rank == CardRank.QUEEN

    fun isPenaltyCard(card: ClassicCard): Boolean =
        !card.isJoker && (card.suit == CardSuit.HEARTS || isQueenOfSpades(card))

    fun cardPenaltyPoints(card: ClassicCard): Int = when {
        card.isJoker -> 0
        card.suit == CardSuit.HEARTS -> 1
        isQueenOfSpades(card) -> 13
        else -> 0
    }

    fun sortHand(cards: List<ClassicCard>): List<ClassicCard> {
        val suitOrder = mapOf(
            CardSuit.CLUBS to 0,
            CardSuit.DIAMONDS to 1,
            CardSuit.SPADES to 2,
            CardSuit.HEARTS to 3
        )
        return cards.sortedWith(
            compareBy<ClassicCard> { suitOrder[it.suit] ?: 4 }
                .thenBy { it.rank.value }
        )
    }

    fun findTwoOfClubsOwner(players: List<HeartsPlayer>): Int =
        players.firstOrNull { p -> p.hand.any { isTwoOfClubs(it) } }?.index ?: 0

    fun getValidCards(
        hand: List<ClassicCard>,
        leadSuit: CardSuit?,
        isFirstTrick: Boolean,
        isHeartsBroken: Boolean
    ): List<ClassicCard> {
        if (hand.isEmpty()) return emptyList()

        // 1. Первый ход в раунде (leading)
        if (leadSuit == null) {
            if (isFirstTrick) {
                val twoClubs = hand.filter { isTwoOfClubs(it) }
                if (twoClubs.isNotEmpty()) return twoClubs
            }
            if (!isHeartsBroken) {
                val nonHearts = hand.filter { it.suit != CardSuit.HEARTS }
                if (nonHearts.isNotEmpty()) return nonHearts
            }
            return hand
        }

        // 2. Ответ на чужой ход (following)
        val sameSuit = hand.filter { it.suit == leadSuit }
        if (sameSuit.isNotEmpty()) {
            return sameSuit
        }

        // Ведущей масти нет: в первой взятке нельзя сбрасывать штрафные карты, если есть другие
        if (isFirstTrick) {
            val nonPenalty = hand.filter { !isPenaltyCard(it) }
            if (nonPenalty.isNotEmpty()) return nonPenalty
        }

        return hand
    }

    fun determineTrickWinner(trick: List<TrickCard>, leadSuit: CardSuit): Int {
        return trick
            .filter { it.card.suit == leadSuit }
            .maxByOrNull { it.card.rank.value }
            ?.playerIndex
            ?: trick.first().playerIndex
    }

    data class RoundScoreResult(
        val pointsAdded: Map<Int, Int>,
        val moonShooterIndex: Int?
    )

    fun calculateRoundScores(players: List<HeartsPlayer>): RoundScoreResult {
        val rawPoints = players.associate { player ->
            player.index to player.takenCards.sumOf { cardPenaltyPoints(it) }
        }

        val moonShooter = rawPoints.entries.firstOrNull { it.value == TOTAL_PENALTY_POINTS }?.key
        if (moonShooter != null) {
            val adjusted = players.associate { player ->
                player.index to if (player.index == moonShooter) 0 else TOTAL_PENALTY_POINTS
            }
            return RoundScoreResult(pointsAdded = adjusted, moonShooterIndex = moonShooter)
        }

        return RoundScoreResult(pointsAdded = rawPoints, moonShooterIndex = null)
    }

    fun determineMatchWinner(players: List<HeartsPlayer>): Int? {
        if (players.none { it.totalScore >= TARGET_END_SCORE }) return null
        val minScore = players.minOf { it.totalScore }
        val leaders = players.filter { it.totalScore == minScore }
        // При ничьей за первое место играется решающий дополнительный раунд
        return if (leaders.size == 1) leaders.first().index else null
    }
}
