package games.bridge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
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
import common.model.CardRank
import common.model.CardSuit
import common.ui.CardBackView
import common.ui.ClassicCardView
import common.ui.HexGridBackground
import games.bridge.engine.BridgeRules
import games.bridge.model.BridgePhase
import games.bridge.model.BridgeState
import games.skirmish.engine.BotArchetype
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun BridgeTableZone(
    state: BridgeState,
    isLandscape: Boolean,
    onDraw: () -> Unit,
    onPass: () -> Unit,
    onNextRound: () -> Unit,
    onRestartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(AppStyles.TableShape)
            .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
    ) {
        HexGridBackground(modifier = Modifier.matchParentSize())

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Левая колонка (равна правой по весу): последний ход и статус
                Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BridgeLastActionChip(state = state)
                    BridgeStatusBanner(state = state)
                }

                // Центр стола: Колода + Карта сброса + Индикатор активной масти
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CardBackView(compact = true)
                        Text(
                            text = state.drawPile.size.toString(),
                            color = AppColors.TextOnLightTable,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }

                    val topCard = state.topDiscard
                    if (topCard != null) {
                        ClassicCardView(
                            card = topCard,
                            isTrump = false,
                            compact = true
                        )
                    }

                    ActiveSuitBadge(suit = state.activeSuit)
                }

                // Правая колонка (равна левой по весу): кнопки действия
                Box(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BridgeActionButtons(
                        state = state,
                        onDraw = onDraw,
                        onPass = onPass,
                        onNextRound = onNextRound,
                        onRestartMatch = onRestartMatch,
                        modifier = Modifier.widthIn(max = 148.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CardBackView(compact = false)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.drawPile.size.toString(),
                            color = AppColors.TextOnLightTable,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }

                    val topCard = state.topDiscard
                    if (topCard != null) {
                        ClassicCardView(
                            card = topCard,
                            isTrump = false,
                            compact = true
                        )
                    }

                    ActiveSuitBadge(suit = state.activeSuit)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BridgeLastActionChip(state = state)
                    BridgeStatusBanner(state = state)
                }
            }
        }
    }
}

@Composable
fun BridgeActionButtons(
    state: BridgeState,
    onDraw: () -> Unit,
    onPass: () -> Unit,
    onNextRound: () -> Unit,
    onRestartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state.phase) {
        BridgePhase.ROUND_OVER -> {
            Button(
                onClick = onNextRound,
                shape = AppStyles.ButtonShape,
                colors = AppStyles.primaryButtonColors(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = stringResource(Res.string.br_next_round),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        BridgePhase.MATCH_WIN, BridgePhase.MATCH_LOSE -> {
            Button(
                onClick = onRestartMatch,
                shape = AppStyles.ButtonShape,
                colors = AppStyles.primaryButtonColors(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = stringResource(Res.string.br_new_match),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        else -> {
            if (state.isHumanTurn) {
                if (!state.hasDrawnThisTurn && state.stackedRankValue == null) {
                    Button(
                        onClick = onDraw,
                        shape = AppStyles.ButtonShape,
                        colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.AccentSuccessBtn),
                        modifier = modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.br_draw),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Button(
                        onClick = onPass,
                        shape = AppStyles.ButtonShape,
                        colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.DangerButton),
                        modifier = modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.br_pass),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSuitBadge(suit: CardSuit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .background(AppColors.SurfaceDark.copy(alpha = 0.94f), AppStyles.ButtonShape)
            .border(2.dp, suit.accentColor, AppStyles.ButtonShape)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Image(
            painter = painterResource(suit.flagIcon),
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = suitToSymbol(suit),
            color = suit.accentColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun BridgeLastActionChip(state: BridgeState) {
    val actorIdx = state.lastActorIndex ?: return
    val actorName = if (actorIdx == 0) {
        stringResource(Res.string.pk_you)
    } else {
        stringResource(BotArchetype.forPlayerIndex(actorIdx).shortNameRes)
    }

    val played = state.lastPlayedCard
    val actionSummary = when {
        played != null -> {
            val suitSymbol = suitToSymbol(played.suit)
            val effect = when {
                BridgeRules.isKingOfSpades(played) -> " (+4🃏)"
                played.rank == CardRank.SEVEN -> " (+2🃏)"
                played.rank == CardRank.SIX -> " (+1🃏)"
                played.rank == CardRank.ACE -> " (⊘)"
                played.rank == CardRank.QUEEN -> " → ${suitToSymbol(state.activeSuit)}"
                else -> ""
            }
            "$actorName: ${played.rank.shortLabel}$suitSymbol$effect"
        }
        state.lastDrewCard -> "$actorName: +1 🃏"
        else -> return
    }

    Box(
        modifier = Modifier
            .background(AppColors.CardBackground.copy(alpha = 0.92f), AppStyles.ChipShape)
            .border(1.dp, AppColors.AccentTrump.copy(alpha = 0.8f), AppStyles.ChipShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = actionSummary,
            color = AppColors.AccentTrump,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun BridgeStatusBanner(state: BridgeState) {
    val text = when (state.phase) {
        BridgePhase.MATCH_WIN -> stringResource(Res.string.br_match_win)
        BridgePhase.MATCH_LOSE -> {
            val score = state.humanPlayer?.score ?: 101
            stringResource(Res.string.br_match_lose, score)
        }
        BridgePhase.ROUND_OVER -> {
            if (state.roundWinnerIndex == 0) {
                stringResource(Res.string.br_round_win)
            } else {
                val winnerName = stringResource(BotArchetype.forPlayerIndex(state.roundWinnerIndex).shortNameRes)
                val added = state.lastRoundPointsAdded[0] ?: 0
                stringResource(Res.string.br_round_lose, winnerName, added)
            }
        }
        else -> if (state.activePlayerIndex == 0) {
            stringResource(Res.string.br_your_turn)
        } else {
            val botName = stringResource(BotArchetype.forPlayerIndex(state.activePlayerIndex).shortNameRes)
            stringResource(Res.string.br_bot_turn, botName)
        }
    }

    val bg = when {
        state.phase == BridgePhase.MATCH_WIN ||
                (state.phase == BridgePhase.ROUND_OVER && state.roundWinnerIndex == 0) -> AppColors.AccentSuccessBtn.copy(alpha = 0.92f)
        state.phase == BridgePhase.MATCH_LOSE ||
                (state.phase == BridgePhase.ROUND_OVER && state.roundWinnerIndex != 0) -> AppColors.DangerButton.copy(alpha = 0.92f)
        else -> AppColors.SurfaceDark.copy(alpha = 0.88f)
    }

    Box(
        modifier = Modifier
            .background(bg, AppStyles.ChipShape)
            .border(AppStyles.SubtleBorder, AppStyles.ChipShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

private fun suitToSymbol(suit: CardSuit): String = when (suit) {
    CardSuit.HEARTS -> "♥"
    CardSuit.DIAMONDS -> "♦"
    CardSuit.SPADES -> "♠"
    CardSuit.CLUBS -> "♣"
}
