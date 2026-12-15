package com.example.data

import androidx.compose.runtime.Immutable

enum class NewsTopic(val label: String) {
  ALL("All"),
  WORLD("World"),
  TECH_AI("Tech & AI"),
  MARKETS("Markets"),
  CLIMATE("Climate"),
  CULTURE("Culture"),
}

enum class FeedSourceStatus {
  LOADING,
  LIVE,
  CACHED_OFFLINE,
  ERROR_FALLBACK,
}

@Immutable
data class NewsArticle(
  val id: String,
  val feedHeadlineLines: List<String>,
  val shortTitle: String,
  val fullTitle: String,
  val badgeLabel: String,
  val topic: NewsTopic,
  val summary: String,
  val authorName: String,
  val authorInitials: String,
  val authorRole: String,
  val publishedAgo: String,
  val readMinutes: Int,
  val savedAtLabel: String,
  val imageUrl: String,
  val imageCaption: String,
  val aspectHintTall: Boolean,
  val takeaways: List<String>,
  val paragraphs: List<String>,
  val quoteText: String,
  val quoteAttribution: String,
  val relatedIds: List<String>,
  val audioDurationSeconds: Int,
  val audioEpisodeLabel: String,
  val audioScript: String,
  val isDeepDive: Boolean = false,
  val sizeMb: Int = 4,
  val sourceName: String = "PulseWire Desk",
  val sourceUrl: String? = null,
  val publishedEpochMillis: Long = 0L,
  val isLive: Boolean = false,
)

@Immutable
data class UserProfile(
  val name: String = "Maya Lin",
  val handle: String = "@mayalin",
  val city: String = "San Francisco",
  val email: String = "maya.lin@pulsewire.press",
  val planLabel: String = "Pro Brief",
  val planRenewal: String = "PulseWire Pro • Renews Jan 14",
  val avatarUrl: String = PulseWireImages.PROFILE_AVATAR,
  val baseReadCount: Int = 142,
  val streakDays: Int = 12,
)

@Immutable
data class AudioPlayerState(
  val currentArticleId: String = "morning-brief",
  val isPlaying: Boolean = false,
  val positionSeconds: Int = 78,
  val durationSeconds: Int = 300,
  val speed: Float = 1.0f,
  val isTtsReady: Boolean = false,
)

enum class SavedFilter(val label: String) {
  ALL("All"),
  OFFLINE("Offline Ready"),
  TECH_AI("Tech & AI"),
  MARKETS("Markets"),
  CLIMATE("Climate"),
  WORLD("World"),
  CULTURE("Culture"),
}
