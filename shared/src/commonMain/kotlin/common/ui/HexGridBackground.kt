package common.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import theme.AppColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun HexGridBackground(
    modifier: Modifier = Modifier,
    radiusDp: Float = 26f
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(AppColors.HexTableTop, AppColors.HexTableBottom)
            )
        )

        val r = radiusDp * density
        val hexWidth = sqrt(3f) * r
        val vertDist = 1.5f * r
        val cols = (size.width / hexWidth).toInt() + 2
        val rows = (size.height / vertDist).toInt() + 2
        val path = Path()

        for (row in -1..rows) {
            val offsetX = if (row % 2 != 0) hexWidth / 2f else 0f
            val cy = row * vertDist

            for (col in -1..cols) {
                val cx = col * hexWidth + offsetX
                path.reset()
                for (i in 0 until 6) {
                    val angle = (PI / 180.0 * (60 * i - 30)).toFloat()
                    val px = cx + r * cos(angle)
                    val py = cy + r * sin(angle)
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()

                if ((row * 7 + col * 13) % 5 == 0) {
                    drawPath(path = path, color = AppColors.HexHighlight)
                }
                drawPath(
                    path = path,
                    color = AppColors.HexStroke,
                    style = Stroke(width = 1f * density)
                )
            }
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, AppColors.HexVignetteEdge),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = maxOf(size.width, size.height) * 0.75f
            )
        )
    }
}
