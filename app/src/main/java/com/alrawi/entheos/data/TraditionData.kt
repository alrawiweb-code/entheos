package com.alrawi.entheos.data

data class Tradition(
    val id: String,
    val name: String,
    val description: String,
    val guideText: String,
    val practices: List<Practice>,
)

data class Practice(
    val id: String,
    val name: String,
    val description: String,
    val durations: List<Int>, // minutes
    val guidingSentence: String,
    val instructionalNote: String,
)

val traditions = listOf(
    Tradition(
        id = "advaita",
        name = "Advaita Vedanta",
        description = "The path of non-dual self-inquiry",
        guideText = "Turn your attention inward and investigate the source of your own awareness.",
        practices = listOf(
            Practice(
                id = "atma_vichara",
                name = "Self-Inquiry",
                description = "Atma Vichara — tracing the 'I' to its source",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "Ask yourself: Who am I? Let every answer dissolve.",
                instructionalNote = "Do not answer the question intellectually. Let it turn inward until the questioner dissolves."
            ),
            Practice(
                id = "neti_neti",
                name = "Neti Neti",
                description = "Not this, not this — negation of the false",
                durations = listOf(10, 15, 20),
                guidingSentence = "Whatever can be observed is not you. Rest in what remains.",
                instructionalNote = "Observe each thought, sensation, and identity. Gently negate it. What cannot be negated is the Self."
            ),
            Practice(
                id = "witness",
                name = "Witness Meditation",
                description = "Abiding as the silent observer",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "You are the awareness in which all experience arises and passes.",
                instructionalNote = "Simply observe. Do not follow, resist, or interpret. Remain as the witness."
            ),
        )
    ),
    Tradition(
        id = "vipassana",
        name = "Vipassanā",
        description = "Insight through careful observation",
        guideText = "Anchor yourself in the present moment through careful, non-reactive observation.",
        practices = listOf(
            Practice(
                id = "anapanasati",
                name = "Ānāpānasati",
                description = "Mindfulness of breathing",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "Breathe in, knowing you breathe in. Breathe out, knowing you breathe out.",
                instructionalNote = "Rest your attention at the nostrils. When the mind wanders, gently return. No force."
            ),
            Practice(
                id = "body_scanning",
                name = "Body Scanning",
                description = "Systematic awareness of sensation",
                durations = listOf(10, 15, 20),
                guidingSentence = "Move your attention slowly from the crown of the head to the soles of the feet.",
                instructionalNote = "Observe each sensation — pleasant, unpleasant, or neutral — with equanimity. Do not react."
            ),
            Practice(
                id = "noting",
                name = "Noting Practice",
                description = "Gentle mental labeling of experience",
                durations = listOf(5, 10, 15),
                guidingSentence = "Note what arises: thinking, feeling, hearing. Then let it pass.",
                instructionalNote = "Use soft mental labels. The label is a whisper, not a command. Return to bare awareness between notes."
            ),
        )
    ),
    Tradition(
        id = "sufism",
        name = "Sufism",
        description = "The remembrance of the Beloved",
        guideText = "Polish the mirror of your heart and awaken to the presence of the Beloved.",
        practices = listOf(
            Practice(
                id = "dhikr",
                name = "Dhikr",
                description = "Remembrance through sacred repetition",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "Let the Name fill you until there is no room for anything else.",
                instructionalNote = "Repeat the sacred phrase silently. Let it descend from the tongue to the heart. Breathe with it."
            ),
            Practice(
                id = "muraqaba",
                name = "Murāqaba",
                description = "Contemplative watchfulness of the heart",
                durations = listOf(10, 15, 20),
                guidingSentence = "Sit before the Presence. You are seen before you see.",
                instructionalNote = "Close your eyes. Place your attention in the heart. Wait, without expectation, for what comes."
            ),
            Practice(
                id = "whirling",
                name = "Whirling Meditation",
                description = "Turning as the axis of stillness",
                durations = listOf(10, 15),
                guidingSentence = "The body turns. The center is still. You are the center.",
                instructionalNote = "This practice is traditionally done standing. If seated, visualize the turning within. Let dizziness become clarity."
            ),
        )
    ),
    Tradition(
        id = "zen",
        name = "Zen Buddhism",
        description = "Direct pointing at the mind",
        guideText = "Drop all concepts and simply rest in the immediacy of this very moment.",
        practices = listOf(
            Practice(
                id = "zazen",
                name = "Zazen",
                description = "Shikantaza — just sitting, nothing else",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "Sit down and quietly close your eyes. Let go of all involvement.",
                instructionalNote = "Ensure your posture is upright yet relaxed. Breathe deliberately from the hara."
            ),
            Practice(
                id = "kinhin",
                name = "Kinhin",
                description = "Walking meditation between sittings",
                durations = listOf(5, 10),
                guidingSentence = "Each step is complete. There is nowhere to arrive.",
                instructionalNote = "Walk slowly in a circle. Synchronize breath and step. Eyes lowered, gaze soft."
            ),
            Practice(
                id = "koan",
                name = "Koan Practice",
                description = "A question that breaks the thinking mind",
                durations = listOf(10, 15, 20),
                guidingSentence = "What was your original face before your parents were born?",
                instructionalNote = "Do not think about the koan. Become the koan. Let it sit in your belly like a hot iron ball."
            ),
        )
    ),
    Tradition(
        id = "contemplative",
        name = "Contemplative",
        description = "Christian prayer of silent union",
        guideText = "Enter the inner room and surrender gently to the silent presence of God.",
        practices = listOf(
            Practice(
                id = "centering_prayer",
                name = "Centering Prayer",
                description = "Resting in God beyond words and thoughts",
                durations = listOf(10, 15, 20),
                guidingSentence = "Be still and know. Let your sacred word be the gentle return.",
                instructionalNote = "Choose a sacred word. When thoughts arise, gently return to it. Consent to God's presence and action."
            ),
            Practice(
                id = "lectio_divina",
                name = "Lectio Divina",
                description = "Sacred reading as contemplative prayer",
                durations = listOf(10, 15, 20),
                guidingSentence = "Read slowly. Let one word or phrase arrest you. Stay there.",
                instructionalNote = "Read, reflect, respond, rest. Do not study — receive. Let the text read you."
            ),
            Practice(
                id = "jesus_prayer",
                name = "The Jesus Prayer",
                description = "Lord Jesus Christ, have mercy on me",
                durations = listOf(5, 10, 15, 20),
                guidingSentence = "Let the prayer descend from the mind into the heart with each breath.",
                instructionalNote = "Inhale: Lord Jesus Christ, Son of God. Exhale: Have mercy on me. Let it become as natural as breathing."
            ),
        )
    ),
)
