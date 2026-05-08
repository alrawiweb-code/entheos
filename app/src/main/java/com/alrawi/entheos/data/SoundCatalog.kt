package com.alrawi.entheos.data

import com.alrawi.entheos.R

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Catalog of all available ambient soundscapes for meditation sessions.
 *
 * Each entry maps to either:
 * - A bundled .ogg file in res/raw/ (via [rawResId])
 * - A procedurally generated sound (via [isGenerated])
 * - Pure silence (no playback at all)
 *
 * [icon] references a vector graphic for UI rendering.
 */
enum class AmbientSound(
    val id: String,
    val displayName: String,
    val icon: ImageVector,
    val rawResId: Int? = null,
    val isGenerated: Boolean = false,
    val isSilence: Boolean = false,
) {
    GENTLE_RAIN("gentle_rain",          "Gentle Rain",           Icons.Rounded.WaterDrop, rawResId = R.raw.gentle_rain),
    RAIN_ON_WINDOW("rain_window",       "Rain on Window",        Icons.Rounded.Cloud, rawResId = R.raw.rain_window),
    OCEAN_WAVES("ocean_waves",          "Ocean Waves",           Icons.Rounded.Waves, rawResId = R.raw.ocean_waves),
    FOREST_BIRDS("forest_birds",        "Forest Birds",          Icons.Rounded.Forest, rawResId = R.raw.forest_birds),
    FLOWING_RIVER("flowing_river",      "Flowing River",         Icons.Rounded.Water, rawResId = R.raw.flowing_river),

    CRACKLING_FIREPLACE("fireplace",    "Crackling Fireplace",   Icons.Rounded.LocalFireDepartment, rawResId = R.raw.fireplace),
    BROWN_NOISE("brown_noise",          "Brown Noise",           Icons.Rounded.GraphicEq, isGenerated = true),
    WHITE_NOISE("white_noise",          "White Noise",           Icons.Rounded.GraphicEq, isGenerated = true),
    TIBETAN_SINGING_BOWLS("tibetan_bowls", "Tibetan Bowls",      Icons.Rounded.RoomService,      rawResId = R.raw.tibetan_bowls),
    SOFT_TEMPLE_BELLS("temple_bells",   "Soft Temple Bells",     Icons.Rounded.Notifications,      rawResId = R.raw.temple_bells),
    OM_CHANT("om_chant",               "OM Chant",              Icons.Rounded.SelfImprovement,      rawResId = R.raw.om_chant),
    SOFT_PIANO("soft_piano",           "Soft Piano Ambient",    Icons.Rounded.Piano, rawResId = R.raw.soft_piano),
    DEEP_AMBIENT_DRONE("ambient_drone", "Deep Ambient Drone",    Icons.Rounded.Speaker, rawResId = R.raw.ambient_drone),
    PURE_SILENCE("silence",            "Pure Silence",          Icons.Rounded.VolumeOff,    isSilence = true);

    companion object {
        fun fromId(id: String): AmbientSound =
            entries.firstOrNull { it.id == id } ?: GENTLE_RAIN
    }
}

/**
 * Catalog of all available timer-ending sounds.
 *
 * [icon] references a vector graphic for UI rendering.
 */
enum class TimerSound(
    val id: String,
    val displayName: String,
    val icon: ImageVector,
    val rawResId: Int? = null,
    val isHapticOnly: Boolean = false,
) {
    TIBETAN_BOWL_STRIKE("tibetan_strike", "Tibetan Singing Bowl", Icons.Rounded.RoomService, rawResId = R.raw.tibetan_strike),
    ZEN_TEMPLE_BELL("zen_bell",           "Zen Temple Bell",      Icons.Rounded.Notifications, rawResId = R.raw.zen_bell),
    TINGSHA_BELLS("tingsha",              "Tingsha Bells",        Icons.Rounded.Hearing, rawResId = R.raw.tingsha),

    SOFT_WIND_CHIME("wind_chime",         "Soft Wind Chime",      Icons.Rounded.Air, rawResId = R.raw.wind_chime),
    MONASTERY_BELL("monastery_bell",      "Monastery Bell",       Icons.Rounded.Church, rawResId = R.raw.monastery_bell),

    SOFT_GONG("soft_gong",               "Soft Gong",            Icons.Rounded.Circle, rawResId = R.raw.soft_gong),
    MOKTAK_CLAPPER("moktak",             "Wooden Moktak",        Icons.Rounded.Spa, rawResId = R.raw.moktak),

    CATHEDRAL_BELL("cathedral_bell",      "Cathedral Bell",       Icons.Rounded.Church, rawResId = R.raw.cathedral_bell),
    KOSHI_CHIMES("koshi",                "Koshi Chimes",         Icons.Rounded.Air, rawResId = R.raw.koshi),

    DEEP_DRONE_BELL("drone_bell",         "Deep Drone Bell",      Icons.Rounded.NotificationsActive, rawResId = R.raw.drone_bell),
    SILENT_VIBRATION("vibration",        "Silent Vibration",     Icons.Rounded.Vibration, isHapticOnly = true);

    companion object {
        fun fromId(id: String): TimerSound =
            entries.firstOrNull { it.id == id } ?: TIBETAN_BOWL_STRIKE
    }
}
