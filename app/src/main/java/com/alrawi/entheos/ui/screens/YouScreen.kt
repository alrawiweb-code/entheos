package com.alrawi.entheos.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.alrawi.entheos.data.SessionHistory
import com.alrawi.entheos.data.StudyProgressManager
import com.alrawi.entheos.data.ThemeManager
import com.alrawi.entheos.data.ThemeMode
import com.alrawi.entheos.data.studyCourses
import com.alrawi.entheos.data.traditions
import com.alrawi.entheos.ui.components.*
import com.alrawi.entheos.ui.theme.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun YouScreen(
    studyProgressManager: StudyProgressManager,
    themeManager: ThemeManager,
    onTraditionSelected: (String) -> Unit = {},
    viewModel: YouViewModel = hiltViewModel(),
) {
    val profile by viewModel.userProfile.collectAsState()
    val totalSessions by viewModel.totalSessions.collectAsState()
    val totalMinutes by viewModel.totalMinutes.collectAsState()
    val currentStreak by viewModel.currentStreak.collectAsState()
    val traditionSlices by viewModel.traditionSlices.collectAsState()
    val weeklyBars by viewModel.weeklyBars.collectAsState()
    val completedLessonIds by viewModel.completedLessonIds.collectAsState()
    val allSessions by viewModel.allSessions.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()

    val memberSinceFormatted = remember(profile.memberSince) {
        try {
            val dt = Instant.ofEpochMilli(profile.memberSince)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            dt.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        } catch (e: Exception) {
            "2026"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmMarble),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        // ── Profile Header ──
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "YOU",
                    style = Entheos.typography.labelUI,
                    color = MutedText,
                )

                Spacer(Modifier.height(20.dp))

                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Divider.copy(alpha = 0.4f))
                        .border(1.dp, AccentGold.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = profile.displayName.take(1).uppercase(),
                        style = Entheos.typography.displayLarge.copy(fontSize = 28.sp),
                        color = AccentGold,
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = profile.displayName,
                    style = Entheos.typography.displayLarge.copy(
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                    ),
                    color = PrimaryText,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Member since $memberSinceFormatted",
                    style = Entheos.typography.headlineMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                        fontStyle = FontStyle.Italic,
                    ),
                    color = MutedText,
                )

                Spacer(Modifier.height(20.dp))

                // ── Theme Selector ──
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SecondarySurface.copy(alpha = 0.5f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeOption(
                        label = "SYSTEM",
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) }
                    )
                    ThemeOption(
                        label = "LIGHT",
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) }
                    )
                    ThemeOption(
                        label = "DARK",
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { viewModel.setThemeMode(ThemeMode.DARK) }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Sign in placeholder (future)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp, AccentGold.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.clickable { /* Future: Google Sign-In */ },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "SIGN IN",
                            style = Entheos.typography.labelUI.copy(
                                fontSize = 10.sp,
                                letterSpacing = 2.sp,
                            ),
                            color = AccentGold,
                        )
                    }
                }
            }
        }

        // ── Hero Stats Row ──
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatCard(value = "$totalSessions", label = "SESSIONS")
                StatCard(value = "$totalMinutes", label = "MINUTES")
                StatCard(
                    value = "$currentStreak",
                    label = if (currentStreak == 1) "DAY STREAK" else "DAY STREAK"
                )
            }
        }

        // ── Tradition Breakdown ──
        item {
            if (traditionSlices.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, start = 24.dp, end = 24.dp),
                ) {
                    SectionHeader(title = "YOUR PRACTICE")

                    Spacer(Modifier.height(20.dp))

                    // Donut chart centered
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val dominant = traditionSlices.maxByOrNull { it.value }
                        DonutChart(
                            slices = traditionSlices,
                            centerLabel = dominant?.label ?: "",
                            centerSubLabel = "most practiced",
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Legend
                    val total = traditionSlices.sumOf { it.value.toDouble() }.toFloat()
                    traditionSlices.forEach { slice ->
                        DonutLegendItem(slice = slice, total = total)
                    }
                }
            }
        }

        // ── Weekly Activity ──
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 24.dp, end = 24.dp),
            ) {
                SectionHeader(title = "THIS WEEK")

                Spacer(Modifier.height(16.dp))

                WeeklyBarChart(days = weeklyBars)
            }
        }

        // ── Study Progress Summary (only started traditions) ──
        val startedCourses = studyCourses.filter { course ->
            course.modules.any { module ->
                module.lessons.any { lesson -> lesson.id in completedLessonIds }
            }
        }

        if (startedCourses.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, start = 24.dp, end = 24.dp),
                ) {
                    SectionHeader(title = "STUDY PROGRESS")

                    Spacer(Modifier.height(12.dp))
                }
            }

            items(startedCourses) { course ->
                val totalLessons = course.modules.sumOf { it.lessons.size }
                val completedCount = course.modules.sumOf { module ->
                    module.lessons.count { lesson -> lesson.id in completedLessonIds }
                }
                val progress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(600, easing = EntheosCurve),
                    label = "studyProgress_${course.traditionId}"
                )

                val traditionName = traditions.find { it.id == course.traditionId }?.name
                    ?: course.traditionId.replaceFirstChar { it.uppercase() }

                StudyProgressCard(
                    traditionName = traditionName,
                    completed = completedCount,
                    total = totalLessons,
                    progress = animatedProgress,
                    onClick = { onTraditionSelected(course.traditionId) },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                )
            }
        }

        // ── Meditation History ──
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 24.dp, end = 24.dp),
            ) {
                SectionHeader(title = "MEDITATION HISTORY")

                Spacer(Modifier.height(12.dp))

                if (allSessions.isEmpty()) {
                    Text(
                        text = "Complete your first meditation to see your history here.",
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light,
                            fontStyle = FontStyle.Italic,
                        ),
                        color = MutedText,
                    )
                }
            }
        }

        items(allSessions, key = { it.id }) { session ->
            SessionHistoryItem(
                session = session,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}

// ── Sub-components ──

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) AccentGold else Color.Transparent,
        animationSpec = tween(300),
        label = "themeOptionBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Surface else MutedText,
        animationSpec = tween(300),
        label = "themeOptionText"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = Entheos.typography.labelUI.copy(
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = textColor
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Column {
        Text(
            text = title,
            style = Entheos.typography.labelUI.copy(
                fontSize = 10.sp,
                letterSpacing = 2.sp,
            ),
            color = MutedText,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(1.dp)
                .background(AccentGold)
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(90.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = Entheos.typography.displayLarge.copy(
                fontSize = 24.sp,
                lineHeight = 28.sp,
            ),
            color = AccentGold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = Entheos.typography.labelUI.copy(
                fontSize = 8.sp,
                letterSpacing = 1.5.sp,
            ),
            color = MutedText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StudyProgressCard(
    traditionName: String,
    completed: Int,
    total: Int,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isComplete = completed == total && total > 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = CardSurface,
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            if (isComplete) AccentGold.copy(alpha = 0.4f) else Divider,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = traditionName,
                    style = Entheos.typography.headlineMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (isComplete) AccentGold else PrimaryText,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isComplete) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(AccentGold),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Complete",
                                tint = Color.White,
                                modifier = Modifier.size(9.dp),
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = "$completed/$total",
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = if (isComplete) AccentGold else MutedText,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(Divider.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(AccentGold)
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (completed == 0) "Start" else if (isComplete) "Completed" else "Continue",
                style = Entheos.typography.labelUI.copy(
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                ),
                color = AccentGold,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun SessionHistoryItem(
    session: SessionHistory,
    modifier: Modifier = Modifier,
) {
    val dateFormatted = remember(session.timestamp) {
        try {
            val dt = Instant.ofEpochMilli(session.timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
            dt.format(DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm"))
        } catch (e: Exception) {
            ""
        }
    }

    val practiceName = remember(session.practiceId) {
        traditions.flatMap { it.practices }
            .firstOrNull { it.id == session.practiceId }?.name
            ?: session.practiceId
    }

    Column(modifier = modifier.padding(vertical = 10.dp)) {
        Text(
            text = dateFormatted.uppercase(),
            style = Entheos.typography.tabLabel.copy(fontSize = 9.sp),
            color = MutedText,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = session.traditionName.uppercase(),
            style = Entheos.typography.tabLabel,
            color = AccentGold,
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = "$practiceName · ${session.durationMinutes}m",
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
            ),
            color = SecondaryText,
        )

        Spacer(Modifier.height(10.dp))

        GoldDivider()
    }
}
