package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pulseWireDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pulsewire_preferences"
)

data class PersistedState(
  val likedIds: Set<String>,
  val savedIds: Set<String>,
  val offlineIds: Set<String>,
  val readIds: Set<String>,
  val followedBeats: Set<String>,
  val breakingAlerts: Boolean,
  val dailyBrief: Boolean,
  val audioAutoPlay: Boolean,
  val profileName: String,
  val profileHandle: String,
  val profileCity: String,
  val isSignedOut: Boolean,
)

class PulseWirePreferencesRepository(private val context: Context) {

  private object Keys {
    val LIKED_IDS = stringSetPreferencesKey("liked_ids")
    val SAVED_IDS = stringSetPreferencesKey("saved_ids")
    val OFFLINE_IDS = stringSetPreferencesKey("offline_ids")
    val READ_IDS = stringSetPreferencesKey("read_ids")
    val FOLLOWED_BEATS = stringSetPreferencesKey("followed_beats")
    val INITIALIZED_SAVED = booleanPreferencesKey("initialized_saved")
    val BREAKING_ALERTS = booleanPreferencesKey("breaking_alerts")
    val DAILY_BRIEF = booleanPreferencesKey("daily_brief")
    val AUDIO_AUTO_PLAY = booleanPreferencesKey("audio_auto_play")
    val PROFILE_NAME = stringPreferencesKey("profile_name")
    val PROFILE_HANDLE = stringPreferencesKey("profile_handle")
    val PROFILE_CITY = stringPreferencesKey("profile_city")
    val SIGNED_OUT = booleanPreferencesKey("signed_out")
  }

  val stateFlow: Flow<PersistedState> = context.pulseWireDataStore.data.map { prefs ->
    val initialized = prefs[Keys.INITIALIZED_SAVED] ?: false
    PersistedState(
      likedIds = prefs[Keys.LIKED_IDS] ?: emptySet(),
      savedIds = if (initialized) {
        prefs[Keys.SAVED_IDS] ?: emptySet()
      } else {
        emptySet()
      },
      offlineIds = if (initialized) {
        prefs[Keys.OFFLINE_IDS] ?: emptySet()
      } else {
        emptySet()
      },
      readIds = prefs[Keys.READ_IDS] ?: emptySet(),
      followedBeats = prefs[Keys.FOLLOWED_BEATS] ?: PulseWireCatalog.defaultFollowedBeats,
      breakingAlerts = prefs[Keys.BREAKING_ALERTS] ?: true,
      dailyBrief = prefs[Keys.DAILY_BRIEF] ?: true,
      audioAutoPlay = prefs[Keys.AUDIO_AUTO_PLAY] ?: false,
      profileName = prefs[Keys.PROFILE_NAME] ?: "Maya Lin",
      profileHandle = prefs[Keys.PROFILE_HANDLE] ?: "@mayalin",
      profileCity = prefs[Keys.PROFILE_CITY] ?: "San Francisco",
      isSignedOut = prefs[Keys.SIGNED_OUT] ?: false,
    )
  }

  suspend fun toggleLike(articleId: String) {
    context.pulseWireDataStore.edit { prefs ->
      val current = prefs[Keys.LIKED_IDS] ?: emptySet()
      prefs[Keys.LIKED_IDS] = if (articleId in current) current - articleId else current + articleId
    }
  }

  suspend fun toggleSave(articleId: String) {
    context.pulseWireDataStore.edit { prefs ->
      val initialized = prefs[Keys.INITIALIZED_SAVED] ?: false
      val current = if (initialized) {
        prefs[Keys.SAVED_IDS] ?: emptySet()
      } else {
        emptySet()
      }
      val offline = if (initialized) {
        prefs[Keys.OFFLINE_IDS] ?: emptySet()
      } else {
        emptySet()
      }
      prefs[Keys.INITIALIZED_SAVED] = true
      if (articleId in current) {
        prefs[Keys.SAVED_IDS] = current - articleId
        prefs[Keys.OFFLINE_IDS] = offline - articleId
      } else {
        prefs[Keys.SAVED_IDS] = current + articleId
        prefs[Keys.OFFLINE_IDS] = offline
      }
    }
  }

  suspend fun syncAllSavedOffline() {
    context.pulseWireDataStore.edit { prefs ->
      val initialized = prefs[Keys.INITIALIZED_SAVED] ?: false
      val saved = if (initialized) {
        prefs[Keys.SAVED_IDS] ?: emptySet()
      } else {
        emptySet()
      }
      prefs[Keys.INITIALIZED_SAVED] = true
      prefs[Keys.SAVED_IDS] = saved
      prefs[Keys.OFFLINE_IDS] = saved
    }
  }

  suspend fun markRead(articleId: String) {
    context.pulseWireDataStore.edit { prefs ->
      val current = prefs[Keys.READ_IDS] ?: emptySet()
      if (articleId !in current) {
        prefs[Keys.READ_IDS] = current + articleId
      }
    }
  }

  suspend fun toggleBeat(beat: String) {
    context.pulseWireDataStore.edit { prefs ->
      val current = prefs[Keys.FOLLOWED_BEATS] ?: PulseWireCatalog.defaultFollowedBeats
      val next = if (beat in current) current - beat else current + beat
      prefs[Keys.FOLLOWED_BEATS] = next
    }
  }

  suspend fun setBreakingAlerts(enabled: Boolean) {
    context.pulseWireDataStore.edit { it[Keys.BREAKING_ALERTS] = enabled }
  }

  suspend fun setDailyBrief(enabled: Boolean) {
    context.pulseWireDataStore.edit { it[Keys.DAILY_BRIEF] = enabled }
  }

  suspend fun setAudioAutoPlay(enabled: Boolean) {
    context.pulseWireDataStore.edit { it[Keys.AUDIO_AUTO_PLAY] = enabled }
  }

  suspend fun updateProfile(name: String, handle: String, city: String) {
    context.pulseWireDataStore.edit { prefs ->
      val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }
      prefs[Keys.PROFILE_NAME] = name.trim().ifBlank { "Maya Lin" }
      prefs[Keys.PROFILE_HANDLE] = cleanHandle.ifBlank { "@mayalin" }
      prefs[Keys.PROFILE_CITY] = city.trim().ifBlank { "San Francisco" }
    }
  }

  suspend fun setSignedOut(signedOut: Boolean) {
    context.pulseWireDataStore.edit { it[Keys.SIGNED_OUT] = signedOut }
  }
}
