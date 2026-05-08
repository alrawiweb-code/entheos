package com.alrawi.entheos.data

data class LineageTree(
    val traditionId: String,
    val traditionName: String,
    val era: String,
    val nodes: List<LineageNode>,
)

data class LineageNode(
    val name: String,
    val era: String = "",
    val location: String = "",
    val description: String = "",
    val coreTeaching: String = "",
    val quote: String = "",
    val isRoot: Boolean = false,
    val children: List<LineageNode> = emptyList(),
)

val lineageTrees = listOf(
    LineageTree(
        traditionId = "advaita",
        traditionName = "Advaita Vedanta",
        era = "8TH CENTURY CE",
        nodes = listOf(
            LineageNode(
                name = "Gaudapada",
                era = "6th c.",
                location = "India",
                description = "The grand-guru of Adi Shankara, whose Mandukya Karika laid the philosophical groundwork for Advaita by analyzing the states of waking, dream, and deep sleep.",
                coreTeaching = "Ajativada — Non-origination",
                quote = "\"There is no dissolution, no creation, none in bondage, none seeking or aspiring for liberation — and none liberated. This is the absolute truth.\"",
                children = listOf(
                    LineageNode(
                        name = "Adi Shankara",
                        era = "8th c.",
                        location = "Kaladi, Kerala",
                        description = "The towering philosopher who consolidated Advaita Vedanta, composed definitive commentaries on the Upanishads, Brahma Sutras, and Bhagavad Gita, and established four monastic seats across India before the age of thirty-two.",
                        coreTeaching = "Brahman alone is real; the world is appearance",
                        quote = "\"Brahma satyam jagan mithya, jivo brahmaiva naparah — Brahman is the only truth, the world is illusion, and there is ultimately no difference between Brahman and the individual self.\"",
                        children = listOf(
                            LineageNode(
                                name = "Suresvara",
                                era = "8th c.",
                                location = "Sringeri, Karnataka",
                                description = "Originally a Mimamsa scholar named Mandana Mishra, he was defeated in debate by Shankara and became his foremost disciple, heading the Sringeri Matha and composing the Naishkarmya Siddhi.",
                                coreTeaching = "Knowledge alone liberates",
                                quote = "\"Action cannot destroy ignorance, for it is not opposed to ignorance. Knowledge alone destroys ignorance, as light destroys darkness.\"",
                            ),
                            LineageNode(
                                name = "Ramana Maharshi",
                                era = "20th c.",
                                location = "Tiruvannamalai, India",
                                description = "The sage of Arunachala who attained Self-realization at age sixteen through a spontaneous death experience. He taught primarily through silence and the direct method of Self-inquiry.",
                                coreTeaching = "Self-Inquiry (Atma Vichara)",
                                quote = "\"Your own Self-realization is the greatest service you can render the world.\"",
                                children = listOf(
                                    LineageNode(
                                        name = "Nisargadatta Maharaj",
                                        era = "20th c.",
                                        location = "Mumbai, India",
                                        description = "A householder-sage who ran a small shop of bidis while teaching the direct path from a tiny loft in Mumbai. His dialogues, published as 'I Am That,' became a cornerstone of modern Advaita.",
                                        coreTeaching = "Abidance in 'I Am'",
                                        quote = "\"Wisdom tells me I am nothing. Love tells me I am everything. Between the two, my life flows.\"",
                                    ),
                                )),
                        )),
                )),
        )
    ),
    LineageTree(
        traditionId = "vipassana",
        traditionName = "Vipassanā",
        era = "6TH CENTURY BCE",
        nodes = listOf(
            LineageNode(
                name = "Siddhārtha Gautama",
                era = "6th c. BCE",
                location = "Bodh Gaya, India",
                description = "The historical Buddha who, after six years of ascetic practice, attained complete awakening under the Bodhi tree. He spent the remaining forty-five years teaching the path of liberation through direct insight into the nature of suffering.",
                coreTeaching = "The Four Noble Truths",
                quote = "\"In the end, only three things matter: how much you loved, how gently you lived, and how gracefully you let go of things not meant for you.\"",
                children = listOf(
                    LineageNode(
                        name = "Ledi Sayadaw",
                        era = "19th c.",
                        location = "Monywa, Burma",
                        description = "A towering Burmese monk-scholar who democratized vipassana by making it accessible to laypeople for the first time, breaking centuries of monastic exclusivity. His writings on Abhidhamma remain definitive.",
                        coreTeaching = "Abhidhamma-based insight practice",
                        quote = "\"The entire teaching of the Buddha can be summed up in one word: awareness.\"",
                        children = listOf(
                            LineageNode(
                                name = "Mahasi Sayadaw",
                                era = "20th c.",
                                location = "Rangoon, Burma",
                                description = "The architect of the noting technique, he systematized vipassana into a structured retreat format that spread across Southeast Asia and eventually the West. His Sasana Yeiktha meditation center trained thousands.",
                                coreTeaching = "Noting method of mindfulness",
                                quote = "\"If you can be mindful of each moment of seeing, hearing, touching, and knowing, you will come to realize the true nature of these phenomena.\"",
                            ),
                            LineageNode(
                                name = "S.N. Goenka",
                                era = "20th c.",
                                location = "Igatpuri, India",
                                description = "A Burmese-Indian industrialist who left business to teach body-scanning vipassana worldwide. His free ten-day retreats, offered in over 300 centers globally, made vipassana the most widely practiced insight tradition in the modern world.",
                                coreTeaching = "Body scanning with equanimity",
                                quote = "\"The habit pattern of the mind is to find something to cling to, something to push away. Observe this process and you are free.\"",
                            ),
                        )),
                )),
        )
    ),
    LineageTree(
        traditionId = "sufism",
        traditionName = "Sufism",
        era = "8TH CENTURY CE",
        nodes = listOf(
            LineageNode(
                name = "Rabia al-Adawiyya",
                era = "8th c.",
                location = "Basra, Iraq",
                description = "A formerly enslaved woman who became the first great Sufi mystic to articulate divine love as the sole motivation for worship — neither for fear of hell nor hope of paradise, but for love alone.",
                coreTeaching = "Selfless divine love",
                quote = "\"O God, if I worship You for fear of Hell, burn me in Hell. If I worship You in hope of Paradise, exclude me from Paradise. But if I worship You for Your own sake, grudge me not Your everlasting beauty.\"",
                children = listOf(
                    LineageNode(
                        name = "Al-Ghazali",
                        era = "11th c.",
                        location = "Tus, Persia",
                        description = "The great theologian who, at the height of his academic career, suffered a spiritual crisis, abandoned his prestigious post, and wandered as a Sufi for ten years. His 'Ihya Ulum al-Din' reconciled orthodox Islam with mystical experience.",
                        coreTeaching = "Revival of the heart sciences",
                        quote = "\"Knowledge without action is vanity, and action without knowledge is insanity.\"",
                        children = listOf(
                            LineageNode(
                                name = "Rumi",
                                era = "13th c.",
                                location = "Konya, Turkey",
                                description = "The ecstatic poet whose encounter with the wandering dervish Shams of Tabriz transformed him from a sober scholar into the greatest mystical poet in any language. His Masnavi is called 'the Quran in Persian.'",
                                coreTeaching = "Annihilation in divine love (Fana)",
                                quote = "\"Out beyond ideas of wrongdoing and rightdoing, there is a field. I'll meet you there.\"",
                                children = listOf(
                                    LineageNode(
                                        name = "Hafiz",
                                        era = "14th c.",
                                        location = "Shiraz, Persia",
                                        description = "The lyric master of Shiraz whose ghazals celebrate wine, love, and the divine Beloved as one inseparable reality. His Divan is used to this day for bibliomancy throughout the Persian-speaking world.",
                                        coreTeaching = "Intoxication of the heart",
                                        quote = "\"I wish I could show you, when you are lonely or in darkness, the astonishing light of your own being.\"",
                                    ),
                                )),
                        )),
                )),
        )
    ),
    LineageTree(
        traditionId = "zen",
        traditionName = "Zen Buddhism",
        era = "6TH CENTURY CE",
        nodes = listOf(
            LineageNode(
                name = "Bodhidharma",
                era = "5th c.",
                location = "Shaolin, China",
                description = "The semi-legendary Indian monk who brought Chan Buddhism to China. He is said to have sat facing a wall for nine years in meditation at the Shaolin Temple, transmitting the dharma 'outside the scriptures.'",
                coreTeaching = "Direct pointing at the mind",
                quote = "\"Not thinking about anything is Zen. Once you know this, walking, sitting, or lying down, everything you do is Zen.\"",
                children = listOf(
                    LineageNode(
                        name = "Huineng",
                        era = "7th c.",
                        location = "Guangdong, China",
                        description = "The illiterate woodcutter who became the Sixth Patriarch of Zen. His Platform Sutra emphasized sudden awakening over gradual cultivation and established the Southern School as the dominant lineage of Chan.",
                        coreTeaching = "Sudden awakening (Dunwu)",
                        quote = "\"From the first, not a thing is — where then does the dust collect?\"",
                        children = listOf(
                            LineageNode(
                                name = "Dōgen",
                                era = "13th c.",
                                location = "Eiheiji, Japan",
                                description = "The founder of Sōtō Zen in Japan, who traveled to China and brought back the practice of shikantaza — 'just sitting.' His masterwork Shōbōgenzō is one of the most profound philosophical texts in any tradition.",
                                coreTeaching = "Shikantaza — practice is enlightenment",
                                quote = "\"To study the self is to forget the self. To forget the self is to be awakened by the ten thousand things.\"",
                                children = listOf(
                                    LineageNode(
                                        name = "Thich Nhat Hanh",
                                        era = "20th c.",
                                        location = "Plum Village, France",
                                        description = "The Vietnamese Zen master who was exiled for his peace activism during the Vietnam War. He developed the practice of Engaged Buddhism and taught mindfulness to millions through over one hundred books.",
                                        coreTeaching = "Engaged mindfulness",
                                        quote = "\"The miracle is not to walk on water. The miracle is to walk on the green earth, dwelling deeply in the present moment and feeling truly alive.\"",
                                    ),
                                )),
                        )),
                )),
        )
    ),
    LineageTree(
        traditionId = "contemplative",
        traditionName = "Christian Contemplative",
        era = "3RD CENTURY CE",
        nodes = listOf(
            LineageNode(
                name = "Desert Fathers",
                era = "3rd c.",
                location = "Egyptian Desert",
                description = "The early Christian monks who withdrew to the deserts of Egypt and Syria to practice radical poverty, silence, and ceaseless prayer. Their collected sayings, the Apophthegmata Patrum, form the seed of all Western contemplative tradition.",
                coreTeaching = "Hesychia — sacred stillness",
                quote = "\"Go, sit in your cell, and your cell will teach you everything.\"",
                children = listOf(
                    LineageNode(
                        name = "Meister Eckhart",
                        era = "13th c.",
                        location = "Cologne, Germany",
                        description = "The Dominican mystic whose radical sermons on detachment and the birth of God in the soul were condemned by the Church but profoundly influenced all subsequent Christian mysticism, as well as modern philosophers from Heidegger to Tolle.",
                        coreTeaching = "Gelassenheit — radical letting go",
                        quote = "\"The eye through which I see God is the same eye through which God sees me; my eye and God's eye are one eye, one seeing, one knowing, one love.\"",
                        children = listOf(
                            LineageNode(
                                name = "Thomas Merton",
                                era = "20th c.",
                                location = "Gethsemani, Kentucky",
                                description = "The Trappist monk whose autobiography 'The Seven Storey Mountain' sparked a monastic revival. He pioneered East-West contemplative dialogue, corresponding with D.T. Suzuki and the Dalai Lama.",
                                coreTeaching = "Contemplative dialogue across traditions",
                                quote = "\"In the last analysis, the individual person is responsible for living his own life and for 'finding himself.' If he persists in shifting his responsibility to somebody else, he fails to find out the meaning of his own existence.\"",
                                children = listOf(
                                    LineageNode(
                                        name = "Thomas Keating",
                                        era = "20th c.",
                                        location = "Snowmass, Colorado",
                                        description = "The Cistercian monk who, inspired by the appeal of Eastern meditation to Western seekers, developed Centering Prayer as a simple method of Christian contemplation accessible to all, restoring the contemplative dimension to ordinary parish life.",
                                        coreTeaching = "Centering Prayer",
                                        quote = "\"Silence is God's first language; everything else is a poor translation.\"",
                                    ),
                                )),
                        )),
                )),
        )
    ),
)
