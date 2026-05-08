package com.alrawi.entheos.ui.screens

import android.app.Application
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.alrawi.entheos.data.JournalDao
import com.alrawi.entheos.data.JournalEntry
import com.alrawi.entheos.data.SessionDao
import com.alrawi.entheos.data.SessionHistory
import com.alrawi.entheos.data.journalPrompts
import com.alrawi.entheos.data.traditions
import com.alrawi.entheos.ui.components.EntheosTextField
import com.alrawi.entheos.ui.components.GoldDivider
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val dao: JournalDao,
    private val sessionDao: SessionDao
) : ViewModel() {

    val entries = dao.getAllEntries().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val sessions = sessionDao.getAllSessions().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun saveEntry(prompt: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insert(JournalEntry(prompt = prompt, text = text))
        }
    }
}

enum class JournalTab { REFLECTIONS, PRACTICE }

@Composable
fun JournalScreen(
    viewModel: JournalViewModel = hiltViewModel(),
) {
    val entries by viewModel.entries.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    var activeTab by remember { mutableStateOf(JournalTab.REFLECTIONS) }

    val currentPrompt = remember {
        journalPrompts[(System.currentTimeMillis() / 86400000 % journalPrompts.size).toInt()]
    }
    var entryText by remember { mutableStateOf("") }

    // Save button flash animation
    var saveFlash by remember { mutableStateOf(false) }
    val saveAlpha by animateFloatAsState(
        targetValue = if (saveFlash) 1f else 0.7f,
        animationSpec = tween(SAVE_SETTLE, easing = EntheosCurve),
        label = "saveAlpha"
    )

    LaunchedEffect(saveFlash) {
        if (saveFlash) {
            kotlinx.coroutines.delay(50)
            saveFlash = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 32.dp),
    ) {
        // Header with Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "JOURNAL",
                style = Entheos.typography.labelUI,
                color = MutedText,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "REFLECTIONS",
                    style = Entheos.typography.tabLabel,
                    color = if (activeTab == JournalTab.REFLECTIONS) AccentGold else MutedText,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { activeTab = JournalTab.REFLECTIONS }
                )
                Text(
                    text = "PRACTICE",
                    style = Entheos.typography.tabLabel,
                    color = if (activeTab == JournalTab.PRACTICE) AccentGold else MutedText,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { activeTab = JournalTab.PRACTICE }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (activeTab == JournalTab.REFLECTIONS) {
            Text(
                text = "Reflections",
                style = Entheos.typography.displayLarge,
                color = PrimaryText,
            )

        Spacer(Modifier.height(32.dp))

        // Active prompt
        Text(
            text = currentPrompt,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
            ),
            color = MutedText,
        )

        Spacer(Modifier.height(24.dp))

        // Text input
        EntheosTextField(
            value = entryText,
            onValueChange = { entryText = it },
            placeholder = "Begin writing...",
        )

        Spacer(Modifier.height(16.dp))

        // Save button — right aligned
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .alpha(saveAlpha)
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button
                    ) {
                        saveFlash = true
                        viewModel.saveEntry(currentPrompt, entryText)
                        entryText = ""
                    }
                    .semantics {
                        contentDescription = "Save Journal Entry"
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "SAVE",
                    style = Entheos.typography.labelUI,
                    color = AccentGold.copy(alpha = saveAlpha),
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(0.5.dp)
                        .background(AccentGold.copy(alpha = saveAlpha))
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        GoldDivider()

        Spacer(Modifier.height(16.dp))

        // Previous entries
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(entries, key = { it.id }) { entry ->
                val dateFormatted = try {
                    val dt = LocalDateTime.parse(entry.date)
                    dt.format(DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm"))
                } catch (e: Exception) {
                    entry.date
                }

                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = dateFormatted.uppercase(),
                        style = Entheos.typography.tabLabel.copy(fontSize = 9.sp),
                        color = MutedText,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = entry.text,
                        style = Entheos.typography.headlineMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp,
                        ),
                        color = SecondaryText,
                    )
                }

                GoldDivider()
            }
        }
    } else {
        PracticeHistoryView(sessions)
    }
    }
}

@Composable
fun PracticeHistoryView(sessions: List<SessionHistory>) {
    val totalSessions = sessions.size
    val totalMinutes = sessions.sumOf { it.durationMinutes }

    Text(
        text = "History",
        style = Entheos.typography.displayLarge,
        color = PrimaryText,
    )
    
    Spacer(Modifier.height(16.dp))

    Text(
        text = "$totalSessions Sessions • $totalMinutes Minutes Total",
        style = Entheos.typography.headlineMedium.copy(
            fontSize = 16.sp,
            fontStyle = FontStyle.Normal
        ),
        color = AccentGold,
    )

    Spacer(Modifier.height(32.dp))
    GoldDivider()
    Spacer(Modifier.height(16.dp))

    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(sessions, key = { it.id }) { session ->
            val dateFormatted = try {
                val dt = java.time.Instant.ofEpochMilli(session.timestamp)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDateTime()
                dt.format(DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm"))
            } catch (e: Exception) {
                ""
            }

            val practiceName = traditions.flatMap { it.practices }.firstOrNull { it.id == session.practiceId }?.name ?: session.practiceId

            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = dateFormatted.uppercase(),
                    style = Entheos.typography.tabLabel.copy(fontSize = 9.sp),
                    color = MutedText,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = session.traditionName.uppercase(),
                    style = Entheos.typography.tabLabel,
                    color = AccentGold,
                )
                
                Spacer(Modifier.height(4.dp))

                Text(
                    text = "$practiceName • ${session.durationMinutes}m",
                    style = Entheos.typography.headlineMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Light,
                        fontStyle = FontStyle.Italic,
                    ),
                    color = SecondaryText,
                )
            }

            GoldDivider()
        }
    }
}
