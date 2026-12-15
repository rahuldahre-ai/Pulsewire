package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AudioPlayerState
import com.example.data.NewsArticle
import com.example.ui.PulseWireViewModel
import com.example.ui.components.MainNavTab
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.PulseWireBottomNavBar
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.AudioBriefingScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedStoriesScreen
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseWireTheme
import kotlinx.coroutines.flow.StateFlow

object PulseWireRoutes {
  const val FEED = "feed"
  const val DISCOVER = "discover"
  const val PROFILE = "profile"
  const val SAVED_STORIES = "saved_stories"
  const val ARTICLE_READER = "article_reader/{articleId}"
  const val AUDIO_BRIEFING = "audio_briefing/{articleId}"

  fun articleReader(articleId: String) = "article_reader/$articleId"
  fun audioBriefing(articleId: String) = "audio_briefing/$articleId"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      PulseWireTheme {
        PulseWireApp()
      }
    }
  }
}

@Composable
fun PulseWireApp(
  viewModel: PulseWireViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val selectedTab = when (currentRoute) {
    PulseWireRoutes.FEED -> MainNavTab.FEED
    PulseWireRoutes.DISCOVER -> MainNavTab.DISCOVER
    PulseWireRoutes.PROFILE -> MainNavTab.PROFILE
    else -> null
  }

  val activeAudioArticle = remember(
    uiState.playingArticleId,
    uiState.articles,
    uiState.savedArticlesPool,
    uiState.remoteSearchResults,
  ) {
    val targetId = uiState.playingArticleId ?: return@remember null
    (uiState.articles + uiState.savedArticlesPool + uiState.remoteSearchResults)
      .firstOrNull { it.id == targetId }
  }

  val showMiniAudioBar = activeAudioArticle != null &&
    currentRoute in setOf(
      PulseWireRoutes.FEED,
      PulseWireRoutes.DISCOVER,
      PulseWireRoutes.PROFILE,
      PulseWireRoutes.SAVED_STORIES,
    )

  val navigateToTopTab: (String) -> Unit = remember(navController) {
    { route ->
      navController.navigate(route) {
        popUpTo(PulseWireRoutes.FEED) {
          saveState = true
        }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(PulseSurfaceContainerLowest)
  ) {
    NavHost(
      navController = navController,
      startDestination = PulseWireRoutes.FEED,
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(PulseWireRoutes.FEED) {
        FeedScreen(
          uiState = uiState,
          onSelectTopic = viewModel::selectFeedTopic,
          onSearchClick = { navigateToTopTab(PulseWireRoutes.DISCOVER) },
          onReadStory = { articleId ->
            navController.navigate(PulseWireRoutes.articleReader(articleId))
          },
          onListenStory = { articleId ->
            viewModel.openAudioBriefing(articleId, autoPlay = true)
            navController.navigate(PulseWireRoutes.audioBriefing(articleId))
          },
          onToggleLike = viewModel::toggleLike,
          onToggleSave = viewModel::toggleSave,
          onAutoPlayOnOpen = { articleId ->
            viewModel.openAudioBriefing(articleId, autoPlay = true)
          },
          onRefreshNews = viewModel::refreshLiveNews,
        )
      }

      composable(PulseWireRoutes.DISCOVER) {
        DiscoverScreen(
          uiState = uiState,
          onSearchQueryChange = viewModel::setSearchQuery,
          onSelectTopic = viewModel::selectDiscoverTopic,
          onToggleDeepDives = viewModel::toggleDeepDivesFilter,
          onResetFilters = viewModel::resetDiscoverFilters,
          onRefreshNews = viewModel::refreshLiveNews,
          onOpenArticle = { articleId ->
            navController.navigate(PulseWireRoutes.articleReader(articleId))
          },
          onOpenAudioBriefing = { articleId ->
            navController.navigate(PulseWireRoutes.audioBriefing(articleId))
          },
          onToggleLike = viewModel::toggleLike,
          onToggleSave = viewModel::toggleSave,
        )
      }

      composable(PulseWireRoutes.PROFILE) {
        ProfileScreen(
          uiState = uiState,
          onSearchClick = { navigateToTopTab(PulseWireRoutes.DISCOVER) },
          onOpenSavedStories = {
            navController.navigate(PulseWireRoutes.SAVED_STORIES)
          },
          onToggleBeat = viewModel::toggleBeat,
          onToggleBreakingAlerts = viewModel::setBreakingAlerts,
          onToggleDailyBrief = viewModel::setDailyBrief,
          onToggleAudioAutoPlay = viewModel::setAudioAutoPlay,
          onUpdateProfile = viewModel::updateProfile,
          onSignOut = { viewModel.setSignedOut(true) },
          onSignBackIn = { viewModel.setSignedOut(false) },
        )
      }

      composable(PulseWireRoutes.SAVED_STORIES) {
        SavedStoriesScreen(
          uiState = uiState,
          onBackClick = { navController.popBackStack() },
          onSyncNow = viewModel::syncSavedOffline,
          onSelectFilter = viewModel::selectSavedFilter,
          onOpenArticle = { articleId ->
            navController.navigate(PulseWireRoutes.articleReader(articleId))
          },
          onToggleSave = viewModel::toggleSave,
        )
      }

      composable(
        route = PulseWireRoutes.ARTICLE_READER,
        arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
      ) { entry ->
        val articleId = entry.arguments?.getString("articleId").orEmpty()
        ArticleReaderScreen(
          articleId = articleId,
          uiState = uiState,
          audioStateFlow = viewModel.audioState,
          onBackClick = { navController.popBackStack() },
          onToggleSave = viewModel::toggleSave,
          onTogglePlayInlineAudio = viewModel::togglePlayPauseForArticle,
          onOpenFullAudioPlayer = { id ->
            navController.navigate(PulseWireRoutes.audioBriefing(id))
          },
          onOpenRelatedArticle = { relatedId ->
            navController.navigate(PulseWireRoutes.articleReader(relatedId))
          },
          onDiscoverMoreClick = { navigateToTopTab(PulseWireRoutes.DISCOVER) },
          onMarkRead = viewModel::markArticleRead,
        )
      }

      composable(
        route = PulseWireRoutes.AUDIO_BRIEFING,
        arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
      ) { entry ->
        val articleId = entry.arguments?.getString("articleId").orEmpty()
        AudioBriefingScreen(
          initialArticleId = articleId,
          uiState = uiState,
          audioStateFlow = viewModel.audioState,
          onSelectTrack = viewModel::openAudioBriefing,
          onTogglePlayPause = viewModel::togglePlayPause,
          onSeekTo = viewModel::seekAudioTo,
          onSkipBy = viewModel::skipAudioBy,
          onCycleSpeed = viewModel::cyclePlaybackSpeed,
          onReadTranscript = { id ->
            navController.navigate(PulseWireRoutes.articleReader(id))
          },
          onBackClick = { navController.popBackStack() },
        )
      }
    }

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AnimatedVisibility(
        visible = showMiniAudioBar,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
      ) {
        activeAudioArticle?.let { playingArticle ->
          MiniAudioBarHost(
            article = playingArticle,
            audioStateFlow = viewModel.audioState,
            onTogglePlayPause = viewModel::togglePlayPause,
            onOpenPlayer = {
              navController.navigate(PulseWireRoutes.audioBriefing(playingArticle.id))
            },
          )
        }
      }

      PulseWireBottomNavBar(
        selectedTab = selectedTab,
        onSelectFeed = { navigateToTopTab(PulseWireRoutes.FEED) },
        onSelectDiscover = { navigateToTopTab(PulseWireRoutes.DISCOVER) },
        onSelectProfile = { navigateToTopTab(PulseWireRoutes.PROFILE) },
      )
    }
  }
}

@Composable
private fun MiniAudioBarHost(
  article: NewsArticle,
  audioStateFlow: StateFlow<AudioPlayerState>,
  onTogglePlayPause: () -> Unit,
  onOpenPlayer: () -> Unit,
) {
  val audioState by audioStateFlow.collectAsStateWithLifecycle()
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    MiniAudioPlayerBar(
      article = article,
      isPlaying = audioState.isPlaying,
      positionSeconds = audioState.positionSeconds,
      durationSeconds = audioState.durationSeconds,
      onTogglePlayPause = onTogglePlayPause,
      onOpenPlayer = onOpenPlayer,
    )
  }
}
