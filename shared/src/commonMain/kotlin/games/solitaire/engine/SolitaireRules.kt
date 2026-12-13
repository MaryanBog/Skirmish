package games.solitaire.engine

import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.solitaire.model.TableauCard

object SolitaireRules {

    private fun solitaireRankValue(rank: CardRank): Int {
        return if (rank == CardRank.ACE) 1 else rank.value
    }

    fun canMoveToTableau(movingTopCard: ClassicCard, targetColumn: List<TableauCard>): Boolean {
        if (targetColumn.isEmpty()) {
            return movingTopCard.rank == CardRank.KING
        }
        val targetBottom = targetColumn.last()
        if (!targetBottom.isFaceUp) return false

        val isOppositeColor = movingTopCard.suit.isRed != targetBottom.card.suit.isRed
        val isOneRankLower = solitaireRankValue(movingTopCard.rank) == solitaireRankValue(targetBottom.card.rank) - 1
        return isOppositeColor && isOneRankLower
    }

    fun canMoveToFoundation(card: ClassicCard, targetSuit: CardSuit, foundationPile: List<ClassicCard>): Boolean {
        if (card.suit != targetSuit) return false
        if (foundationPile.isEmpty()) {
            return card.rank == CardRank.ACE
        }
        val topCard = foundationPile.last()
        return solitaireRankValue(card.rank) == solitaireRankValue(topCard.rank) + 1
    }
}
