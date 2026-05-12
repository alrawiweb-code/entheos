package com.alrawi.entheos.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.studyProgressPrefs: DataStore<Preferences> by preferencesDataStore(
    name = "study_progress"
)

/**
 * Persists completed lesson IDs via DataStore so that study progress
 * is remembered across app sessions.
 *
 * Each lesson is identified by its unique [StudyLesson.id] string
 * (e.g. "advaita_lesson_0"). When the user finishes all mind-cards
 * and taps "Continue Journey", the lesson ID is added to the set.
 */
@Singleton
class StudyProgressManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
    }

    /** Emits the current set of completed lesson IDs whenever it changes. */
    val completedLessonIds: Flow<Set<String>> = context.studyProgressPrefs.data.map { prefs ->
        prefs[KEY_COMPLETED_LESSONS] ?: emptySet()
    }

    /** Mark a lesson as completed. Idempotent — adding the same ID twice is harmless. */
    suspend fun markLessonCompleted(lessonId: String) {
        context.studyProgressPrefs.edit { prefs ->
            val current = prefs[KEY_COMPLETED_LESSONS] ?: emptySet()
            prefs[KEY_COMPLETED_LESSONS] = current + lessonId
        }
    }

    /**
     * Calculate completion progress (0f..1f) for a given course
     * based on the set of completed lesson IDs.
     */
    fun calculateProgress(course: StudyCourse, completedIds: Set<String>): Float {
        val totalLessons = course.modules.sumOf { it.lessons.size }
        if (totalLessons == 0) return 0f
        val completedCount = course.modules.sumOf { module ->
            module.lessons.count { lesson -> lesson.id in completedIds }
        }
        return (completedCount.toFloat() / totalLessons.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Calculate completion progress (0f..1f) for a single module
     * based on the set of completed lesson IDs.
     */
    fun calculateModuleProgress(module: StudyModule, completedIds: Set<String>): Float {
        if (module.lessons.isEmpty()) return 0f
        val completedCount = module.lessons.count { it.id in completedIds }
        return (completedCount.toFloat() / module.lessons.size.toFloat()).coerceIn(0f, 1f)
    }
}
