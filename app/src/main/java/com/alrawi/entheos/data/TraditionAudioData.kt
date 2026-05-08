package com.alrawi.entheos.data

/**
 * Static mapping of audio assets per tradition.
 *
 * Resource IDs are nullable — when null, the audio manager will
 * gracefully skip playback (silent fallback). This lets the code
 * architecture exist before actual audio files are sourced.
 *
 * Once you add .ogg files to res/raw/, replace null with the R.raw.xxx reference.
 */
val traditionAudioMap: Map<String, TraditionAudio> = mapOf(
    "advaita" to TraditionAudio(
        traditionId = "advaita",
        ambientResId = null,   // future: R.raw.ambient_advaita (tanpura drone)
        chimeResId = null,     // future: R.raw.chime_tibetan_bowl
    ),
    "vipassana" to TraditionAudio(
        traditionId = "vipassana",
        ambientResId = null,   // future: R.raw.ambient_vipassana (forest ambience)
        chimeResId = null,     // future: R.raw.chime_singing_bowl
    ),
    "sufism" to TraditionAudio(
        traditionId = "sufism",
        ambientResId = null,   // future: R.raw.ambient_sufism (ney flute)
        chimeResId = null,     // future: R.raw.chime_soft_bell
    ),
    "zen" to TraditionAudio(
        traditionId = "zen",
        ambientResId = null,   // future: R.raw.ambient_zen (temple rain)
        chimeResId = null,     // future: R.raw.chime_zen_bell
    ),
    "contemplative" to TraditionAudio(
        traditionId = "contemplative",
        ambientResId = null,   // future: R.raw.ambient_contemplative (organ drone)
        chimeResId = null,     // future: R.raw.chime_church_bell
    ),
)

/** Default chime resource ID — used when a tradition has no specific chime. */
val defaultChimeResId: Int? = null // future: R.raw.chime_default
