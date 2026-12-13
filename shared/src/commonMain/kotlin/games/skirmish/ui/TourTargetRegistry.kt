package games.skirmish.ui

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

enum class TourTarget {
    DECK_AND_TRUMP,
    PLAYER_STATS,
    TABLE_ZONE,
    PLAYER_HAND
}

object TourTargetRegistry {
    val bounds = mutableStateMapOf<TourTarget, Rect>()
}

fun Modifier.tourTarget(target: TourTarget): Modifier = this.onGloballyPositioned { coords ->
    TourTargetRegistry.bounds[target] = coords.boundsInRoot()
}
