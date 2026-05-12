package com.alrawi.entheos.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alrawi.entheos.data.*
import com.alrawi.entheos.ui.components.DayBar
import com.alrawi.entheos.ui.components.DonutSlice
import com.alrawi.entheos.ui.components.TraditionColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class YouViewModel @Inject constructor(
    private val sessionDao: SessionDao,
    private val studyProgressManager: StudyProgressManager,
    private val userProfileManager: UserProfileManager,
    private val themeManager: ThemeManager,
) : ViewModel() {

    // ── Theme ──
    val themeMode = themeManager.themeMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ThemeMode.SYSTEM
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themeManager.setThemeMode(mode)
        }
    }

    // ── Profile ──
    val userProfile = userProfileManager.userProfile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProfile()
    )

    // ── Session Stats ──
    val totalSessions = sessionDao.getTotalSessionCount().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    val totalMinutes = sessionDao.getTotalMinutes().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    val allSessions = sessionDao.getAllSessions().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // ── Tradition Breakdown for Donut Chart ──
    val traditionSlices: StateFlow<List<DonutSlice>> = sessionDao.getTraditionStats()
        .map { stats ->
            stats.mapIndexed { index, stat ->
                DonutSlice(
                    label = stat.traditionName,
                    value = stat.sessionCount.toFloat(),
                    color = TraditionColors[index % TraditionColors.size],
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Weekly Activity ──
    val weeklyBars: StateFlow<List<DayBar>> = run {
        val today = LocalDate.now()
        val startOfWeek = today.with(DayOfWeek.MONDAY)
        val startMillis = startOfWeek.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

        sessionDao.getSessionsInRange(startMillis, endMillis)
            .map { sessions ->
                val minutesByDay = mutableMapOf<DayOfWeek, Int>()
                sessions.forEach { session ->
                    val day = Instant.ofEpochMilli(session.timestamp)
                        .atZone(ZoneId.systemDefault())
                        .dayOfWeek
                    minutesByDay[day] = (minutesByDay[day] ?: 0) + session.durationMinutes
                }

                DayOfWeek.values().map { dow ->
                    DayBar(
                        label = dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        minutes = minutesByDay[dow] ?: 0,
                    )
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DayOfWeek.values().map { dow ->
                    DayBar(
                        label = dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        minutes = 0,
                    )
                }
            )
    }

    // ── Streak ──
    val currentStreak: StateFlow<Int> = sessionDao.getDistinctDays()
        .map { dayEpochs ->
            if (dayEpochs.isEmpty()) return@map 0

            val todayEpoch = LocalDate.now().toEpochDay()
            var streak = 0
            var expectedDay = todayEpoch

            // dayEpochs is ordered DESC — most recent first
            for (dayEpoch in dayEpochs) {
                if (dayEpoch == expectedDay) {
                    streak++
                    expectedDay--
                } else if (dayEpoch == expectedDay + 1) {
                    // User hasn't meditated yet today but did yesterday
                    // On first iteration only
                    if (streak == 0) {
                        expectedDay = dayEpoch
                        streak++
                        expectedDay--
                    } else {
                        break
                    }
                } else {
                    break
                }
            }
            streak
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ── Study Progress ──
    val completedLessonIds = studyProgressManager.completedLessonIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet()
    )

    // ── Actions ──
    fun saveDisplayName(name: String) {
        viewModelScope.launch {
            userProfileManager.saveDisplayName(name)
        }
    }

    init {
        viewModelScope.launch {
            userProfileManager.ensureMemberSince()
        }
    }
}
