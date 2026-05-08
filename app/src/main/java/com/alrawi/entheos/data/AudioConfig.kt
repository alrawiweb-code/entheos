package com.alrawi.entheos.data

/**
 * Audio configuration for a meditation session.
 * Ambient and chimes are independent layers — both can be active simultaneously.
 * A guided session replaces the ambient layer, but chimes can still play on top.
 */
data class AudioConfig(
    val ambientEnabled: Boolean = true,
    val selectedAmbient: AmbientSound = AmbientSound.GENTLE_RAIN,
    val selectedTimerSound: TimerSound = TimerSound.TIBETAN_BOWL_STRIKE,
    val ambientVolume: Float = 0.7f,
    val chimeVolume: Float = 0.8f,
    val chimeConfig: ChimeConfig = ChimeConfig.OFF,
    val customChimeIntervalMinutes: Int? = null,
    val guidedSessionId: String? = null,
    val guidedMinDurationSeconds: Int = 0,
)

/**
 * Interval bell presets. Each defines when bells ring during a session.
 */
enum class ChimeConfig(val label: String, val shortLabel: String) {
    OFF("Off", "Off"),
    START_ONLY("Start Only", "Start"),
    HALFWAY("Halfway", "½"),
    THIRDS("Thirds", "⅓"),
    EVERY_5_MIN("Every 5 min", "5m"),
    EVERY_10_MIN("Every 10 min", "10m"),
    EVERY_15_MIN("Every 15 min", "15m");

    /** Returns the next config in the cycle (wraps around). */
    fun next(): ChimeConfig {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }

    /**
     * Calculate the exact seconds at which chimes should fire,
     * given the total session duration in seconds.
     */
    fun chimeTimes(totalSeconds: Int): List<Int> {
        if (totalSeconds <= 0) return emptyList()
        return when (this) {
            OFF -> emptyList()
            START_ONLY -> listOf(0)
            HALFWAY -> listOf(totalSeconds / 2)
            THIRDS -> listOf(totalSeconds / 3, (totalSeconds * 2) / 3)
            EVERY_5_MIN -> {
                val interval = 5 * 60
                if (totalSeconds <= interval) return emptyList()
                (interval until totalSeconds step interval).toList()
            }
            EVERY_10_MIN -> {
                val interval = 10 * 60
                if (totalSeconds <= interval) return emptyList()
                (interval until totalSeconds step interval).toList()
            }
            EVERY_15_MIN -> {
                val interval = 15 * 60
                if (totalSeconds <= interval) return emptyList()
                (interval until totalSeconds step interval).toList()
            }
        }
    }
}

/**
 * Audio asset mapping for a single tradition.
 */
data class TraditionAudio(
    val traditionId: String,
    val ambientResId: Int?,       // R.raw.ambient_xxx — null if no asset yet
    val chimeResId: Int?,         // R.raw.chime_xxx — null = use default
    val guidedSessions: List<GuidedSession> = emptyList(),
)

/**
 * A guided audio session bundled in res/raw/.
 */
data class GuidedSession(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val audioResId: Int,
)
