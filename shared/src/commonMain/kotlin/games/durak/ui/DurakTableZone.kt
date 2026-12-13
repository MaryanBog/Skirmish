package games.durak.ui
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.ClassicCardView
import common.ui.ClassicDeckView
import common.ui.HexGridBackground
import games.skirmish.engine.BotArchetype
import model.DurakPhase
import model.DurakState
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
@Composable
fun DurakTableZone(
    state: DurakState,
    isPortrait: Boolean,
    onTakeCards: () -> Unit,
    onPassAttack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canHumanPass = state.phase == DurakPhase.ATTACK && state.activeThrowerIndex == 0 && state.table.isNotEmpty()
    val canHumanTake = state.phase == DurakPhase.DEFENSE && state.defenderIndex == 0
    val showActionBtn = canHumanPass || canHumanTake
    val tableListState = rememberLazyListState()
    LaunchedEffect(state.table.size) {
        if (state.table.isNotEmpty()) {
            tableListState.animateScrollToItem(state.table.lastIndex)
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(AppStyles.TableShape)
            .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
    ) {
        HexGridBackground(modifier = Modifier.matchParentSize())
        if (isPortrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    ClassicDeckView(
                        remainingCount = state.deck.size,
                        trumpCard = state.trumpCard,
                        trumpSuit = state.trumpSuit
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.table.isEmpty()) {
                        Text(
                            text = getDurakHintText(state),
                            color = AppColors.TextOnLightTable,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    } else {
                        LazyRow(
                            state = tableListState,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(state.table, key = { it.attack.id }) { pair ->
                                Box(modifier = Modifier.animateItem().width(102.dp).height(144.dp)) {
                                    ClassicCardView(
                                        card = pair.attack,
                                        isTrump = pair.attack.suit == state.trumpSuit,
                                        compact = true
                                    )
                                    val def = pair.defense
                                    if (def != null) {
                                        Box(modifier = Modifier.padding(start = 18.dp, top = 24.dp)) {
                                            ClassicCardView(
                                                card = def,
                                                isTrump = def.suit == state.trumpSuit,
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showActionBtn) {
                    Spacer(Modifier.height(6.dp))
                    DurakActionButton(
                        isDefense = canHumanTake,
                        onClick = { if (canHumanTake) onTakeCards() else onPassAttack() }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClassicDeckView(
                    remainingCount = state.deck.size,
                    trumpCard = state.trumpCard,
                    trumpSuit = state.trumpSuit
                )

                Spacer(Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.table.isEmpty()) {
                        Text(
                            text = getDurakHintText(state),
                            color = AppColors.TextOnLightTable,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    } else {
                        LazyRow(
                            state = tableListState,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(state.table, key = { it.attack.id }) { pair ->
                                Box(modifier = Modifier.animateItem().width(102.dp).height(144.dp)) {
                                    ClassicCardView(
                                        card = pair.attack,
                                        isTrump = pair.attack.suit == state.trumpSuit,
                                        compact = true
                                    )
                                    val def = pair.defense
                                    if (def != null) {
                                        Box(modifier = Modifier.padding(start = 18.dp, top = 24.dp)) {
                                            ClassicCardView(
                                                card = def,
                                                isTrump = def.suit == state.trumpSuit,
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showActionBtn) {
                    Spacer(Modifier.width(10.dp))
                    DurakActionButton(
                        isDefense = canHumanTake,
                        onClick = { if (canHumanTake) onTakeCards() else onPassAttack() }
                    )
                }
            }
        }
    }
}
@Composable
private fun DurakActionButton(isDefense: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = AppStyles.ButtonShape,
        colors = ButtonDefaults.buttonColors(
            backgroundColor = if (isDefense) AppColors.DangerButton else AppColors.AccentSuccessBtn
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(if (isDefense) Res.string.btn_take else Res.string.btn_pass),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            softWrap = false,
            maxLines = 1
        )
    }
}
@Composable
private fun getDurakHintText(s: DurakState): String {
    if (s.isHumanTurn) {
        return when (s.phase) {
            DurakPhase.ATTACK -> stringResource(Res.string.phase_attack_you)
            DurakPhase.DEFENSE -> stringResource(Res.string.phase_defense_you)
            else -> ""
        }
    }
    val activeIdx = s.activePlayerIndex
    if (activeIdx <= 0) return ""
    val botName = stringResource(BotArchetype.forPlayerIndex(activeIdx).shortNameRes)
    return stringResource(Res.string.phase_bot_turn, botName)
}