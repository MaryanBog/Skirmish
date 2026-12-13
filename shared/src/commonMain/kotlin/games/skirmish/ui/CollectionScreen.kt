package games.skirmish.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import games.skirmish.model.CardCatalog
import games.skirmish.model.Faction
import games.skirmish.model.FighterCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun CollectionScreen(onBack: () -> Unit) {
    val selectedFaction = remember { mutableStateOf(Faction.HUMAN) }
    val inspectedCard = remember { mutableStateOf<FighterCard?>(null) }

    val filteredCards = remember(selectedFaction.value) {
        CardCatalog.allCards.filter { it.faction == selectedFaction.value }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(AppColors.Background).padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${stringResource(Res.string.collection_title)} (${filteredCards.size})",
                color = AppColors.AccentBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
            OutlinedButton(
                onClick = onBack,
                shape = AppStyles.ChipShape,
                border = AppStyles.SubtleBorder,
                colors = AppStyles.secondaryButtonColors(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(text = stringResource(Res.string.btn_close), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(Faction.entries) { faction ->
                val isSel = selectedFaction.value == faction
                OutlinedButton(
                    onClick = { selectedFaction.value = faction },
                    shape = AppStyles.ChipShape,
                    border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) faction.accentColor else AppColors.BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = if (isSel) faction.accentColor.copy(alpha = 0.18f) else AppColors.CardBackground,
                        contentColor = if (isSel) faction.accentColor else AppColors.TextSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Image(
                        painter = painterResource(faction.emblem),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(faction.accentColor),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(text = stringResource(faction.titleRes), fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                    FighterCardView(
                        card = card,
                        isTrump = false,
                        onClick = { inspectedCard.value = card }
                    )
                }
            }
        }
    }

    val card = inspectedCard.value
    if (card != null) {
        val tierRes = when {
            card.isEpic -> Res.string.card_tier_epic
            card.isUpgraded -> Res.string.card_tier_upgraded
            else -> Res.string.card_tier_base
        }

        Dialog(onDismissRequest = { inspectedCard.value = null }) {
            Surface(
                shape = AppStyles.DialogShape,
                color = AppColors.SurfaceDark,
                border = BorderStroke(1.dp, card.faction.accentColor.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, card.faction.accentColor),
                        modifier = Modifier.width(116.dp).height(160.dp)
                    ) {
                        Image(
                            painter = painterResource(card.portrait),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Image(
                                painter = painterResource(card.faction.emblem),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(card.faction.accentColor),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(card.nameRes),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }

                        Text(
                            text = stringResource(card.faction.titleRes),
                            color = card.faction.accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(text = stringResource(tierRes), color = AppColors.AccentSoft, fontSize = 12.sp)
                        Text(
                            text = stringResource(Res.string.card_power_label, card.power),
                            color = AppColors.AccentGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )

                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { inspectedCard.value = null },
                            shape = AppStyles.ButtonShape,
                            colors = AppStyles.primaryButtonColors(),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(text = stringResource(Res.string.btn_close), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
