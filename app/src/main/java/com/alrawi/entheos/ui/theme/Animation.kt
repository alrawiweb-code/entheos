package com.alrawi.entheos.ui.theme

import androidx.compose.animation.core.CubicBezierEasing

/** The fundamental animation curve for all transitions. Breathe-like, never snappy. */
val EntheosCurve = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

// --- Duration Constants (ms) ---

/** Tab crossfade between screens */
const val CROSSFADE_DURATION = 280

/** Gold underline glide between tabs */
const val TAB_UNDERLINE_DURATION = 200

/** Chip border/fill transition */
const val CHIP_TRANSITION = 200

/** Stagger delay between list rows */
const val STAGGER_DELAY = 40L

/** Practice list fade out on tradition change */
const val LIST_FADE_OUT = 150

/** Practice list fade in on tradition change */
const val LIST_FADE_IN = 200

/** Session screen: previous screen fades to white */
const val SESSION_FADE_OUT = 300

/** Session screen: content fades in */
const val SESSION_FADE_IN = 400

/** Session: guiding sentence extra delay */
const val SESSION_SENTENCE_DELAY = 200L

/** Session begin: guidance dims */
const val SESSION_BEGIN_DIM = 150

/** Session begin: ring glow */
const val SESSION_BEGIN_GLOW = 500

/** Lineage: root node fade */
const val TREE_ROOT_FADE = 200

/** Lineage: branch line ink draw */
const val TREE_INK_DRAW = 300

/** Lineage: stagger between branch nodes */
const val TREE_NODE_STAGGER = 80L

/** Contrast: question fade in */
const val CONTRAST_QUESTION_FADE = 300

/** Contrast: gold rule extension */
const val CONTRAST_RULE_EXTEND = 250

/** Contrast: stagger between answer rows */
const val CONTRAST_ANSWER_STAGGER = 60L

/** Journal: input focus border warm */
const val JOURNAL_FOCUS_WARM = 150

/** Journal: save flash settle */
const val SAVE_SETTLE = 300

/** Lineage: node detail expansion */
const val TREE_NODE_EXPAND = 350

/** Lineage: detail content stagger delay */
const val TREE_DETAIL_STAGGER = 60L

/** Lineage: quote fade-in (slower, more reverent) */
const val TREE_QUOTE_FADE = 500

/** Lineage: node circle pulse duration */
const val TREE_NODE_PULSE = 2000

/** Lineage: node initial bloom (ignite) duration */
const val TREE_NODE_BLOOM = 600

/** Lineage: traveling light tip size */
const val TREE_PATH_GLOW_SIZE = 6f

// --- Timer Constants ---

/** Timer: inner ring full rotation period */
const val TIMER_ORBIT_PERIOD = 60_000

/** Timer: core glow inhale+exhale cycle duration */
const val TIMER_BREATH_PERIOD = 8_000

// --- Study Carousel Constants ---

/** Study: hero card moves to center */
const val STUDY_HERO_DURATION = 550

/** Study: yielding card moves aside */
const val STUDY_YIELD_DURATION = 450

/** Study: exiting card fades out */
const val STUDY_EXIT_DURATION = 400

/** Study: new card enters from edge */
const val STUDY_ENTER_DURATION = 450

/** Study: yield start delay */
const val STUDY_YIELD_DELAY = 120L

/** Study: exit start delay */
const val STUDY_EXIT_DELAY = 240L

/** Study: enter start delay */
const val STUDY_ENTER_DELAY = 180L

/** Study: debounce lock to prevent animation spam */
const val STUDY_LOCK_DURATION = 700L

/** Study: minimum drag distance (px) to commit a card navigation */
const val STUDY_DRAG_COMMIT_THRESHOLD = 80f

/** Study: minimum fling velocity (px/s) to commit a card navigation */
const val STUDY_DRAG_VELOCITY_THRESHOLD = 300f

/** Study: dot indicator morph animation duration */
const val STUDY_DOT_MORPH_DURATION = 250

/** Study: scale-down factor when center card is pressed */
const val STUDY_PRESS_SCALE = 0.97f

// --- Audio Control Constants ---

/** Audio: control row stagger delay after duration strip appears */
const val AUDIO_CONTROL_STAGGER = 200L

/** Audio: icon toggle transition duration */
const val AUDIO_TOGGLE_DURATION = 200

/** Sound picker: sheet entry animation */
const val PICKER_SHEET_ENTER = 350

/** Sound picker: item stagger delay */
const val PICKER_ITEM_STAGGER = 30L

/** Sound picker: selection highlight transition */
const val PICKER_SELECT_TRANSITION = 200

/** Sound picker: preview fade in */
const val PICKER_PREVIEW_FADE = 150
