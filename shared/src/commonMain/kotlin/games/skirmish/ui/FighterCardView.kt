package games.skirmish.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import games.skirmish.model.FighterCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FighterCardView(
    card: FighterCard,
    isTrump: Boolean,
    isHighlighted: Boolean = false,
    isDimmed: Boolean = false,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val cardWidth = if (compact) 84.dp else 104.dp
    val cardHeight = if (compact) 118.dp else 148.dp
    val borderColor = when {
        isHighlighted -> Color(0xFF00E676)
        card.isEpic -> Color(0xFFFFD54F)
        isTrump -> Color(0xFFFF9100)
        else -> card.faction.accentColor
    }

    Card(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .alpha(if (isDimmed) 0.42f else 1f)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (isHighlighted || isTrump) 2.dp else 1.dp, borderColor),
        backgroundColor = Color(0xFF131D24),
        elevation = if (isHighlighted) 8.dp else 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed portrait
            Image(
                painter = painterResource(card.portrait),
                contentDescription = stringResource(card.nameRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top overlay: Emblem + Power
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xE6080E12), Color.Transparent)))
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 16.dp else 20.dp)
                        .background(Color(0xCC080E12), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(card.faction.emblem),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(card.faction.accentColor),
                        modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                    )
                }

                Text(
                    text = card.power.toString(),
                    color = if (card.isEpic) Color(0xFFFFD54F) else Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 12.sp else 14.sp,
                    modifier = Modifier
                        .background(Color(0xB3080E12), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }

            // Bottom overlay: Name
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xF2080E12))))
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(card.nameRes),
                    color = if (card.isUpgraded) Color(0xFF80DEEA) else Color.White,
                    fontSize = if (compact) 9.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
