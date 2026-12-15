package common.model

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource
import skirmish.shared.generated.resources.*

enum class CardSuit(
    val isRed: Boolean,
    val accentColor: Color,
    val flagIcon: DrawableResource
) {
    HEARTS(
        isRed = true,
        accentColor = Color(0xFFE53935),
        flagIcon = Res.drawable.ace_hearts
    ),
    DIAMONDS(
        isRed = true,
        accentColor = Color(0xFFFF7043),
        flagIcon = Res.drawable.ace_diamonds
    ),
    SPADES(
        isRed = false,
        accentColor = Color(0xFF4A90E2),
        flagIcon = Res.drawable.ace_spades
    ),
    CLUBS(
        isRed = false,
        accentColor = Color(0xFF26A69A),
        flagIcon = Res.drawable.ace_clubs
    )
}

enum class CardRank(val value: Int, val shortLabel: String) {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A")
}

data class ClassicCard(
    val suit: CardSuit,
    val rank: CardRank,
    val isJoker: Boolean = false,
    val jokerVariant: String? = null
) {
    val id: String = if (isJoker) "joker_${jokerVariant ?: "unknown"}" else "${suit.name}_${rank.value}"

    val displayLabel: String
        get() = if (isJoker) "Joker" else rank.shortLabel

    val figureArt: DrawableResource?
        get() {
            if (isJoker) {
                return when (jokerVariant) {
                    "black" -> Res.drawable.joker_black
                    "red" -> Res.drawable.joker_red
                    else -> null
                }
            }
            return when (suit) {
                CardSuit.HEARTS -> when (rank) {
                    CardRank.KING -> Res.drawable.king_trump
                    CardRank.QUEEN -> Res.drawable.queen_melania
                    CardRank.JACK -> Res.drawable.jack_musk
                    else -> null
                }
                CardSuit.SPADES -> when (rank) {
                    CardRank.KING -> Res.drawable.king_macron
                    CardRank.QUEEN -> Res.drawable.queen_meloni
                    CardRank.JACK -> Res.drawable.jack_starmer
                    else -> null
                }
                CardSuit.CLUBS -> when (rank) {
                    CardRank.KING -> Res.drawable.king_clubs
                    CardRank.QUEEN -> Res.drawable.queen_clubs
                    CardRank.JACK -> Res.drawable.jack_clubs
                    else -> null
                }
                CardSuit.DIAMONDS -> when (rank) {
                    CardRank.KING -> Res.drawable.king_xi
                    CardRank.QUEEN -> Res.drawable.queen_peng
                    CardRank.JACK -> Res.drawable.jack_li
                    else -> null
                }
            }
        }

    fun beats(attackCard: ClassicCard, trumpSuit: CardSuit): Boolean {
        if (isJoker || attackCard.isJoker) return false
        if (suit == attackCard.suit) {
            return rank.value > attackCard.rank.value
        }
        return suit == trumpSuit && attackCard.suit != trumpSuit
    }

    companion object {
        fun buildDeck(use52Cards: Boolean = true, includeJokers: Boolean = false): List<ClassicCard> {
            val ranks = if (use52Cards) {
                CardRank.entries
            } else {
                CardRank.entries.filter { it.value >= 6 }
            }
            val deck = CardSuit.entries.flatMap { suit ->
                ranks.map { rank -> ClassicCard(suit = suit, rank = rank) }
            }
            return if (includeJokers) {
                deck + listOf(
                    ClassicCard(suit = CardSuit.SPADES, rank = CardRank.ACE, isJoker = true, jokerVariant = "black"),
                    ClassicCard(suit = CardSuit.HEARTS, rank = CardRank.ACE, isJoker = true, jokerVariant = "red")
                )
            } else deck
        }
    }
}