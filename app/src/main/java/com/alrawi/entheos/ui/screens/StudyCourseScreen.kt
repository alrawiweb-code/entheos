package com.alrawi.entheos.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.StudyCourse
import com.alrawi.entheos.data.StudyProgressManager
import com.alrawi.entheos.data.studyCourses
import com.alrawi.entheos.ui.theme.*

@Composable
fun StudyCourseScreen(
    traditionId: String,
    studyProgressManager: StudyProgressManager,
    onBack: () -> Unit,
    onLessonSelected: (String, String) -> Unit,
) {
    val course = remember(traditionId) { studyCourses.find { it.traditionId == traditionId } }
    var selectedTab by remember { mutableStateOf("Path") }

    // Collect completed lesson IDs from persistence
    val completedLessonIds by studyProgressManager.completedLessonIds.collectAsState(initial = emptySet())

    if (course == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Course not found", color = PrimaryText)
        }
        return
    }

    // Calculate real progress
    val progress = studyProgressManager.calculateProgress(course, completedLessonIds)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600, easing = EntheosCurve),
        label = "courseProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmMarble)
    ) {
        // ── Top Bar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 8.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = traditionId.uppercase(),
                style = Entheos.typography.labelUI,
                color = MutedText
            )
        }

        // ── Header Section ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Course Journey",
                style = Entheos.typography.displayLarge.copy(
                    fontSize = 28.sp,
                    lineHeight = 36.sp
                ),
                color = PrimaryText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Deepen your understanding through structured learning and foundational texts.",
                style = Entheos.typography.bodyReading.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                color = SecondaryText
            )

            Spacer(Modifier.height(16.dp))

            // ── Progress Bar ──
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PROGRESS",
                        style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                        color = MutedText
                    )
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                        color = AccentGold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(Divider)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(AccentGold)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Tabs ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CourseTab(
                    title = "The Path",
                    isSelected = selectedTab == "Path",
                    onClick = { selectedTab = "Path" }
                )
                CourseTab(
                    title = "The Library",
                    isSelected = selectedTab == "Library",
                    onClick = { selectedTab = "Library" }
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        // ── Content ──
        Box(modifier = Modifier.weight(1f)) {
            if (selectedTab == "Path") {
                PathContent(course, completedLessonIds, studyProgressManager, onLessonSelected)
            } else {
                LibraryContent(course)
            }
        }
    }
}

@Composable
private fun CourseTab(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = Entheos.typography.labelUI.copy(fontSize = 14.sp),
            color = if (isSelected) PrimaryText else MutedText
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(2.dp)
                .background(if (isSelected) AccentGold else Color.Transparent)
        )
    }
}

@Composable
private fun PathContent(
    course: StudyCourse,
    completedLessonIds: Set<String>,
    studyProgressManager: StudyProgressManager,
    onLessonSelected: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(course.modules) { module ->
            val completedInModule = module.lessons.count { it.id in completedLessonIds }
            val totalInModule = module.lessons.size
            val moduleProgress = studyProgressManager.calculateModuleProgress(module, completedLessonIds)
            val isModuleComplete = completedInModule == totalInModule && totalInModule > 0

            val animatedModuleProgress by animateFloatAsState(
                targetValue = moduleProgress,
                animationSpec = tween(durationMillis = 500, easing = EntheosCurve),
                label = "moduleProgress_${module.id}"
            )

            Column {
                // ── Module Header with completion info ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Module title
                    Text(
                        text = module.title,
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = if (isModuleComplete) AccentGold else PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(8.dp))

                    // Completion fraction badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isModuleComplete) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(AccentGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Module Complete",
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        Text(
                            text = "$completedInModule/$totalInModule",
                            style = Entheos.typography.labelUI.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (isModuleComplete) AccentGold else MutedText
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = module.description,
                    style = Entheos.typography.bodyReading.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = SecondaryText
                )

                Spacer(Modifier.height(6.dp))

                // ── Module-level mini progress bar ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(Divider.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedModuleProgress)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(AccentGold)
                    )
                }

                Spacer(Modifier.height(14.dp))

                module.lessons.forEach { lesson ->
                    val isLessonCompleted = lesson.id in completedLessonIds
                    LessonCard(
                        title = lesson.title,
                        subtitle = lesson.subtitle,
                        duration = lesson.durationMinutes,
                        isCompleted = isLessonCompleted,
                        onClick = { onLessonSelected(module.id, lesson.id) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    title: String,
    subtitle: String,
    duration: Int,
    isCompleted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isCompleted) CardSurface else CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isCompleted) {
                        Modifier.border(
                            width = 0.5.dp,
                            color = AccentGold.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else Modifier
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon — checkmark for completed, play for pending
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isCompleted) AccentGold.copy(alpha = 0.12f) else SecondarySurface)
                    .border(
                        0.5.dp,
                        if (isCompleted) AccentGold.copy(alpha = 0.3f) else Divider,
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.PlayArrow,
                    contentDescription = if (isCompleted) "Completed" else "Start Lesson",
                    tint = AccentGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = Entheos.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    ),
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = Entheos.typography.bodyReading.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    ),
                    color = SecondaryText
                )
            }

            // Status label — "Completed" or duration
            if (isCompleted) {
                Text(
                    text = "Done",
                    style = Entheos.typography.labelUI.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = AccentGold
                )
            } else {
                Text(
                    text = "$duration m",
                    style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun LibraryContent(course: StudyCourse) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(course.books) { book ->
            BookCard(book)
        }
    }
}

@Composable
private fun BookCard(book: com.alrawi.entheos.data.StudyBook) {
    val uriHandler = LocalUriHandler.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                // Mock Book Cover
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(90.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Divider),
                    contentAlignment = Alignment.Center
                ) {
                    if (book.coverUrl == null) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Book Cover Placeholder",
                            tint = MutedText,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        // TODO: load actual image when coverUrls are present
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = Entheos.typography.displayLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 24.sp
                        ),
                        color = PrimaryText
                    )
                    Text(
                        text = book.author,
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontStyle = FontStyle.Italic
                        ),
                        color = SecondaryText
                    )
                    
                    // Read Online Button always visible in collapsed header area
                    book.readingLink?.let { link ->
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Divider.copy(alpha = 0.2f))
                                .clickable { uriHandler.openUri(link) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Read Online",
                                style = Entheos.typography.labelUI.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                color = AccentGold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Read Online",
                                tint = AccentGold,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MutedText
                    )
                }
            }

            if (expanded) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Divider.copy(alpha = 0.5f), thickness = 0.5.dp)
                Spacer(Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    book.bookType?.let {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Divider.copy(alpha = 0.3f),
                            contentColor = AccentGold
                        ) {
                            Text(
                                text = it,
                                style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    book.difficulty?.let {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Divider.copy(alpha = 0.3f),
                            contentColor = MutedText
                        ) {
                            Text(
                                text = it,
                                style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = book.description,
                    style = Entheos.typography.bodyReading.copy(
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    ),
                    color = SecondaryText
                )
            }
        }
    }
}
