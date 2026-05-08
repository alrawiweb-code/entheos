package com.alrawi.entheos.data

data class ContrastQuestion(
    val question: String,
    val answers: List<TraditionAnswer>,
)

data class TraditionAnswer(
    val traditionName: String,
    val answer: String,
)

val contrastQuestions = listOf(
    ContrastQuestion(
        question = "What is the nature of the self?",
        answers = listOf(
            TraditionAnswer("Advaita Vedanta", "The self is Brahman — infinite, undivided consciousness. The individual self is an illusion born of ignorance. When ignorance is removed, only the Self remains."),
            TraditionAnswer("Vipassanā", "There is no permanent self. What we call 'self' is a stream of momentary processes — form, feeling, perception, formations, consciousness — arising and passing."),
            TraditionAnswer("Sufism", "The self is a mirror of the Divine. The ego-self (nafs) veils the true self, which is a drop inseparable from the Ocean of Being."),
            TraditionAnswer("Zen Buddhism", "The question itself is the obstruction. Show me this self you speak of. If you can point to it, it is not it."),
            TraditionAnswer("Contemplative", "The self is made in the image of God. Its deepest truth is discovered not through analysis but through surrender — in union with the ground of all being."),
        )
    ),
    ContrastQuestion(
        question = "How does one begin?",
        answers = listOf(
            TraditionAnswer("Advaita Vedanta", "Begin by asking: Who am I? Not as a philosophical exercise, but as a turning of attention toward its own source. Follow the 'I' inward."),
            TraditionAnswer("Vipassanā", "Begin with the breath. Sit, close the eyes, and observe the natural rhythm of inhalation and exhalation. The breath is always available."),
            TraditionAnswer("Sufism", "Begin with remembrance. Take a sacred name or phrase and repeat it until the tongue falls silent and the heart continues alone."),
            TraditionAnswer("Zen Buddhism", "Sit down. Face the wall. Let go of all involvement. There is nothing to attain and nowhere to go. Just this."),
            TraditionAnswer("Contemplative", "Begin with a sacred word — a symbol of your intention to consent to God's presence. When thoughts come, gently return to it."),
        )
    ),
    ContrastQuestion(
        question = "What is the role of silence?",
        answers = listOf(
            TraditionAnswer("Advaita Vedanta", "Silence is the natural state of the Self. It is not the absence of sound but the absence of the one who listens for something."),
            TraditionAnswer("Vipassanā", "Silence is the field in which insight arises. Without external quieting, the subtle movements of mind remain unseen."),
            TraditionAnswer("Sufism", "Silence is the language of the Beloved. Words carry you to the door; silence opens it. In silence, the heart hears what the ears cannot."),
            TraditionAnswer("Zen Buddhism", "Silence is not something you practice. It is what remains when you stop adding. The mountains have always been silent."),
            TraditionAnswer("Contemplative", "Silence is the dwelling place of God. 'Be still and know.' It is not emptiness but the fullness from which all prayer arises."),
        )
    ),
    ContrastQuestion(
        question = "What happens after awakening?",
        answers = listOf(
            TraditionAnswer("Advaita Vedanta", "Nothing happens, because nothing was ever happening to the Self. The dream character does not wake up — you realize you were never the character."),
            TraditionAnswer("Vipassanā", "Awakening is not a destination but a deepening. Each moment of clear seeing is itself awakening. The path continues as long as there is suffering."),
            TraditionAnswer("Sufism", "After tasting union, the lover returns to the world, but sees the Beloved in every face. The journey continues — station after station, with no end."),
            TraditionAnswer("Zen Buddhism", "Before enlightenment: chop wood, carry water. After enlightenment: chop wood, carry water. But perhaps you laugh a little more."),
            TraditionAnswer("Contemplative", "You are drawn more deeply into love. Not a love you possess, but a love that possesses you. The fruits are compassion, humility, and an unshakeable peace."),
        )
    ),
    ContrastQuestion(
        question = "What is the relationship between teacher and student?",
        answers = listOf(
            TraditionAnswer("Advaita Vedanta", "The guru is the Self appearing as other. The guru does not give you truth — the guru removes what obscures it. In the end, guru and student are one."),
            TraditionAnswer("Vipassanā", "The teacher points the way but cannot walk it for you. The Buddha said: be a lamp unto yourself. The practice itself is the true teacher."),
            TraditionAnswer("Sufism", "The sheikh is the mirror in which the student sees their own face. Without a living guide, the path through the interior desert is perilous."),
            TraditionAnswer("Zen Buddhism", "The master is not gentle. The master breaks your crutches. Anything you lean on will be taken away, until you stand on nothing — and do not fall."),
            TraditionAnswer("Contemplative", "The spiritual director accompanies, not leads. They listen for the movement of the Spirit in the directee's life. God is the true director."),
        )
    ),
)

val journalPrompts = listOf(
    "What did you notice during your practice today?",
    "Where in your body do you feel most still?",
    "What question is living in you right now?",
    "Describe a moment of silence you experienced recently.",
    "What are you holding onto that you could release?",
    "What does the word 'surrender' mean to you today?",
    "Write about something you observed without reacting.",
    "What is the smallest thing that brought you peace today?",
)
