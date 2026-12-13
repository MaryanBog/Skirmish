package common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.model.CardRank
import common.model.ClassicCard
import org.jetbrains.compose.resources.painterResource
import theme.AppColors

private data class ClassicPipPos(val x: Float, val y: Float, val flip: Boolean = false)

private val CLASSIC_PIP_LAYOUTS: Map<Int, List<ClassicPipPos>> = mapOf(
    2 to listOf(
        ClassicPipPos(0.50f, 0.23f),
        ClassicPipPos(0.50f, 0.77f, true)
    ),
    3 to listOf(
        ClassicPipPos(0.50f, 0.21f),
        ClassicPipPos(0.50f, 0.50f),
        ClassicPipPos(0.50f, 0.79f, true)
    ),
    4 to listOf(
        ClassicPipPos(0.35f, 0.23f), ClassicPipPos(0.65f, 0.23f),
        ClassicPipPos(0.35f, 0.77f, true), ClassicPipPos(0.65f, 0.77f, true)
    ),
    5 to listOf(
        ClassicPipPos(0.35f, 0.23f), ClassicPipPos(0.65f, 0.23f),
        ClassicPipPos(0.50f, 0.50f),
        ClassicPipPos(0.35f, 0.77f, true), ClassicPipPos(0.65f, 0.77f, true)
    ),
    6 to listOf(
        ClassicPipPos(0.35f, 0.22f), ClassicPipPos(0.65f, 0.22f),
        ClassicPipPos(0.35f, 0.50f), ClassicPipPos(0.65f, 0.50f),
        ClassicPipPos(0.35f, 0.78f, true), ClassicPipPos(0.65f, 0.78f, true)
    ),
    7 to listOf(
        ClassicPipPos(0.35f, 0.21f), ClassicPipPos(0.65f, 0.21f),
        ClassicPipPos(0.50f, 0.35f),
        ClassicPipPos(0.35f, 0.50f), ClassicPipPos(0.65f, 0.50f),
        ClassicPipPos(0.35f, 0.79f, true), ClassicPipPos(0.65f, 0.79f, true)
    ),
    8 to listOf(
        ClassicPipPos(0.35f, 0.21f), ClassicPipPos(0.65f, 0.21f),
        ClassicPipPos(0.50f, 0.35f),
        ClassicPipPos(0.35f, 0.50f), ClassicPipPos(0.65f, 0.50f),
        ClassicPipPos(0.50f, 0.65f, true),
        ClassicPipPos(0.35f, 0.79f, true), ClassicPipPos(0.65f, 0.79f, true)
    ),
    9 to listOf(
        ClassicPipPos(0.35f, 0.19f), ClassicPipPos(0.65f, 0.19f),
        ClassicPipPos(0.35f, 0.39f), ClassicPipPos(0.65f, 0.39f),
        ClassicPipPos(0.50f, 0.50f),
        ClassicPipPos(0.35f, 0.61f, true), ClassicPipPos(0.65f, 0.61f, true),
        ClassicPipPos(0.35f, 0.81f, true), ClassicPipPos(0.65f, 0.81f, true)
    ),
    10 to listOf(
        ClassicPipPos(0.35f, 0.19f), ClassicPipPos(0.65f, 0.19f),
        ClassicPipPos(0.50f, 0.29f),
        ClassicPipPos(0.35f, 0.39f), ClassicPipPos(0.65f, 0.39f),
        ClassicPipPos(0.35f, 0.61f, true), ClassicPipPos(0.65f, 0.61f, true),
        ClassicPipPos(0.50f, 0.71f, true),
        ClassicPipPos(0.35f, 0.81f, true), ClassicPipPos(0.65f, 0.81f, true)
    )
)

@Composable
fun ClassicCardView(
    card: ClassicCard,
    isTrump: Boolean = false,
    isHighlighted: Boolean = false,
    isDimmed: Boolean = false,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val cardWidth = if (compact) 84.dp else 104.dp
    val cardHeight = if (compact) 118.dp else 148.dp

    val borderColor = when {
        isHighlighted -> AppColors.AccentGreen
        isTrump -> AppColors.AccentTrump
        else -> Color(0xFFB0BEC5)
    }
    val rankTextColor = if (card.suit.isRed) Color(0xFFC62828) else Color(0xFF102027)

    Card(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .alpha(if (isDimmed) 0.45f else 1f)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (isHighlighted || isTrump) 2.dp else 1.dp, borderColor),
        backgroundColor = Color(0xFFF3F7F9),
        elevation = if (isHighlighted) 8.dp else 3.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight

            when {
                card.rank == CardRank.ACE -> {
                    Image(
                        painter = painterResource(card.suit.flagIcon),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(w * 0.62f)
                            .align(Alignment.Center)
                    )
                }

                card.figureArt != null -> {
                    Image(
                        painter = painterResource(card.figureArt!!),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = w * 0.12f, vertical = h * 0.08f)
                    )
                }

                card.rank.value in 2..10 -> {
                    val pipSize = w * 0.17f
                    CLASSIC_PIP_LAYOUTS[card.rank.value]?.forEach { pos ->
                        Image(
                            painter = painterResource(card.suit.flagIcon),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(pipSize)
                                .offset(
                                    x = w * pos.x - pipSize / 2,
                                    y = h * pos.y - pipSize / 2
                                )
                                .rotate(if (pos.flip) 180f else 0f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.rank.shortLabel,
                    color = rankTextColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 12.sp else 14.sp,
                    lineHeight = if (compact) 12.sp else 14.sp
                )
                Image(
                    painter = painterResource(card.suit.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 11.dp else 13.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp, bottom = 3.dp)
                    .rotate(180f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.rank.shortLabel,
                    color = rankTextColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 12.sp else 14.sp,
                    lineHeight = if (compact) 12.sp else 14.sp
                )
                Image(
                    painter = painterResource(card.suit.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 11.dp else 13.dp)
                )
            }
        }
    }
}
