package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioBriefingEngine
import com.example.data.AudioPlayerState
import com.example.data.FeedSourceStatus
import com.example.data.LiveNewsRepository
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.data.PersistedState
import com.example.data.PulseWireCatalog
import com.example.data.PulseWirePreferencesRepository
import com.example.data.SavedFilter
import com.example.data.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class PulseWireUiState(
  val articles: List<NewsArticle> = emptyList(),
  val savedArticlesPool: List<NewsArticle> = emptyList(),
  val remoteSearchResults: List<NewsArticle> = emptyList(),
  val searchQuery: String = "",
  val selectedFeedTopic: NewsTopic = NewsTopic.ALL,
  val selectedDiscoverTopic: NewsTopic = NewsTopic.ALL,
  val deepDivesOnly: Boolean = false,
  val selectedSavedFilter: SavedFilter = SavedFilter.ALL,
  val likedIds: Set<String> = emptySet(),
  val savedIds: Set<String> = emptySet(),
  val offlineIds: Set<String> = emptySet(),
  val readIds: Set<String> = emptySet(),
  val followedBeats: Set<String> = PulseWireCatalog.defaultFollowedBeats,
  val breakingAlerts: Boolean = true,
  val dailyBrief: Boolean = true,
  val audioAutoPlay: Boolean = false,
  val userProfile: UserProfile = UserProfile(),
  val isSignedOut: Boolean = false,
  val isSyncingOffline: Boolean = false,
  val isRefreshingNews: Boolean = true,
  val isSearchingRemote: Boolean = false,
  val feedSourceStatus: FeedSourceStatus = FeedSourceStatus.LOADING,
  val lastUpdatedMillis: Long = 0L,
  val playingArticleId: String? = null,
) {
  val filteredFeedArticles: List<NewsArticle>
    get() = if (selectedFeedTopic == NewsTopic.ALL) {
      articles
    } else {
      articles.filter { it.topic == selectedFeedTopic }
    }

  val filteredDiscoverArticles: List<NewsArticle>
    get() {
      val q = searchQuery.trim().lowercase()
      val basePool = if (q.length >= 2 && remoteSearchResults.isNotEmpty()) {
        (articles + remoteSearchResults).distinctBy { it.id }
      } else {
        articles
      }
      return basePool.filter { article ->
        val matchesTopic = selectedDiscoverTopic == NewsTopic.ALL || article.topic == selectedDiscoverTopic
        val matchesDeepDive = !deepDivesOnly || article.isDeepDive
        val matchesQuery = q.isEmpty() ||
          article.fullTitle.lowercase().contains(q) ||
          article.shortTitle.lowercase().contains(q) ||
          article.summary.lowercase().contains(q) ||
          article.authorName.lowercase().contains(q) ||
          article.sourceName.lowercase().contains(q) ||
          article.topic.label.lowercase().contains(q)
        matchesTopic && matchesDeepDive && matchesQuery
      }
    }

  val savedArticles: List<NewsArticle>
    get() = (savedArticlesPool + articles + remoteSearchResults)
      .distinctBy { it.id }
      .filter { it.isLive && it.id in savedIds }

  val filteredSavedArticles: List<NewsArticle>
    get() = savedArticles.filter { article ->
      when (selectedSavedFilter) {
        SavedFilter.ALL -> true
        SavedFilter.OFFLINE -> article.id in offlineIds
        SavedFilter.TECH_AI -> article.topic == NewsTopic.TECH_AI
        SavedFilter.MARKETS -> article.topic == NewsTopic.MARKETS
        SavedFilter.CLIMATE -> article.topic == NewsTopic.CLIMATE
        SavedFilter.WORLD -> article.topic == NewsTopic.WORLD
        SavedFilter.CULTURE -> article.topic == NewsTopic.CULTURE
      }
    }

  val cachedSizeMb: Int
    get() = savedArticles.filter { it.id in offlineIds }.sumOf { it.sizeMb } +
      (savedArticles.count { it.id in offlineIds } * 6)

  val totalReadCount: Int
    get() = userProfile.baseReadCount + readIds.size
}

class PulseWireViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = PulseWirePreferencesRepository(application.applicationContext)
  private val liveNewsRepository = LiveNewsRepository(application.applicationContext)
  private val audioEngine = AudioBriefingEngine(application.applicationContext, viewModelScope)

  val audioState: StateFlow<AudioPlayerState> = audioEngine.state

  private val liveArticles = MutableStateFlow<List<NewsArticle>>(emptyList())
  private val savedArticlesPool = MutableStateFlow<List<NewsArticle>>(emptyList())
  private val remoteSearchResults = MutableStateFlow<List<NewsArticle>>(emptyList())
  private val searchQuery = MutableStateFlow("")
  private val selectedFeedTopic = MutableStateFlow(NewsTopic.ALL)
  private val selectedDiscoverTopic = MutableStateFlow(NewsTopic.ALL)
  private val deepDivesOnly = MutableStateFlow(false)
  private val selectedSavedFilter = MutableStateFlow(SavedFilter.ALL)
  private val isSyncingOffline = MutableStateFlow(false)
  private val isRefreshingNews = MutableStateFlow(true)
  private val isSearchingRemote = MutableStateFlow(false)
  private val feedSourceStatus = MutableStateFlow(FeedSourceStatus.LOADING)
  private val lastUpdatedMillis = MutableStateFlow(0L)

  private var searchJob: Job? = null
  private var refreshJob: Job? = null

  private data class EphemeralFilterState(
    val searchQuery: String,
    val selectedFeedTopic: NewsTopic,
    val selectedDiscoverTopic: NewsTopic,
    val deepDivesOnly: Boolean,
    val selectedSavedFilter: SavedFilter,
    val isSyncingOffline: Boolean,
  )

  private data class LiveNewsState(
    val articles: List<NewsArticle>,
    val savedPool: List<NewsArticle>,
    val remoteSearchResults: List<NewsArticle>,
    val isRefreshing: Boolean,
    val isSearchingRemote: Boolean,
    val sourceStatus: FeedSourceStatus,
    val lastUpdatedMillis: Long,
  )

  private val ephemeralFlow = combine(
    combine(searchQuery, selectedFeedTopic, selectedDiscoverTopic) { query, feedTopic, discoverTopic ->
      Triple(query, feedTopic, discoverTopic)
    },
    combine(deepDivesOnly, selectedSavedFilter, isSyncingOffline) { deepDives, savedFilter, syncing ->
      Triple(deepDives, savedFilter, syncing)
    },
  ) { (query, feedTopic, discoverTopic), (deepDives, savedFilter, syncing) ->
    EphemeralFilterState(
      searchQuery = query,
      selectedFeedTopic = feedTopic,
      selectedDiscoverTopic = discoverTopic,
      deepDivesOnly = deepDives,
      selectedSavedFilter = savedFilter,
      isSyncingOffline = syncing,
    )
  }

  private val liveNewsFlow = combine(
    liveArticles,
    savedArticlesPool,
    remoteSearchResults,
    isRefreshingNews,
    isSearchingRemote,
    feedSourceStatus,
    lastUpdatedMillis,
  ) { arr ->
    @Suppress("UNCHECKED_CAST")
    LiveNewsState(
      articles = arr[0] as List<NewsArticle>,
      savedPool = arr[1] as List<NewsArticle>,
      remoteSearchResults = arr[2] as List<NewsArticle>,
      isRefreshing = arr[3] as Boolean,
      isSearchingRemote = arr[4] as Boolean,
      sourceStatus = arr[5] as FeedSourceStatus,
      lastUpdatedMillis = arr[6] as Long,
    )
  }

  private val playingArticleIdFlow = audioEngine.state
    .map { if (it.isPlaying) it.currentArticleId else null }
    .distinctUntilChanged()

  val uiState: StateFlow<PulseWireUiState> = combine(
    repository.stateFlow,
    ephemeralFlow,
    liveNewsFlow,
    playingArticleIdFlow,
  ) { persisted: PersistedState, filters: EphemeralFilterState, live: LiveNewsState, playingId: String? ->
    PulseWireUiState(
      articles = live.articles,
      savedArticlesPool = live.savedPool,
      remoteSearchResults = live.remoteSearchResults,
      searchQuery = filters.searchQuery,
      selectedFeedTopic = filters.selectedFeedTopic,
      selectedDiscoverTopic = filters.selectedDiscoverTopic,
      deepDivesOnly = filters.deepDivesOnly,
      selectedSavedFilter = filters.selectedSavedFilter,
      likedIds = persisted.likedIds,
      savedIds = persisted.savedIds,
      offlineIds = persisted.offlineIds,
      readIds = persisted.readIds,
      followedBeats = persisted.followedBeats,
      breakingAlerts = persisted.breakingAlerts,
      dailyBrief = persisted.dailyBrief,
      audioAutoPlay = persisted.audioAutoPlay,
      userProfile = UserProfile(
        name = persisted.profileName,
        handle = persisted.profileHandle,
        city = persisted.profileCity,
      ),
      isSignedOut = persisted.isSignedOut,
      isSyncingOffline = filters.isSyncingOffline,
      isRefreshingNews = live.isRefreshing,
      isSearchingRemote = live.isSearchingRemote,
      feedSourceStatus = live.sourceStatus,
      lastUpdatedMillis = live.lastUpdatedMillis,
      playingArticleId = playingId,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = PulseWireUiState(),
  )

  init {
    viewModelScope.launch {
      val cachedFeed = liveNewsRepository.loadCachedArticles()
      val persistedSaved = liveNewsRepository.loadSavedPool()
      savedArticlesPool.value = persistedSaved

      if (cachedFeed.isNotEmpty()) {
        liveArticles.value = cachedFeed
        PulseWireCatalog.updateDynamicArticles((cachedFeed + persistedSaved).distinctBy { it.id })
        feedSourceStatus.value = FeedSourceStatus.CACHED_OFFLINE
      } else {
        PulseWireCatalog.updateDynamicArticles(persistedSaved)
      }
      refreshLiveNews()
    }
  }

  fun refreshLiveNews() {
    refreshJob?.cancel()
    refreshJob = viewModelScope.launch {
      isRefreshingNews.value = true
      if (liveArticles.value.isEmpty()) {
        feedSourceStatus.value = FeedSourceStatus.LOADING
      }
      liveNewsRepository.streamLiveNews().collect { batch ->
        if (batch.articles.isNotEmpty()) {
          liveArticles.value = batch.articles
          PulseWireCatalog.updateDynamicArticles(
            (batch.articles + savedArticlesPool.value + remoteSearchResults.value).distinctBy { it.id }
          )
        }
        feedSourceStatus.value = when {
          batch.isFromLiveNetwork -> FeedSourceStatus.LIVE
          batch.articles.isNotEmpty() -> FeedSourceStatus.CACHED_OFFLINE
          else -> FeedSourceStatus.ERROR_FALLBACK
        }
        if (batch.lastUpdatedMillis > 0L) {
          lastUpdatedMillis.value = batch.lastUpdatedMillis
        }
        if (batch.isFinal) {
          isRefreshingNews.value = false
        }
      }
    }
  }

  fun selectFeedTopic(topic: NewsTopic) {
    selectedFeedTopic.value = topic
  }

  fun setSearchQuery(query: String) {
    searchQuery.value = query
    searchJob?.cancel()
    val trimmed = query.trim()
    if (trimmed.length < 2) {
      remoteSearchResults.value = emptyList()
      isSearchingRemote.value = false
      return
    }
    searchJob = viewModelScope.launch {
      delay(250)
      isSearchingRemote.value = true
      val hits = liveNewsRepository.searchLiveNews(trimmed)
      remoteSearchResults.value = hits
      PulseWireCatalog.updateDynamicArticles(
        (liveArticles.value + savedArticlesPool.value + hits).distinctBy { it.id }
      )
      isSearchingRemote.value = false
    }
  }

  fun selectDiscoverTopic(topic: NewsTopic) {
    selectedDiscoverTopic.value = topic
    deepDivesOnly.value = false
  }

  fun toggleDeepDivesFilter() {
    deepDivesOnly.update { !it }
    if (deepDivesOnly.value) {
      selectedDiscoverTopic.value = NewsTopic.ALL
    }
  }

  fun resetDiscoverFilters() {
    searchQuery.value = ""
    remoteSearchResults.value = emptyList()
    isSearchingRemote.value = false
    selectedDiscoverTopic.value = NewsTopic.ALL
    deepDivesOnly.value = false
  }

  fun selectSavedFilter(filter: SavedFilter) {
    selectedSavedFilter.value = filter
  }

  fun toggleLike(articleId: String) {
    viewModelScope.launch { repository.toggleLike(articleId) }
  }

  fun toggleSave(articleId: String) {
    viewModelScope.launch {
      repository.toggleSave(articleId)
      val savedIds = repository.stateFlow.first().savedIds
      val allKnown = (liveArticles.value + savedArticlesPool.value + remoteSearchResults.value)
        .distinctBy { it.id }
      val nextSavedPool = allKnown.filter { it.isLive && it.id in savedIds }
      savedArticlesPool.value = nextSavedPool
      liveNewsRepository.persistSavedPool(nextSavedPool)
    }
  }

  fun syncSavedOffline() {
    if (isSyncingOffline.value) return
    viewModelScope.launch {
      isSyncingOffline.value = true
      repository.syncAllSavedOffline()
      val savedIds = repository.stateFlow.first().savedIds
      val savedArticles = (savedArticlesPool.value + liveArticles.value + remoteSearchResults.value)
        .distinctBy { it.id }
        .filter { it.isLive && it.id in savedIds }
      savedArticlesPool.value = savedArticles
      liveNewsRepository.persistSavedPool(savedArticles)
      liveNewsRepository.prefetchImagesForOffline(savedArticles)
      isSyncingOffline.value = false
    }
  }

  fun markArticleRead(articleId: String) {
    viewModelScope.launch { repository.markRead(articleId) }
  }

  fun toggleBeat(beat: String) {
    viewModelScope.launch { repository.toggleBeat(beat) }
  }

  fun setBreakingAlerts(enabled: Boolean) {
    viewModelScope.launch { repository.setBreakingAlerts(enabled) }
  }

  fun setDailyBrief(enabled: Boolean) {
    viewModelScope.launch { repository.setDailyBrief(enabled) }
  }

  fun setAudioAutoPlay(enabled: Boolean) {
    viewModelScope.launch { repository.setAudioAutoPlay(enabled) }
  }

  fun updateProfile(name: String, handle: String, city: String) {
    viewModelScope.launch { repository.updateProfile(name, handle, city) }
  }

  fun setSignedOut(signedOut: Boolean) {
    viewModelScope.launch { repository.setSignedOut(signedOut) }
  }

  fun openAudioBriefing(articleId: String, autoPlay: Boolean = false) {
    audioEngine.selectTrack(articleId, autoPlay)
  }

  fun togglePlayPauseForArticle(articleId: String) {
    if (audioEngine.state.value.currentArticleId != articleId) {
      audioEngine.selectTrack(articleId, autoPlay = true)
    } else {
      audioEngine.togglePlayPause()
    }
  }

  fun togglePlayPause() {
    audioEngine.togglePlayPause()
  }

  fun seekAudioTo(seconds: Int) {
    audioEngine.seekTo(seconds)
  }

  fun skipAudioBy(deltaSeconds: Int) {
    audioEngine.skipBy(deltaSeconds)
  }

  fun cyclePlaybackSpeed() {
    audioEngine.cycleSpeed()
  }

  override fun onCleared() {
    audioEngine.release()
    super.onCleared()
  }
}
