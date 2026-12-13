package games.skirmish.model

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import skirmish.shared.generated.resources.*
import theme.AppColors

enum class Faction(
    val titleRes: StringResource,
    val isPlayableTrump: Boolean,
    val emblem: DrawableResource,
    val accentColor: Color
) {
    HUMAN(Res.string.faction_human, true, Res.drawable.faction_emblem_0, AppColors.FactionHuman),
    NEUTRAL(Res.string.faction_neutral, false, Res.drawable.faction_emblem_1, AppColors.FactionNeutral),
    SYNTHETIC(Res.string.faction_synthetic, true, Res.drawable.faction_emblem_2, AppColors.FactionSynthetic),
    ARACHNID(Res.string.faction_arachnid, true, Res.drawable.faction_emblem_3, AppColors.FactionArachnid),
    CRYSTALLID(Res.string.faction_crystallid, true, Res.drawable.faction_emblem_4, AppColors.FactionCrystallid),
    THERMID(Res.string.faction_thermid, true, Res.drawable.faction_emblem_5, AppColors.FactionThermid),
    AMPHIBIAN(Res.string.faction_amphibian, true, Res.drawable.faction_emblem_6, AppColors.FactionAmphibian),
    MYCELID(Res.string.faction_mycelid, true, Res.drawable.faction_emblem_7, AppColors.FactionMycelid),
    SYMBIONT(Res.string.faction_symbiont, true, Res.drawable.faction_emblem_8, AppColors.FactionSymbiont)
}
