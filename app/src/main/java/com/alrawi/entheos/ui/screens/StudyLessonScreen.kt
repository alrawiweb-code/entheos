package com.alrawi.entheos.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.MindCard
import com.alrawi.entheos.data.studyCourses
import com.alrawi.entheos.ui.theme.*

@Composable
fun StudyLessonScreen(
    traditionId: String,
    moduleId: String,
    lessonId: String,
    onBack: () -> Unit,
    onComplete: (String) -> Unit,
) {
    val lesson = remember(traditionId, moduleId, lessonId) {
        studyCourses
            .find { it.traditionId == traditionId }
            ?.modules?.find { it.id == moduleId }
            ?.lessons?.find { it.id == lessonId }
    }

    if (lesson == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Lesson not found", color = PrimaryText)
        }
        return
    }

    var currentCardIndex by remember { mutableIntStateOf(0) }
    val isComplete = currentCardIndex >= lesson.mindCards.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmMarble)
    ) {
        // ── Top Bar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = PrimaryText)
            }
            Text(
                text = "${currentCardIndex.coerceAtMost(lesson.mindCards.size)} / ${lesson.mindCards.size}",
                style = Entheos.typography.labelUI,
                color = MutedText
            )
            if (currentCardIndex > 0 && !isComplete) {
                IconButton(onClick = { currentCardIndex-- }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Previous Card", tint = PrimaryText)
                }
            } else {
                Spacer(Modifier.width(48.dp)) // Balance the close button
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Card Area ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isComplete) {
                LessonCompleteView(onComplete = { onComplete(lessonId) })
            } else {
                // Stacked cards
                for (i in lesson.mindCards.indices.reversed()) {
                    if (i >= currentCardIndex) {
                        val offset = (i - currentCardIndex).coerceAtMost(2)
                        val scale = 1f - (offset * 0.05f)
                        val yOffset = (offset * 12).dp
                        val alpha = if (offset == 2) 0f else 1f

                        val animatedScale by animateFloatAsState(targetValue = scale, label = "scale")
                        val animatedY by animateFloatAsState(targetValue = yOffset.value, label = "yOffset")
                        val animatedAlpha by animateFloatAsState(targetValue = alpha, label = "alpha")

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = animatedScale
                                    scaleY = animatedScale
                                    translationY = animatedY * density
                                    this.alpha = animatedAlpha
                                }
                        ) {
                            MindCardView(
                                card = lesson.mindCards[i],
                                isTopCard = i == currentCardIndex,
                                onNext = { currentCardIndex++ }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun MindCardView(
    card: MindCard,
    isTopCard: Boolean,
    onNext: () -> Unit
) {
    var isFlipped by remember { mutableStateOf(false) }

    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(400),
        label = "flip"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .aspectRatio(0.72f)
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 12f * density
            }
            .clickable(enabled = isTopCard) {
                if (!isFlipped) {
                    isFlipped = true
                } else {
                    onNext()
                }
            },
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CardSurface)
                .border(
                    width = 1.dp,
                    color = AccentGold.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(28.dp), // Slightly tighter padding for larger text
            contentAlignment = Alignment.Center
        ) {
            if (rotationY <= 90f) {
                // Front
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "MIND CARD",
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 10.sp,
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = MutedText.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = card.title,
                        style = Entheos.typography.displayLarge.copy(
                            fontSize = 24.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = (-0.2).sp,
                        ),
                        color = AccentGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "TAP TO REVEAL",
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 9.sp,
                            letterSpacing = 2.sp,
                        ),
                        color = SecondaryText.copy(alpha = 0.7f)
                    )
                }
            } else {
                // Back — scrollable for extensive content
                Column(
                    modifier = Modifier
                        .graphicsLayer { this.rotationY = 180f }
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val contentParts = remember(card.content) {
                        card.content.split("Analogy:", limit = 2)
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = contentParts[0].trim(),
                            style = Entheos.typography.bodyReading.copy(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Light,
                            ),
                            color = PrimaryText,
                            textAlign = TextAlign.Start
                        )
                        
                        if (contentParts.size > 1) {
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = "Analogy:",
                                style = Entheos.typography.labelUI.copy(
                                    fontSize = 12.sp,
                                    color = AccentGold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = contentParts[1].trim(),
                                style = Entheos.typography.bodyReading.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Light
                                ),
                                color = SecondaryText,
                                textAlign = TextAlign.Start
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))
                    Text(
                        text = "TAP TO CONTINUE",
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 9.sp,
                            letterSpacing = 2.sp,
                        ),
                        color = SecondaryText.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCompleteView(onComplete: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Lesson Complete",
            style = Entheos.typography.displayLarge.copy(
                fontSize = 32.sp,
                lineHeight = 40.sp
            ),
            color = AccentGold
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "You have integrated these mind cards.",
            style = Entheos.typography.bodyReading.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            color = SecondaryText
        )
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(AccentGold)
                .clickable(onClick = onComplete)
                .padding(horizontal = 32.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Continue Journey",
                style = Entheos.typography.labelUI,
                color = Surface
            )
        }
    }
}
