package com.alrawi.entheos.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userProfilePrefs: DataStore<Preferences> by preferencesDataStore(
    name = "user_profile"
)

/**
 * Persists user profile data via DataStore.
 *
 * Stores display name, first-launch timestamp (for "Member since"),
 * and a placeholder for a future profile photo URI.
 */
@Singleton
class UserProfileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_MEMBER_SINCE = longPreferencesKey("member_since")
        private val KEY_PHOTO_URI = stringPreferencesKey("photo_uri")
    }

    /** Emits the current user profile whenever it changes. */
    val userProfile: Flow<UserProfile> = context.userProfilePrefs.data.map { prefs ->
        UserProfile(
            displayName = prefs[KEY_DISPLAY_NAME] ?: "Seeker",
            memberSince = prefs[KEY_MEMBER_SINCE] ?: System.currentTimeMillis(),
            photoUri = prefs[KEY_PHOTO_URI],
        )
    }

    /** Set the display name. */
    suspend fun saveDisplayName(name: String) {
        context.userProfilePrefs.edit { it[KEY_DISPLAY_NAME] = name }
    }

    /** Record first launch timestamp if not already set. */
    suspend fun ensureMemberSince() {
        context.userProfilePrefs.edit { prefs ->
            if (prefs[KEY_MEMBER_SINCE] == null) {
                prefs[KEY_MEMBER_SINCE] = System.currentTimeMillis()
            }
        }
    }

    /** Placeholder — will be used when Google Sign-In is wired up. */
    suspend fun savePhotoUri(uri: String?) {
        context.userProfilePrefs.edit {
            if (uri != null) it[KEY_PHOTO_URI] = uri
            else it.remove(KEY_PHOTO_URI)
        }
    }
}

/**
 * Snapshot of user profile data.
 */
data class UserProfile(
    val displayName: String = "Seeker",
    val memberSince: Long = System.currentTimeMillis(),
    val photoUri: String? = null,
)
