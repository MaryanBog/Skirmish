package games.skirmish.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.HexGridBackground
import games.skirmish.engine.BotArchetype
import games.skirmish.model.SkirmishGameState
import games.skirmish.model.TurnPhase
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun GameTableZone(
    state: SkirmishGameState,
    isPortrait: Boolean,
    onTakeCards: () -> Unit,
    onPassThrowIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showActionBtn = state.isHumanTurn && (state.phase == TurnPhase.DEFENSE || state.phase == TurnPhase.THROW_IN)
    val isDefense = state.phase == TurnPhase.DEFENSE

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .tourTarget(TourTarget.TABLE_ZONE)
            .clip(AppStyles.TableShape)
            .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
    ) {
        HexGridBackground(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.table.isEmpty()) {
                        Text(
                            text = getPhaseHintText(state),
                            color = AppColors.TextOnLightTable,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(state.table, key = { it.attack.id }) { pair ->
                                Box(modifier = Modifier.animateItem().width(102.dp).height(144.dp)) {
                                    FighterCardView(
                                        card = pair.attack,
                                        isTrump = pair.attack.faction == state.trumpFaction,
                                        compact = true
                                    )
                                    val def = pair.defense
                                    if (def != null) {
                                        Box(modifier = Modifier.padding(start = 18.dp, top = 24.dp)) {
                                            FighterCardView(
                                                card = def,
                                                isTrump = def.faction == state.trumpFaction,
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showActionBtn && !isPortrait) {
                    Spacer(Modifier.width(10.dp))
                    ActionPhaseButton(
                        isDefense = isDefense,
                        onClick = { if (isDefense) onTakeCards() else onPassThrowIn() }
                    )
                }
            }

            if (showActionBtn && isPortrait) {
                Spacer(Modifier.height(6.dp))
                ActionPhaseButton(
                    isDefense = isDefense,
                    onClick = { if (isDefense) onTakeCards() else onPassThrowIn() }
                )
            }
        }
    }
}

@Composable
private fun ActionPhaseButton(isDefense: Boolean, onClick: () -> Unit) {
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
private fun getPhaseHintText(s: SkirmishGameState): String {
    if (s.isHumanTurn) {
        return when (s.phase) {
            TurnPhase.ATTACK -> stringResource(Res.string.phase_attack_you)
            TurnPhase.DEFENSE -> stringResource(Res.string.phase_defense_you)
            TurnPhase.THROW_IN -> stringResource(Res.string.phase_throw_you)
            TurnPhase.BOUT_CLEANUP, TurnPhase.ROUND_OVER -> ""
        }
    }
    val active = s.activePlayer ?: return ""
    val name = if (active.isHuman) stringResource(Res.string.player_you)
    else stringResource(BotArchetype.forPlayerIndex(active.index).shortNameRes)
    return stringResource(Res.string.phase_bot_turn, name)
}
