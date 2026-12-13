package games.solitaire.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.model.CardSuit
import common.ui.HexGridBackground
import games.solitaire.engine.SolitaireEngine
import games.solitaire.model.SolitaireSelection
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun SolitaireTableScreen(
    engine: SolitaireEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state
    val collectedCount = s.foundations.values.sumOf { it.size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Верхняя панель: Счётчик собранных карт (из 52) + Ходы + Автосбор/Новая игра + Меню
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.SurfaceDark, AppStyles.TableShape)
                .border(AppStyles.SubtleBorder, AppStyles.TableShape)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(AppColors.CardBackground, AppStyles.ChipShape)
                        .border(1.dp, AppColors.AccentTrump, AppStyles.ChipShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$collectedCount / 52",
                        color = AppColors.AccentTrump,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(AppColors.CardBackground, AppStyles.ChipShape)
                        .border(AppStyles.SubtleBorder, AppStyles.ChipShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.sol_moves, s.moves),
                        color = AppColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                if (s.canAutoFinish) {
                    Button(
                        onClick = { engine.autoFinish() },
                        shape = AppStyles.ChipShape,
                        colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.AccentSuccessBtn),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.sol_auto_finish),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { engine.startNewGame() },
                        shape = AppStyles.ChipShape,
                        border = AppStyles.SubtleBorder,
                        colors = AppStyles.secondaryButtonColors(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.sol_new_game),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenMenu,
                modifier = Modifier.height(32.dp),
                border = AppStyles.AccentBorder,
                colors = AppStyles.accentOutlinedColors(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                shape = AppStyles.ChipShape
            ) {
                Text(text = "☰", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppColors.AccentBright)
            }
        }

        // 2. Игровое поле Косынки: верхний ряд (Колода + Сброс + 4 Дома) и 7 столбцов
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 4.dp)
                .clip(AppStyles.TableShape)
                .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
        ) {
            val isLandscape = maxWidth > maxHeight
            val gap = if (isLandscape) 6.dp else 3.dp
            val horizontalPad = 6.dp
            val availableWidth = maxWidth - horizontalPad * 2 - gap * 6
            val cardW = (availableWidth / 7f).coerceIn(40.dp, 86.dp)
            val cardH = if (isLandscape) (cardW * 1.15f).coerceAtMost(84.dp) else (cardW * 1.38f).coerceAtMost(76.dp)

            val faceDownStep = if (isLandscape) 10.dp else 12.dp
            val faceUpStep = if (isLandscape) 17.dp else 20.dp

            HexGridBackground(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 6.dp else 10.dp)
            ) {
                // Верхний ряд из 7 слотов: [Колода] [Сброс] [Пусто] [Дом 1] [Дом 2] [Дом 3] [Дом 4]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Слот 1: Колода
                    if (s.stock.isNotEmpty()) {
                        SolitaireFaceDownCard(
                            width = cardW,
                            height = cardH,
                            onClick = { engine.onStockTap() }
                        )
                    } else {
                        SolitaireEmptySlot(
                            width = cardW,
                            height = cardH,
                            labelHint = "↻",
                            onClick = { engine.onStockTap() }
                        )
                    }

                    // Слот 2: Сброс (верхняя открытая карта из колоды)
                    val topWaste = s.waste.lastOrNull()
                    if (topWaste != null) {
                        SolitaireFaceUpCard(
                            card = topWaste,
                            width = cardW,
                            height = cardH,
                            isSelected = s.selection == SolitaireSelection.Waste,
                            onClick = { engine.onWasteTap() }
                        )
                    } else {
                        SolitaireEmptySlot(width = cardW, height = cardH)
                    }

                    // Слот 3: Разделитель между колодой и домами
                    Spacer(modifier = Modifier.width(cardW))

                    // Слоты 4–7: Четыре верхних «дома» (Базы по мастям)
                    CardSuit.entries.forEach { suit ->
                        val pile = s.foundations[suit].orEmpty()
                        val topFoundation = pile.lastOrNull()
                        val isSelected = s.selection == SolitaireSelection.Foundation(suit)
                        if (topFoundation != null) {
                            SolitaireFaceUpCard(
                                card = topFoundation,
                                width = cardW,
                                height = cardH,
                                isSelected = isSelected,
                                onClick = { engine.onFoundationTap(suit) }
                            )
                        } else {
                            SolitaireEmptySlot(
                                width = cardW,
                                height = cardH,
                                suitHint = suit,
                                onClick = { engine.onFoundationTap(suit) }
                            )
                        }
                    }
                }

                // Баннер победы или игровое поле из 7 столбцов
                if (s.isWon) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .background(AppColors.SurfaceDark.copy(alpha = 0.94f), AppStyles.DialogShape)
                                .border(AppStyles.AccentBorder, AppStyles.DialogShape)
                                .padding(20.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.sol_win),
                                color = AppColors.AccentTrump,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { engine.startNewGame() },
                                shape = AppStyles.ButtonShape,
                                colors = AppStyles.primaryButtonColors()
                            ) {
                                Text(
                                    text = stringResource(Res.string.sol_new_game),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.Top
                    ) {
                        s.tableau.forEachIndexed { colIdx, column ->
                            if (column.isEmpty()) {
                                SolitaireEmptySlot(
                                    width = cardW,
                                    height = cardH,
                                    labelHint = "K",
                                    onClick = { engine.onTableauTap(colIdx, null) }
                                )
                            } else {
                                var currentY = 0.dp
                                val offsets = column.mapIndexed { idx, item ->
                                    val y = currentY
                                    if (idx < column.lastIndex) {
                                        currentY += if (item.isFaceUp) faceUpStep else faceDownStep
                                    }
                                    y
                                }
                                val totalColHeight = currentY + cardH

                                Box(
                                    modifier = Modifier
                                        .width(cardW)
                                        .height(totalColHeight)
                                ) {
                                    column.forEachIndexed { cardIdx, item ->
                                        val yOffset = offsets[cardIdx]
                                        val sel = s.selection
                                        val isSelected = sel is SolitaireSelection.Tableau &&
                                                sel.columnIndex == colIdx &&
                                                cardIdx >= sel.cardIndex

                                        if (item.isFaceUp) {
                                            SolitaireFaceUpCard(
                                                card = item.card,
                                                width = cardW,
                                                height = cardH,
                                                isSelected = isSelected,
                                                onClick = { engine.onTableauTap(colIdx, cardIdx) },
                                                modifier = Modifier.offset(y = yOffset)
                                            )
                                        } else {
                                            SolitaireFaceDownCard(
                                                width = cardW,
                                                height = cardH,
                                                modifier = Modifier.offset(y = yOffset)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
