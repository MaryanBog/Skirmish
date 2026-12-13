package games.skirmish.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class FighterCard(
    val id: String,
    val nameRes: StringResource,
    val faction: Faction,
    val power: Int,
    val isUpgraded: Boolean,
    val isEpic: Boolean = false,
    val portrait: DrawableResource
)
