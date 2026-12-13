package games.durak.ui
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import common.model.CardSuit
import common.model.ClassicCard
import common.ui.ClassicCardView
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.Res
import skirmish.shared.generated.resources.hub_game_durak_title
import theme.AppColors
import theme.AppStyles
@Composable
fun DurakCollectionScreen(
    use52Cards: Boolean,
    onBack: () -> Unit
) {
    val selectedSuit = remember { mutableStateOf(CardSuit.HEARTS) }
    val inspectedCard = remember { mutableStateOf<ClassicCard?>(null) }
    val deckCards = remember(use52Cards) {
        ClassicCard.buildDeck(use52Cards = use52Cards)
    }
    val filteredCards = remember(deckCards, selectedSuit.value) {
        deckCards.filter { it.suit == selectedSuit.value }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val titleText = stringResource(Res.string.hub_game_durak_title) +
                    " (" + filteredCards.size + "/" + deckCards.size + ")"
            Text(
                text = titleText,
                color = AppColors.AccentBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.size(34.dp),
                shape = AppStyles.ChipShape,
                border = AppStyles.SubtleBorder,
                colors = AppStyles.secondaryButtonColors(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "✕",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
            }
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CardSuit.entries) { suit ->
                val isSel = selectedSuit.value == suit
                OutlinedButton(
                    onClick = { selectedSuit.value = suit },
                    shape = AppStyles.ChipShape,
                    border = BorderStroke(
                        if (isSel) 1.5.dp else 1.dp,
                        if (isSel) suit.accentColor else AppColors.BorderSubtle
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = if (isSel) suit.accentColor.copy(alpha = 0.22f) else AppColors.CardBackground,
                        contentColor = if (isSel) Color.White else AppColors.TextSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(suit.flagIcon),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 100.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredCards, key = { it.id }) { card ->
                Box(contentAlignment = Alignment.Center) {
                    ClassicCardView(
                        card = card,
                        isTrump = false,
                        compact = false,
                        onClick = { inspectedCard.value = card }
                    )
                }
            }
        }
    }
    val card = inspectedCard.value
    if (card != null) {
        Dialog(onDismissRequest = { inspectedCard.value = null }) {
            Surface(
                shape = AppStyles.DialogShape,
                color = AppColors.SurfaceDark,
                border = BorderStroke(1.dp, card.suit.accentColor.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(card.suit.flagIcon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = card.rank.shortLabel,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { inspectedCard.value = null },
                            modifier = Modifier.size(32.dp),
                            shape = AppStyles.ChipShape,
                            border = AppStyles.SubtleBorder,
                            colors = AppStyles.secondaryButtonColors(),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "✕",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }
                    }
                    ClassicCardView(
                        card = card,
                        isTrump = false,
                        compact = false
                    )
                }
            }
        }
    }
}