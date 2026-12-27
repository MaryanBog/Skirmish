package common.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import theme.AppColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original, resolution-independent UI symbols. All use the same 48-unit
 * canvas and rounded 2.2-unit outline; no cover art or platform emoji.
 */
@Composable
internal fun HubModuleIcon(
    type: HubGameType,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(52.dp).clearAndSetSemantics {},
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val unit = minOf(size.width, size.height) / 48f
            val outline = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            scale(unit, unit, pivot = Offset.Zero) {
                when (type) {
                    HubGameType.SKIRMISH -> {
                        rotate(-45f, pivot = Offset(24f, 24f)) {
                            drawSword(accent, outline)
                        }
                        rotate(45f, pivot = Offset(24f, 24f)) {
                            drawSword(accent, outline)
                        }
                    }
                    HubGameType.DURAK -> {
                        drawIconCard(Offset(17f, 5f), Size(25f, 34f), accent, outline)
                        drawIconCard(Offset(6f, 10f), Size(25f, 34f), accent, outline)
                        drawPath(
                            path = diamond(18.5f, 27f, 6f, 8f),
                            color = accent
                        )
                    }
                    HubGameType.BLACKJACK -> {
                        drawIconCard(Offset(8f, 4f), Size(32f, 40f), accent, outline)
                        drawCircle(accent, radius = 1.8f, center = Offset(14f, 10f))
                        drawCircle(accent, radius = 1.8f, center = Offset(34f, 38f))
                    }
                    HubGameType.POKER -> {
                        drawCircle(accent, radius = 20f, center = Offset(24f, 24f), style = outline)
                        drawCircle(accent, radius = 12f, center = Offset(24f, 24f), style = outline)
                        for (i in 0 until 8) {
                            val angle = (i * kotlin.math.PI / 4.0)
                            val dx = cos(angle).toFloat()
                            val dy = sin(angle).toFloat()
                            drawLine(
                                color = accent,
                                start = Offset(24f + 15f * dx, 24f + 15f * dy),
                                end = Offset(24f + 19f * dx, 24f + 19f * dy),
                                strokeWidth = 3.2f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawPath(diamond(24f, 24f, 5f, 7f), accent)
                    }
                    HubGameType.BRIDGE -> {
                        drawIconCard(Offset(13f, 4f), Size(29f, 36f), accent, outline)
                        drawIconCard(Offset(6f, 9f), Size(36f, 34f), accent, outline)
                        drawLine(accent, Offset(12f, 14f), Offset(17f, 14f), 2f, StrokeCap.Round)
                        drawLine(accent, Offset(31f, 38f), Offset(36f, 38f), 2f, StrokeCap.Round)
                    }
                    HubGameType.HEARTS -> {
                        val heart = Path().apply {
                            moveTo(24f, 42f)
                            cubicTo(19f, 37f, 5f, 28f, 5f, 17f)
                            cubicTo(5f, 5f, 19f, 4f, 24f, 15f)
                            cubicTo(29f, 4f, 43f, 5f, 43f, 17f)
                            cubicTo(43f, 28f, 29f, 37f, 24f, 42f)
                            close()
                        }
                        drawPath(heart, accent.copy(alpha = 0.16f))
                        drawPath(heart, accent, style = outline)
                    }
                    HubGameType.THOUSAND -> {
                        val crown = Path().apply {
                            moveTo(5f, 11f)
                            lineTo(15f, 16f)
                            lineTo(24f, 4f)
                            lineTo(33f, 16f)
                            lineTo(43f, 11f)
                            lineTo(37f, 25f)
                            lineTo(11f, 25f)
                            close()
                        }
                        drawPath(crown, accent.copy(alpha = 0.14f))
                        drawPath(crown, accent, style = outline)
                        drawLine(accent, Offset(11f, 29f), Offset(37f, 29f), 2.2f, StrokeCap.Round)
                    }
                    HubGameType.SOLITAIRE -> {
                        rotate(-20f, pivot = Offset(24f, 38f)) {
                            drawIconCard(Offset(12.5f, 6f), Size(23f, 35f), accent, outline)
                        }
                        rotate(20f, pivot = Offset(24f, 38f)) {
                            drawIconCard(Offset(12.5f, 6f), Size(23f, 35f), accent, outline)
                        }
                        drawIconCard(Offset(12.5f, 6f), Size(23f, 35f), accent, outline)
                        drawPath(diamond(24f, 24f, 5f, 7f), accent)
                    }
                }
            }
        }

        val symbol = when (type) {
            HubGameType.BLACKJACK -> "21"
            HubGameType.BRIDGE -> "101"
            HubGameType.THOUSAND -> "1000"
            else -> null
        }
        if (symbol != null) {
            val fontSize = when (type) {
                HubGameType.BLACKJACK -> 19f
                HubGameType.BRIDGE -> 14f
                else -> 12f
            }
            // Numeric glyphs are decorative artwork, not scalable interface labels.
            val fontScale = LocalDensity.current.fontScale
            Text(
                text = symbol,
                modifier = if (type == HubGameType.THOUSAND)
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp)
                else if (type == HubGameType.BRIDGE)
                    Modifier.align(Alignment.Center).padding(top = 4.dp)
                else Modifier.align(Alignment.Center),
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (fontSize / fontScale).sp,
                lineHeight = (fontSize / fontScale).sp,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawIconCard(topLeft: Offset, cardSize: Size, color: Color, outline: Stroke) {
    val radius = CornerRadius(3f, 3f)
    drawRoundRect(
        color = AppColors.CardBackground,
        topLeft = topLeft,
        size = cardSize,
        cornerRadius = radius
    )
    drawRoundRect(
        color = color,
        topLeft = topLeft,
        size = cardSize,
        cornerRadius = radius,
        style = outline
    )
}

private fun DrawScope.drawSword(color: Color, outline: Stroke) {
    val blade = Path().apply {
        moveTo(24f, 1f)
        lineTo(19f, 9f)
        lineTo(19f, 30f)
        lineTo(29f, 30f)
        lineTo(29f, 9f)
        close()
    }
    drawPath(blade, AppColors.CardBackground)
    drawPath(blade, color, style = outline)
    drawLine(color, Offset(15f, 31f), Offset(33f, 31f), 2.8f, StrokeCap.Round)
    drawLine(color, Offset(24f, 32f), Offset(24f, 42f), 3f, StrokeCap.Round)
    drawLine(color, Offset(21f, 43f), Offset(27f, 43f), 2.8f, StrokeCap.Round)
}

private fun diamond(cx: Float, cy: Float, rx: Float, ry: Float): Path = Path().apply {
    moveTo(cx, cy - ry)
    lineTo(cx + rx, cy)
    lineTo(cx, cy + ry)
    lineTo(cx - rx, cy)
    close()
}
