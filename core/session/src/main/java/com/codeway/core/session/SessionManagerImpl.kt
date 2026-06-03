package com.codeway.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManagerImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val firebaseAuth: FirebaseAuth
) : SessionManager {

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    override val isLoggedIn: Boolean
        get() = _sessionState.value is SessionState.Authenticated

    init {
        observeFirebaseAuth()
    }

    private fun observeFirebaseAuth() {
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            _sessionState.value = if (user != null) {
                Timber.i("Session: User authenticated (${user.uid})")
                SessionState.Authenticated(
                    userId = user.uid,
                    displayName = user.displayName,
                    email = user.email,
                    photoUrl = user.photoUrl?.toString()
                )
            } else {
                Timber.i("Session: Unauthenticated")
                SessionState.Unauthenticated
            }
        }
    }

    override suspend fun getToken(): String? {
        return try {
            val user = firebaseAuth.currentUser ?: return null
            val result = com.google.android.gms.tasks.Tasks.await(
                user.getIdToken(false)
            )
            result.token
        } catch (e: Exception) {
            Timber.w(e, "Failed to get token")
            // Fallback to stored token
            null
        }
    }

    override suspend fun createSession(userId: String, token: String, refreshToken: String?) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_TOKEN] = token
            refreshToken?.let { prefs[KEY_REFRESH_TOKEN] = it }
        }
        Timber.i("Session: Created for user $userId")
    }

    override suspend fun clearSession() {
        firebaseAuth.signOut()
        dataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
        }
        Timber.i("Session: Cleared")
    }

    override val isFirstLaunch: Flow<Boolean>
        get() = dataStore.data.map { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] != true
        }

    override suspend fun completeOnboarding() {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    companion object {
        private val KEY_USER_ID = stringPreferencesKey("session_user_id")
        private val KEY_TOKEN = stringPreferencesKey("session_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("session_refresh_token")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}
