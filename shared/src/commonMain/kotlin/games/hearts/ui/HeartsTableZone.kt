package games.hearts.ui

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
import common.ui.ClassicCardView
import common.ui.HexGridBackground
import games.hearts.engine.HeartsRules
import games.hearts.model.HeartsPhase
import games.hearts.model.HeartsState
import games.hearts.model.PassDirection
import games.hearts.model.TrickCard
import games.skirmish.engine.BotArchetype
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun HeartsTableZone(
    state: HeartsState,
    isLandscape: Boolean,
    onConfirmPass: () -> Unit,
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
                    HeartsBrokenChip(isBroken = state.isHeartsBroken)
                    HeartsStatusBanner(state = state)
                }

                TrickCardsRow(
                    state = state,
                    compact = true
                )

                Box(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HeartsActionButtons(
                        state = state,
                        onConfirmPass = onConfirmPass,
                        onNextRound = onNextRound,
                        onRestartMatch = onRestartMatch,
                        modifier = Modifier.widthIn(max = 156.dp)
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
                HeartsBrokenChip(isBroken = state.isHeartsBroken)

                TrickCardsRow(
                    state = state,
                    compact = true
                )

                HeartsStatusBanner(state = state)
            }
        }
    }
}

@Composable
private fun TrickCardsRow(
    state: HeartsState,
    compact: Boolean
) {
    val lead = state.leadSuit
    val winningPlayerIdx = if (lead != null && state.currentTrick.isNotEmpty()) {
        HeartsRules.determineTrickWinner(state.currentTrick, lead)
    } else null

    if (state.currentTrick.isEmpty()) {
        Box(
            modifier = Modifier
                .height(if (compact) 104.dp else 120.dp)
                .widthIn(min = 210.dp)
                .background(AppColors.SurfaceDark.copy(alpha = 0.45f), AppStyles.TableShape)
                .border(1.dp, AppColors.BorderMuted.copy(alpha = 0.5f), AppStyles.TableShape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (state.phase == HeartsPhase.PASSING) {
                    "${state.selectedPassCardIds.size} / 3 🃏"
                } else {
                    stringResource(Res.string.ht_table_empty)
                },
                color = AppColors.TextOnLightTable.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            state.currentTrick.forEach { trickCard ->
                TrickCardSlot(
                    trickCard = trickCard,
                    isWinning = trickCard.playerIndex == winningPlayerIdx,
                    compact = compact
                )
            }
        }
    }
}

@Composable
private fun TrickCardSlot(
    trickCard: TrickCard,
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
fun HeartsActionButtons(
    state: HeartsState,
    onConfirmPass: () -> Unit,
    onNextRound: () -> Unit,
    onRestartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state.phase) {
        HeartsPhase.PASSING -> {
            val ready = state.selectedPassCardIds.size == 3
            Button(
                onClick = onConfirmPass,
                enabled = ready,
                shape = AppStyles.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = AppColors.AccentSuccessBtn,
                    disabledBackgroundColor = AppColors.BadgeDark
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = stringResource(Res.string.ht_pass_btn, state.selectedPassCardIds.size),
                    color = if (ready) Color.White else AppColors.TextMuted,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        HeartsPhase.ROUND_OVER -> {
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

        HeartsPhase.MATCH_WIN, HeartsPhase.MATCH_LOSE -> {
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

        else -> Unit
    }
}

@Composable
private fun HeartsBrokenChip(isBroken: Boolean) {
    val color = if (isBroken) Color(0xFFE53935) else AppColors.AccentSoft
    Box(
        modifier = Modifier
            .background(AppColors.SurfaceDark.copy(alpha = 0.9f), AppStyles.ChipShape)
            .border(1.dp, color.copy(alpha = 0.8f), AppStyles.ChipShape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = stringResource(
                if (isBroken) Res.string.ht_hearts_broken else Res.string.ht_hearts_locked
            ),
            color = color,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun HeartsStatusBanner(state: HeartsState) {
    val text = when (state.phase) {
        HeartsPhase.PASSING -> "${state.selectedPassCardIds.size} / 3 🃏"
        HeartsPhase.TRICK_CLEANUP -> {
            val winnerIdx = state.lastTrickWinnerIndex ?: 0
            val winnerName = if (winnerIdx == 0) {
                stringResource(Res.string.pk_you)
            } else {
                stringResource(BotArchetype.forPlayerIndex(winnerIdx).shortNameRes)
            }
            stringResource(Res.string.ht_trick_taken, winnerName)
        }
        HeartsPhase.MATCH_WIN -> {
            val score = state.humanPlayer?.totalScore ?: 0
            stringResource(Res.string.ht_match_win, score)
        }
        HeartsPhase.MATCH_LOSE -> {
            val score = state.humanPlayer?.totalScore ?: 100
            stringResource(Res.string.ht_match_lose, score)
        }
        HeartsPhase.ROUND_OVER -> {
            val moonShooter = state.moonShooterIndex
            if (moonShooter != null) {
                val shooterName = if (moonShooter == 0) {
                    stringResource(Res.string.pk_you)
                } else {
                    stringResource(BotArchetype.forPlayerIndex(moonShooter).shortNameRes)
                }
                stringResource(Res.string.ht_shoot_moon, shooterName)
            } else {
                val added = state.lastRoundPointsAdded[0] ?: 0
                stringResource(Res.string.ht_round_over, added)
            }
        }
        HeartsPhase.PLAYING -> if (state.activePlayerIndex == 0) {
            stringResource(Res.string.br_your_turn)
        } else {
            val botName = stringResource(BotArchetype.forPlayerIndex(state.activePlayerIndex).shortNameRes)
            stringResource(Res.string.br_bot_turn, botName)
        }
    }

    val bg = when {
        state.phase == HeartsPhase.MATCH_WIN ||
                (state.phase == HeartsPhase.ROUND_OVER && (state.lastRoundPointsAdded[0] ?: 0) == 0) ->
            AppColors.AccentSuccessBtn.copy(alpha = 0.92f)
        state.phase == HeartsPhase.MATCH_LOSE ->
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

@Composable
private fun passInstructionText(direction: PassDirection): String = when (direction) {
    PassDirection.LEFT -> stringResource(Res.string.ht_pass_left)
    PassDirection.RIGHT -> stringResource(Res.string.ht_pass_right)
    PassDirection.ACROSS -> stringResource(Res.string.ht_pass_across)
    PassDirection.NONE -> stringResource(Res.string.ht_pass_none)
}
