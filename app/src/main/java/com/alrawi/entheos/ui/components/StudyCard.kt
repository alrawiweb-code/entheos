package com.alrawi.entheos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.StudyCard
import com.alrawi.entheos.ui.theme.*

private val CardShape = RoundedCornerShape(14.dp)

/**
 * A single tradition study card with premium manuscript aesthetics.
 *
 * Displays tradition name, era, origin, core teaching, description,
 * and a representative quote. V2 traditions get a "Coming Soon" overlay.
 */
@Composable
fun StudyCardContent(
    card: StudyCard,
    isCenterCard: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clip(CardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WarmMarble,
                        CardSurface,
                        GoldSoft.copy(alpha = 0.2f),
                    )
                )
            )
            .border(
                width = 0.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AccentGold.copy(alpha = 0.5f),
                        Divider.copy(alpha = 0.3f),
                        AccentGold.copy(alpha = 0.3f),
                    )
                ),
                shape = CardShape,
            )
            .clickable(
                enabled = isCenterCard && !card.isComingSoon,
                onClick = onClick,
            ),
    ) {
        // ── Main Content (only show if NOT coming soon) ──
        if (!card.isComingSoon) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // ── Top Section ──
                Column {
                    // Era label
                    Text(
                        text = card.era.uppercase(),
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 8.sp,
                            letterSpacing = 1.5.sp,
                        ),
                        color = MutedText,
                    )

                    Spacer(Modifier.height(6.dp))

                    // Tradition name
                    Text(
                        text = card.name,
                        style = Entheos.typography.displayLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                        ),
                        color = AccentGold,
                    )

                    Spacer(Modifier.height(2.dp))

                    // Subtitle
                    Text(
                        text = card.subtitle,
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Light,
                            fontStyle = FontStyle.Italic,
                        ),
                        color = SecondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                }

                // ── Bottom Section — Quote ──
                Column {
                    GoldDivider()

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "\"${card.quote}\"",
                        style = Entheos.typography.bodyReading.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Light,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 14.sp,
                        ),
                        color = PrimaryText,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "— ${card.quoteAttribution}",
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                        ),
                        color = MutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // ── Coming Soon Overlay ──
        if (card.isComingSoon) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CardShape)
                    .background(CardSurface),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = card.name,
                        style = Entheos.typography.displayLarge.copy(
                            fontSize = 18.sp,
                        ),
                        color = AccentGold.copy(alpha = 0.8f),
                    )

                    Spacer(Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Transparent,
                        border = BorderStroke(0.5.dp, AccentGold.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = "COMING SOON",
                            style = Entheos.typography.labelUI.copy(
                                fontSize = 10.sp,
                                letterSpacing = 3.sp,
                            ),
                            color = AccentGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = card.subtitle,
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Light,
                            fontStyle = FontStyle.Italic,
                        ),
                        color = SecondaryText,
                    )
                }
            }
        }
    }
}
