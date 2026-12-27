package games.thousand.engine

import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.thousand.model.ThousandTrickCard

object ThousandRules {

    const val TARGET_WIN_SCORE = 1000
    const val BARREL_SCORE = 880
    const val BARREL_MAX_ATTEMPTS = 3
    const val BOLT_PENALTY = 120
    const val MIN_BID = 100
    const val BID_STEP = 5

    fun buildThousandDeck(): List<ClassicCard> {
        val allowedRanks = setOf(
            CardRank.NINE,
            CardRank.JACK,
            CardRank.QUEEN,
            CardRank.KING,
            CardRank.TEN,
            CardRank.ACE
        )
        return ClassicCard.buildDeck(use52Cards = true, includeJokers = false)
            .filter { it.rank in allowedRanks }
    }

    fun trickStrength(rank: CardRank): Int = when (rank) {
        CardRank.NINE -> 0
        CardRank.JACK -> 1
        CardRank.QUEEN -> 2
        CardRank.KING -> 3
        CardRank.TEN -> 4
        CardRank.ACE -> 5
        else -> -1
    }

    fun cardPoints(card: ClassicCard): Int = when (card.rank) {
        CardRank.ACE -> 11
        CardRank.TEN -> 10
        CardRank.KING -> 4
        CardRank.QUEEN -> 3
        CardRank.JACK -> 2
        CardRank.NINE -> 0
        else -> 0
    }

    fun marriagePoints(suit: CardSuit): Int = when (suit) {
        CardSuit.HEARTS -> 100
        CardSuit.DIAMONDS -> 80
        CardSuit.CLUBS -> 60
        CardSuit.SPADES -> 40
    }

    fun sortHand(cards: List<ClassicCard>): List<ClassicCard> {
        val suitOrder = mapOf(
            CardSuit.HEARTS to 0,
            CardSuit.DIAMONDS to 1,
            CardSuit.CLUBS to 2,
            CardSuit.SPADES to 3
        )
        return cards.sortedWith(
            compareBy<ClassicCard> { suitOrder[it.suit] ?: 4 }
                .thenBy { trickStrength(it.rank) }
        )
    }

    fun findMarriagesInHand(hand: List<ClassicCard>): List<CardSuit> {
        return CardSuit.entries.filter { suit ->
            val hasKing = hand.any { it.suit == suit && it.rank == CardRank.KING }
            val hasQueen = hand.any { it.suit == suit && it.rank == CardRank.QUEEN }
            hasKing && hasQueen
        }
    }

    fun maxAllowedBid(hand: List<ClassicCard>): Int {
        val marriagesSum = findMarriagesInHand(hand).sumOf { marriagePoints(it) }
        return 120 + marriagesSum
    }

    fun canDeclareMarriageWithCard(card: ClassicCard, hand: List<ClassicCard>): Boolean {
        if (card.rank != CardRank.KING && card.rank != CardRank.QUEEN) return false
        val partnerRank = if (card.rank == CardRank.KING) CardRank.QUEEN else CardRank.KING
        return hand.any { it.suit == card.suit && it.rank == partnerRank }
    }

    fun getValidCards(
        hand: List<ClassicCard>,
        leadSuit: CardSuit?,
        trumpSuit: CardSuit?
    ): List<ClassicCard> {
        if (hand.isEmpty()) return emptyList()
        if (leadSuit == null) return hand

        val sameSuit = hand.filter { it.suit == leadSuit }
        if (sameSuit.isNotEmpty()) return sameSuit

        if (trumpSuit != null) {
            val trumps = hand.filter { it.suit == trumpSuit }
            if (trumps.isNotEmpty()) return trumps
        }

        return hand
    }

    fun determineTrickWinner(
        trick: List<ThousandTrickCard>,
        leadSuit: CardSuit,
        trumpSuit: CardSuit?
    ): Int {
        if (trumpSuit != null) {
            val trumpCards = trick.filter { it.card.suit == trumpSuit }
            if (trumpCards.isNotEmpty()) {
                return trumpCards.maxBy { trickStrength(it.card.rank) }.playerIndex
            }
        }
        return trick
            .filter { it.card.suit == leadSuit }
            .maxBy { trickStrength(it.card.rank) }
            .playerIndex
    }

    fun roundToFive(points: Int): Int {
        if (points <= 0) return 0
        val rem = points % 5
        return if (rem >= 3) points + (5 - rem) else points - rem
    }
}
