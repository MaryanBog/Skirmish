package games.thousand.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.model.CardSuit
import common.ui.ClassicCardView
import common.ui.HexGridBackground
import games.skirmish.engine.BotArchetype
import games.thousand.engine.ThousandRules
import games.thousand.model.ThousandPhase
import games.thousand.model.ThousandState
import games.thousand.model.ThousandTrickCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun ThousandTableZone(
    state: ThousandState,
    isLandscape: Boolean,
    maxHumanBid: Int,
    onRaiseBid: (Int) -> Unit,
    onPassBid: () -> Unit,
    onConfirmDiscards: () -> Unit,
    canSurrender: Boolean,
    onSurrenderRound: () -> Unit,
    onConfirmFinalBid: (Int) -> Unit,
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
                Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ContractAndTrumpBadge(state = state)
                    ThousandStatusBanner(state = state)
                }

                CenterTableContent(
                    state = state,
                    compact = true
                )

                Box(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ThousandActionButtons(
                        state = state,
                        maxHumanBid = maxHumanBid,
                        onRaiseBid = onRaiseBid,
                        onPassBid = onPassBid,
                        onConfirmDiscards = onConfirmDiscards,
                        canSurrender = canSurrender,
                        onSurrenderRound = onSurrenderRound,
                        onConfirmFinalBid = onConfirmFinalBid,
                        onNextRound = onNextRound,
                        onRestartMatch = onRestartMatch,
                        modifier = Modifier.widthIn(max = 230.dp)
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
                ContractAndTrumpBadge(state = state)

                CenterTableContent(
                    state = state,
                    compact = true
                )

                ThousandStatusBanner(state = state)
            }
        }
    }
}

@Composable
private fun CenterTableContent(
    state: ThousandState,
    compact: Boolean
) {
    when {
        state.phase == ThousandPhase.TALON_REVEAL && state.talon.isNotEmpty() -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(Res.string.th_talon_title),
                    color = AppColors.AccentGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.talon.forEach { card ->
                        ClassicCardView(
                            card = card,
                            isTrump = false,
                            isHighlighted = true,
                            compact = compact
                        )
                    }
                }
            }
        }

        state.phase == ThousandPhase.ROUND_OVER -> {
            Column(
                modifier = Modifier
                    .background(AppColors.SurfaceDark.copy(alpha = 0.92f), AppStyles.TableShape)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.players.forEach { player ->
                    val name = if (player.isHuman) stringResource(Res.string.pk_you)
                    else stringResource(BotArchetype.forPlayerIndex(player.index).shortNameRes)
                    val delta = state.lastRoundDeltaByPlayer[player.index] ?: 0
                    val before = player.totalScore - delta
                    val signed = if (delta >= 0) "+$delta" else "$delta"
                    Text(
                        text = "$name: $before ($signed) = ${player.totalScore}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        state.currentTrick.isNotEmpty() -> {
            val lead = state.leadSuit
            val winningPlayerIdx = if (lead != null) {
                ThousandRules.determineTrickWinner(state.currentTrick, lead, state.trumpSuit)
            } else null

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.currentTrick.forEach { trickCard ->
                    ThousandTrickCardSlot(
                        trickCard = trickCard,
                        isWinning = trickCard.playerIndex == winningPlayerIdx,
                        compact = compact
                    )
                }
            }
        }

        else -> {
            val placeholderText = when (state.phase) {
                ThousandPhase.BIDDING -> stringResource(Res.string.th_bidding_box, state.currentBid)
                ThousandPhase.DISCARDING -> "${state.selectedDiscardIds.size} / 2 🃏"
                ThousandPhase.DECLARE_BID -> stringResource(Res.string.th_declare_box, state.currentBid)
                ThousandPhase.ROUND_OVER -> {
                    val delta = state.lastRoundDeltaByPlayer[0] ?: 0
                    val deltaStr = if (delta >= 0) "+$delta" else "$delta"
                    stringResource(Res.string.th_round_over, deltaStr)
                }
                else -> stringResource(Res.string.th_table_waiting)
            }
            Box(
                modifier = Modifier
                    .height(if (compact) 104.dp else 116.dp)
                    .widthIn(min = 210.dp)
                    .background(AppColors.SurfaceDark.copy(alpha = 0.45f), AppStyles.TableShape)
                    .border(1.dp, AppColors.BorderMuted.copy(alpha = 0.5f), AppStyles.TableShape)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = placeholderText,
                    color = AppColors.TextOnLightTable.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ThousandTrickCardSlot(
    trickCard: ThousandTrickCard,
    isWinning: Boolean,
    compact: Boolean
) {
    val ownerName = if (trickCard.playerIndex == 0) {
        stringResource(Res.string.pk_you)
    } else {
        stringResource(BotArchetype.forPlayerIndex(trickCard.playerIndex).shortNameRes)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        ClassicCardView(
            card = trickCard.card,
            isTrump = false,
            isHighlighted = isWinning,
            compact = compact
        )
        Box(
            modifier = Modifier
                .background(
                    if (isWinning) AppColors.AccentGold.copy(alpha = 0.25f) else AppColors.SurfaceDark.copy(alpha = 0.85f),
                    AppStyles.ChipShape
                )
                .border(
                    1.dp,
                    if (isWinning) AppColors.AccentGold else AppColors.BorderMuted,
                    AppStyles.ChipShape
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = ownerName,
                color = if (isWinning) AppColors.AccentGold else AppColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun ContractAndTrumpBadge(state: ThousandState) {
    val bidderName = if (state.bidderIndex == 0) {
        stringResource(Res.string.pk_you)
    } else {
        stringResource(BotArchetype.forPlayerIndex(state.bidderIndex).shortNameRes)
    }
    val trump = state.trumpSuit

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(AppColors.SurfaceDark.copy(alpha = 0.9f), AppStyles.ChipShape)
                .border(1.dp, AppColors.AccentGold.copy(alpha = 0.8f), AppStyles.ChipShape)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = stringResource(Res.string.th_contract_chip, bidderName, state.currentBid),
                color = AppColors.AccentGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
        }

        if (trump != null) {
            Row(
                modifier = Modifier
                    .background(AppColors.SurfaceDark.copy(alpha = 0.9f), AppStyles.ChipShape)
                    .border(1.dp, trump.accentColor, AppStyles.ChipShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(trump.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = suitSymbol(trump),
                    color = trump.accentColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun ThousandActionButtons(
    state: ThousandState,
    maxHumanBid: Int,
    onRaiseBid: (Int) -> Unit,
    onPassBid: () -> Unit,
    onConfirmDiscards: () -> Unit,
    canSurrender: Boolean,
    onSurrenderRound: () -> Unit,
    onConfirmFinalBid: (Int) -> Unit,
    onNextRound: () -> Unit,
    onRestartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state.phase) {
        ThousandPhase.BIDDING -> {
            if (state.activePlayerIndex == 0) {
                val next5 = state.currentBid + 5
                val canRaise5 = next5 <= maxHumanBid
                val isForcedHundred = state.bidderIndex == 0 &&
                        state.players.count { !it.hasPassedBid } == 3 &&
                        state.currentBid == ThousandRules.MIN_BID

                Row(
                    modifier = modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (canRaise5) {
                        Button(
                            onClick = { onRaiseBid(next5) },
                            shape = AppStyles.ButtonShape,
                            colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.AccentSuccessBtn),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text(
                                text = "$next5",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (!isForcedHundred) {
                        OutlinedButton(
                            onClick = onPassBid,
                            shape = AppStyles.ButtonShape,
                            border = AppStyles.DangerBorder,
                            colors = AppStyles.dangerOutlinedColors(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.th_pass_btn),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        ThousandPhase.DISCARDING -> {
            if (state.bidderIndex == 0) {
                val ready = state.selectedDiscardIds.size == 2
                val halfPenalty = ThousandRules.roundToFive(state.currentBid / 2)

                Row(
                    modifier = modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onConfirmDiscards,
                        enabled = ready,
                        shape = AppStyles.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = AppColors.AccentSuccessBtn,
                            disabledBackgroundColor = AppColors.BadgeDark
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.th_discard_btn, state.selectedDiscardIds.size),
                            color = if (ready) Color.White else AppColors.TextMuted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    if (canSurrender) {
                        OutlinedButton(
                            onClick = onSurrenderRound,
                            shape = AppStyles.ButtonShape,
                            border = AppStyles.DangerBorder,
                            colors = AppStyles.dangerOutlinedColors(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.th_surrender_btn, halfPenalty),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        ThousandPhase.DECLARE_BID -> {
            if (state.bidderIndex == 0) {
                val minContract = state.currentBid
                val effectiveMax = maxHumanBid.coerceAtLeast(minContract)
                var declaredBid by remember(state.roundNumber, state.currentBid) {
                    mutableStateOf(minContract)
                }

                Row(
                    modifier = modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (declaredBid - 5 >= minContract) declaredBid -= 5 },
                        enabled = declaredBid - 5 >= minContract,
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.SubtleBorder,
                        colors = AppStyles.secondaryButtonColors(),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.width(42.dp).height(40.dp)
                    ) {
                        Text("-5", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onConfirmFinalBid(declaredBid) },
                        shape = AppStyles.ButtonShape,
                        colors = AppStyles.primaryButtonColors(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.th_play_bid_btn, declaredBid),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { if (declaredBid + 5 <= effectiveMax) declaredBid += 5 },
                        enabled = declaredBid + 5 <= effectiveMax,
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.AccentBorder,
                        colors = AppStyles.accentOutlinedColors(),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.width(42.dp).height(40.dp)
                    ) {
                        Text("+5", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        ThousandPhase.ROUND_OVER -> {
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
                    fontSize = 12.sp
                )
            }
        }

        ThousandPhase.MATCH_WIN, ThousandPhase.MATCH_LOSE -> {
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
                    fontSize = 12.sp
                )
            }
        }

        else -> Unit
    }
}

@Composable
private fun ThousandStatusBanner(state: ThousandState) {
    val text = when (state.phase) {
        ThousandPhase.BIDDING -> if (state.activePlayerIndex == 0) {
            stringResource(Res.string.th_your_bid)
        } else {
            val botName = stringResource(BotArchetype.forPlayerIndex(state.activePlayerIndex).shortNameRes)
            stringResource(Res.string.th_bot_bid, botName)
        }
        ThousandPhase.TALON_REVEAL -> {
            val winnerName = if (state.bidderIndex == 0) {
                stringResource(Res.string.pk_you)
            } else {
                stringResource(BotArchetype.forPlayerIndex(state.bidderIndex).shortNameRes)
            }
            stringResource(Res.string.th_talon_won, winnerName, state.currentBid)
        }
        ThousandPhase.DISCARDING -> stringResource(Res.string.th_discard_hint)
        ThousandPhase.DECLARE_BID -> stringResource(Res.string.th_declare_hint)
        ThousandPhase.TRICK_CLEANUP -> {
            val winnerIdx = state.lastTrickWinnerIndex ?: 0
            val winnerName = if (winnerIdx == 0) {
                stringResource(Res.string.pk_you)
            } else {
                stringResource(BotArchetype.forPlayerIndex(winnerIdx).shortNameRes)
            }
            stringResource(Res.string.ht_trick_taken, winnerName)
        }
        ThousandPhase.MATCH_WIN -> {
            val score = state.humanPlayer?.totalScore ?: 1000
            stringResource(Res.string.th_match_win, score)
        }
        ThousandPhase.MATCH_LOSE -> {
            val score = state.humanPlayer?.totalScore ?: 0
            stringResource(Res.string.th_match_lose, score)
        }
        ThousandPhase.ROUND_OVER -> {
            val delta = state.lastRoundDeltaByPlayer[0] ?: 0
            val deltaStr = if (delta >= 0) "+$delta" else "$delta"
            stringResource(Res.string.th_round_over, deltaStr)
        }
        ThousandPhase.PLAYING -> if (state.activePlayerIndex == 0) {
            stringResource(Res.string.br_your_turn)
        } else {
            val botName = stringResource(BotArchetype.forPlayerIndex(state.activePlayerIndex).shortNameRes)
            stringResource(Res.string.br_bot_turn, botName)
        }
    }

    val delta0 = state.lastRoundDeltaByPlayer[0] ?: 0
    val bg = when {
        state.phase == ThousandPhase.MATCH_WIN ||
                (state.phase == ThousandPhase.ROUND_OVER && delta0 > 0) ->
            AppColors.AccentSuccessBtn.copy(alpha = 0.92f)
        state.phase == ThousandPhase.MATCH_LOSE ||
                (state.phase == ThousandPhase.ROUND_OVER && delta0 < 0) ->
            AppColors.DangerButton.copy(alpha = 0.92f)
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

private fun suitSymbol(suit: CardSuit): String = when (suit) {
    CardSuit.HEARTS -> "♥"
    CardSuit.DIAMONDS -> "♦"
    CardSuit.CLUBS -> "♣"
    CardSuit.SPADES -> "♠"
}
