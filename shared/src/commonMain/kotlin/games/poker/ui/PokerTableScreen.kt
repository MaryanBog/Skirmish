package games.poker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.CardBackView
import common.ui.ClassicCardView
import common.ui.HexGridBackground
import games.poker.engine.PokerEngine
import games.poker.model.PokerHandRank
import games.poker.model.PokerRoundResult
import games.poker.model.PokerState
import games.poker.model.PokerStreet
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun PokerTableScreen(
    engine: PokerEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state

    val isHandOver = s.street in listOf(
        PokerStreet.SHOWDOWN,
        PokerStreet.SESSION_WIN,
        PokerStreet.SESSION_LOSE
    )

    LaunchedEffect(s.isPlayerTurn, s.street, s.actionsThisStreet, s.pot) {
        if (!s.isPlayerTurn && !isHandOver) {
            delay(750.milliseconds)
            engine.performBotStep()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(4.dp)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Верхняя панель: Стеки (Вы / Соперник) + Банк + Меню
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.SurfaceDark, AppStyles.TableShape)
                    .border(AppStyles.SubtleBorder, AppStyles.TableShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChipBadge(
                        text = "${stringResource(Res.string.pk_you)}: ${s.playerChips}",
                        borderColor = AppColors.AccentGold,
                        textColor = AppColors.AccentGold
                    )
                    ChipBadge(
                        text = "${stringResource(Res.string.pk_rival)}: ${s.rivalChips}",
                        borderColor = AppColors.BorderMuted,
                        textColor = AppColors.TextPrimary
                    )
                    ChipBadge(
                        text = stringResource(Res.string.pk_pot, s.pot),
                        borderColor = AppColors.AccentBright,
                        textColor = AppColors.AccentBright
                    )
                }

                OutlinedButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.height(34.dp),
                    border = AppStyles.AccentBorder,
                    colors = AppStyles.accentOutlinedColors(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = AppStyles.ChipShape
                ) {
                    Text(text = "☰", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.AccentBright)
                }
            }

            // 2. Игровой стол: карты соперника, общие карты (Флоп/Тёрн/Ривер) и карты игрока
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp)
                    .clip(AppStyles.TableShape)
                    .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
            ) {
                HexGridBackground(modifier = Modifier.matchParentSize())

                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HoleCardsSection(
                            label = stringResource(Res.string.pk_you),
                            cards = s.playerHole,
                            faceUp = true,
                            isDealer = s.isPlayerDealer,
                            highlighted = s.isPlayerTurn && !isHandOver,
                            modifier = Modifier.weight(0.25f)
                        )

                        Column(
                            modifier = Modifier.weight(0.50f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CommunityBoardRow(board = s.board)
                            PokerStatusBanner(state = s)
                        }

                        val revealRival = isHandOver && s.roundResult != PokerRoundResult.RIVAL_FOLDED
                        HoleCardsSection(
                            label = stringResource(Res.string.pk_rival),
                            cards = s.rivalHole,
                            faceUp = revealRival,
                            isDealer = !s.isPlayerDealer,
                            highlighted = false,
                            modifier = Modifier.weight(0.25f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val revealRival = isHandOver && s.roundResult != PokerRoundResult.RIVAL_FOLDED
                        HoleCardsSection(
                            label = stringResource(Res.string.pk_rival),
                            cards = s.rivalHole,
                            faceUp = revealRival,
                            isDealer = !s.isPlayerDealer,
                            highlighted = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CommunityBoardRow(board = s.board)
                            PokerStatusBanner(state = s)
                        }

                        HoleCardsSection(
                            label = stringResource(Res.string.pk_you),
                            cards = s.playerHole,
                            faceUp = true,
                            isDealer = s.isPlayerDealer,
                            highlighted = s.isPlayerTurn && !isHandOver,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 3. Нижняя панель кнопок (Пас / Чек-Колл / Рейз / Ва-банк)
            PokerControlsBar(
                state = s,
                onFold = { engine.playerFold() },
                onCheckOrCall = { engine.playerCheckOrCall() },
                onRaise = { engine.playerRaise(it) },
                onNextHand = { engine.startNextHand() },
                onRestartTournament = { engine.startNewTournament() }
            )
        }
    }
}

@Composable
private fun ChipBadge(
    text: String,
    borderColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .background(AppColors.CardBackground, AppStyles.ChipShape)
            .border(1.dp, borderColor, AppStyles.ChipShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun HoleCardsSection(
    label: String,
    cards: List<common.model.ClassicCard>,
    faceUp: Boolean,
    isDealer: Boolean,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val header = if (isDealer) "$label (D)" else label
        Text(
            text = header,
            color = AppColors.TextOnLightTable,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cards.forEach { card ->
                if (faceUp) {
                    ClassicCardView(
                        card = card,
                        isTrump = false,
                        isHighlighted = highlighted,
                        compact = true
                    )
                } else {
                    CardBackView(compact = false)
                }
            }
        }
    }
}

@Composable
private fun CommunityBoardRow(board: List<common.model.ClassicCard>) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val full5Width = 436.dp
        val scale = (maxWidth / full5Width).coerceIn(0.65f, 1f)
        val scaledHeight = 118.dp * scale

        Box(
            modifier = Modifier
                .height(scaledHeight)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth(unbounded = true)
                    .graphicsLayer(scaleX = scale, scaleY = scale),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                board.forEach { card ->
                    ClassicCardView(
                        card = card,
                        isTrump = false,
                        compact = true
                    )
                }
            }
        }
    }
}

@Composable
private fun PokerStatusBanner(state: PokerState) {
    val handName = state.winningHandRank?.let { stringResource(handRankRes(it)) } ?: ""

    val text = when (state.street) {
        PokerStreet.SESSION_WIN -> stringResource(Res.string.pk_session_win)
        PokerStreet.SESSION_LOSE -> stringResource(Res.string.pk_session_lose)
        PokerStreet.SHOWDOWN -> when (state.roundResult) {
            PokerRoundResult.PLAYER_WIN_SHOWDOWN -> stringResource(Res.string.pk_you_win_pot, state.lastPotWon, handName)
            PokerRoundResult.RIVAL_WIN_SHOWDOWN -> stringResource(Res.string.pk_rival_wins_pot, handName)
            PokerRoundResult.SPLIT_POT -> stringResource(Res.string.pk_split_pot, handName)
            PokerRoundResult.RIVAL_FOLDED -> stringResource(Res.string.pk_rival_folded, state.lastPotWon)
            PokerRoundResult.PLAYER_FOLDED -> stringResource(Res.string.pk_you_folded)
            PokerRoundResult.NONE -> ""
        }
        else -> if (state.isPlayerTurn) {
            stringResource(Res.string.pk_your_turn)
        } else {
            stringResource(Res.string.pk_rival_turn)
        }
    }

    val bg = when {
        state.street == PokerStreet.SESSION_WIN ||
                state.roundResult == PokerRoundResult.PLAYER_WIN_SHOWDOWN ||
                state.roundResult == PokerRoundResult.RIVAL_FOLDED -> AppColors.AccentSuccessBtn.copy(alpha = 0.92f)
        state.street == PokerStreet.SESSION_LOSE ||
                state.roundResult == PokerRoundResult.RIVAL_WIN_SHOWDOWN ||
                state.roundResult == PokerRoundResult.PLAYER_FOLDED -> AppColors.DangerButton.copy(alpha = 0.92f)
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
private fun PokerControlsBar(
    state: PokerState,
    onFold: () -> Unit,
    onCheckOrCall: () -> Unit,
    onRaise: (Int) -> Unit,
    onNextHand: () -> Unit,
    onRestartTournament: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.SurfaceDark, AppStyles.TableShape)
            .border(AppStyles.SubtleBorder, AppStyles.TableShape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (state.street) {
            PokerStreet.SHOWDOWN -> {
                Button(
                    onClick = onNextHand,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.pk_next_hand),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            PokerStreet.SESSION_WIN, PokerStreet.SESSION_LOSE -> {
                Button(
                    onClick = onRestartTournament,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.pk_new_match),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            else -> {
                if (state.isPlayerTurn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onFold,
                            shape = AppStyles.ButtonShape,
                            colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.DangerButton),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.pk_fold),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }

                        val callLabel = if (state.canCheck) {
                            stringResource(Res.string.pk_check)
                        } else {
                            stringResource(Res.string.pk_call, state.callAmount)
                        }
                        Button(
                            onClick = onCheckOrCall,
                            shape = AppStyles.ButtonShape,
                            colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.AccentSuccessBtn),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1.2f).height(40.dp)
                        ) {
                            Text(
                                text = callLabel,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }

                        if (state.canRaise) {
                            OutlinedButton(
                                onClick = { onRaise(state.raiseStep) },
                                shape = AppStyles.ButtonShape,
                                border = AppStyles.AccentBorder,
                                colors = AppStyles.accentOutlinedColors(),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                modifier = Modifier.weight(1.1f).height(40.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.pk_raise, state.raiseStep),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }

                            val allInExtra = (state.playerChips - state.callAmount).coerceAtMost(state.rivalChips)
                            if (allInExtra > state.raiseStep) {
                                OutlinedButton(
                                    onClick = { onRaise(allInExtra) },
                                    shape = AppStyles.ButtonShape,
                                    border = AppStyles.ActiveBorder,
                                    colors = AppStyles.accentOutlinedColors(),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier.weight(1.1f).height(40.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.pk_all_in, allInExtra),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(Res.string.pk_rival_turn),
                            color = AppColors.TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

private fun handRankRes(rank: PokerHandRank): StringResource = when (rank) {
    PokerHandRank.HIGH_CARD -> Res.string.pk_hand_high
    PokerHandRank.ONE_PAIR -> Res.string.pk_hand_pair
    PokerHandRank.TWO_PAIR -> Res.string.pk_hand_two_pair
    PokerHandRank.THREE_OF_A_KIND -> Res.string.pk_hand_trips
    PokerHandRank.STRAIGHT -> Res.string.pk_hand_straight
    PokerHandRank.FLUSH -> Res.string.pk_hand_flush
    PokerHandRank.FULL_HOUSE -> Res.string.pk_hand_full_house
    PokerHandRank.FOUR_OF_A_KIND -> Res.string.pk_hand_quads
    PokerHandRank.STRAIGHT_FLUSH -> Res.string.pk_hand_straight_flush
}
