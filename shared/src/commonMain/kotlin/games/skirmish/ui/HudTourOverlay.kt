package games.skirmish.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun HudTourOverlay(
    onFinish: () -> Unit
) {
    var step by remember { mutableStateOf(0) }

    val (target, titleRes, bodyRes) = when (step) {
        0 -> Triple(TourTarget.DECK_AND_TRUMP, Res.string.tour_step_1_title, Res.string.tour_step_1_body)
        1 -> Triple(TourTarget.PLAYER_STATS, Res.string.tour_step_2_title, Res.string.tour_step_2_body)
        2 -> Triple(TourTarget.TABLE_ZONE, Res.string.tour_step_3_title, Res.string.tour_step_3_body)
        else -> Triple(TourTarget.PLAYER_HAND, Res.string.tour_step_4_title, Res.string.tour_step_4_body)
    }

    val targetRect = TourTargetRegistry.bounds[target]
    val cardAlignment = when (step) {
        0, 1 -> Alignment.Center
        2 -> Alignment.BottomCenter
        else -> Alignment.Center
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color(0xCC060B0E))

            if (targetRect != null && !targetRect.isEmpty) {
                val pad = 6.dp.toPx()
                val left = (targetRect.left - pad).coerceAtLeast(0f)
                val top = (targetRect.top - pad).coerceAtLeast(0f)
                val width = (targetRect.width + pad * 2).coerceAtMost(size.width - left)
                val height = (targetRect.height + pad * 2).coerceAtMost(size.height - top)

                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                drawRoundRect(
                    color = AppColors.AccentBright,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(cardAlignment)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.ActiveBorder,
            elevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(titleRes),
                    color = AppColors.AccentBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Text(
                    text = stringResource(bodyRes),
                    color = AppColors.TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish) {
                        Text(
                            text = stringResource(Res.string.tour_skip),
                            color = AppColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = {
                            if (step < 3) step++ else onFinish()
                        },
                        shape = AppStyles.ButtonShape,
                        colors = AppStyles.primaryButtonColors()
                    ) {
                        Text(
                            text = if (step < 3) stringResource(Res.string.tour_next, step + 1)
                            else stringResource(Res.string.tour_done),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
