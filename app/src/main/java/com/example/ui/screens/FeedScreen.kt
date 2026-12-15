package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeedSourceStatus
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.ui.PulseWireUiState
import com.example.ui.components.BreakingNewsTickerBanner
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ImageDecodeTier
import com.example.ui.components.PulseWireAsyncImage
import com.example.ui.components.shareArticle
import com.example.ui.theme.PulseError
import com.example.ui.theme.PulseOnPrimary
import com.example.ui.theme.PulseOnPrimaryContainer
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulseOnSurfaceVariant
import com.example.ui.theme.PulseOutlineVariant
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulsePrimaryContainer
import com.example.ui.theme.PulseSuccess
import com.example.ui.theme.PulseSurface
import com.example.ui.theme.PulseSurfaceContainer
import com.example.ui.theme.PulseSurfaceContainerHigh
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
  uiState: PulseWireUiState,
  onSelectTopic: (NewsTopic) -> Unit,
  onSearchClick: () -> Unit,
  onReadStory: (String) -> Unit,
  onListenStory: (String) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  onAutoPlayOnOpen: (String) -> Unit,
  onRefreshNews: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredArticles = remember(uiState.articles, uiState.selectedFeedTopic) {
    uiState.filteredFeedArticles
  }
  val listState = rememberLazyListState()
  val context = LocalContext.current
  val bottomClearance = if (uiState.playingArticleId != null) 196.dp else 128.dp

  LaunchedEffect(uiState.selectedFeedTopic) {
    listState.scrollToItem(0)
  }

  LaunchedEffect(uiState.audioAutoPlay, filteredArticles) {
    if (uiState.audioAutoPlay && filteredArticles.isNotEmpty() && uiState.playingArticleId == null) {
      onAutoPlayOnOpen(filteredArticles.first().id)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PulseSurfaceContainerLowest)
  ) {
    FeedHeaderBar(
      articleCount = filteredArticles.size,
      isRefreshing = uiState.isRefreshingNews,
      status = uiState.feedSourceStatus,
      onRefreshClick = onRefreshNews,
      onSearchClick = onSearchClick,
    )

    FeedCategoryFilterBar(
      selectedTopic = uiState.selectedFeedTopic,
      onSelectTopic = onSelectTopic,
    )

    BreakingNewsTickerBanner(
      articles = filteredArticles,
      selectedTopic = uiState.selectedFeedTopic,
      onHeadlineClick = onReadStory,
    )

    PullToRefreshBox(
      isRefreshing = uiState.isRefreshingNews,
      onRefresh = onRefreshNews,
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally),
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .testTag("vertical_feed_pager"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 16.dp,
          bottom = bottomClearance,
        ),
      ) {
        if (filteredArticles.isEmpty()) {
          if (uiState.isRefreshingNews) {
            items(3, key = { "skeleton_$it" }, contentType = { "feed_skeleton" }) {
              FeedSkeletonCard()
            }
          } else {
            item(key = "feed_empty_state", contentType = "feed_empty") {
              FeedEmptyStateCard(
                hasAnyArticles = uiState.articles.isNotEmpty(),
                selectedTopic = uiState.selectedFeedTopic,
                onShowAll = { onSelectTopic(NewsTopic.ALL) },
                onRetry = onRefreshNews,
              )
            }
          }
        } else {
          items(
            items = filteredArticles,
            key = { it.id },
            contentType = { "light_feed_card" },
          ) { article ->
            LightFeedCard(
              article = article,
              isLiked = article.id in uiState.likedIds,
              isSaved = article.id in uiState.savedIds,
              isPlayingAudio = uiState.playingArticleId == article.id,
              onReadStory = { onReadStory(article.id) },
              onListenStory = { onListenStory(article.id) },
              onToggleLike = { onToggleLike(article.id) },
              onToggleSave = { onToggleSave(article.id) },
              onShare = { shareArticle(context, article) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FeedCategoryFilterBar(
  selectedTopic: NewsTopic,
  onSelectTopic: (NewsTopic) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(PulseSurface.copy(alpha = 0.94f))
      .testTag("feed_category_filter_bar"),
  ) {
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items(NewsTopic.entries, key = { it.name }) { topic ->
        val selected = topic == selectedTopic
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) PulsePrimary else PulseSurfaceContainerHigh)
            .border(
              width = 1.dp,
              color = if (selected) PulsePrimary else PulseOutlineVariant.copy(alpha = 0.22f),
              shape = RoundedCornerShape(50),
            )
            .clickable { onSelectTopic(topic) }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("feed_topic_${topic.name.lowercase()}"),
        ) {
          Text(
            text = topic.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontSize = 12.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) PulseOnPrimary else PulseOnSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }
    HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.14f), thickness = 1.dp)
  }
}

@Composable
private fun FeedHeaderBar(
  articleCount: Int,
  isRefreshing: Boolean,
  status: FeedSourceStatus,
  onRefreshClick: () -> Unit,
  onSearchClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(PulseSurface.copy(alpha = 0.94f))
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Newspaper,
          contentDescription = null,
          tint = PulsePrimary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
          ),
          color = PulseOnSurface,
        )
        Text(
          text = "$articleCount",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
          color = PulseOnSurfaceVariant,
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(PulseSurfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(PulseSurfaceContainerHigh)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.25f), RoundedCornerShape(50))
            .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
            .testTag("feed_refresh_pill"),
        ) {
          if (isRefreshing) {
            CircularProgressIndicator(
              modifier = Modifier.size(12.dp),
              strokeWidth = 1.8.dp,
              color = PulseTertiary,
            )
            Text(
              text = "Updating",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = PulseTertiary,
            )
          } else {
            val dotColor = when (status) {
              FeedSourceStatus.LIVE -> PulseSuccess
              FeedSourceStatus.CACHED_OFFLINE -> PulseTertiary
              FeedSourceStatus.LOADING -> PulsePrimary
              FeedSourceStatus.ERROR_FALLBACK -> PulseOnSurfaceVariant
            }
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
            )
            Text(
              text = when (status) {
                FeedSourceStatus.LIVE -> stringResource(R.string.live_wire)
                FeedSourceStatus.CACHED_OFFLINE -> "Cached"
                FeedSourceStatus.LOADING -> "Syncing"
                FeedSourceStatus.ERROR_FALLBACK -> stringResource(R.string.offline_fallback)
              },
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = PulseOnSurface,
            )
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = stringResource(R.string.refresh_news),
              tint = PulseOnSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
          }
        }

        IconButton(
          onClick = onSearchClick,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("top_bar_search_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Search",
            tint = PulseOnSurface,
          )
        }
      }
    }
    HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f), thickness = 1.dp)
  }
}

@Composable
private fun FeedSkeletonCard() {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(176.dp)
        .background(PulseSurfaceContainerHigh),
    )
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(0.82f)
          .height(20.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(PulseSurfaceContainerHigh)
      )
      Box(
        modifier = Modifier
          .fillMaxWidth(0.60f)
          .height(14.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(PulseSurfaceContainerHigh)
      )
    }
  }
}

@Composable
private fun FeedEmptyStateCard(
  hasAnyArticles: Boolean,
  selectedTopic: NewsTopic,
  onShowAll: () -> Unit,
  onRetry: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
      .padding(28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = if (hasAnyArticles) Icons.Filled.Newspaper else Icons.Filled.CloudOff,
      contentDescription = null,
      tint = PulseOnSurfaceVariant,
      modifier = Modifier.size(34.dp),
    )
    Text(
      text = if (hasAnyArticles) {
        "No live ${selectedTopic.label} dispatches yet"
      } else {
        "Waiting for live news connection"
      },
      style = MaterialTheme.typography.titleMedium,
      color = PulseOnSurface,
    )
    Text(
      text = if (hasAnyArticles) {
        "Switch back to All or pull down to check for breaking updates."
      } else {
        "PulseWire displays real-time live stories only. Connect to the internet and tap Retry."
      },
      style = MaterialTheme.typography.bodySmall,
      color = PulseOnSurfaceVariant,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      if (hasAnyArticles) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(PulsePrimary)
            .clickable(onClick = onShowAll)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
          Text(
            text = "Show All",
            style = MaterialTheme.typography.labelLarge,
            color = PulseOnPrimary,
          )
        }
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(PulsePrimaryContainer)
          .clickable(onClick = onRetry)
          .padding(horizontal = 18.dp, vertical = 10.dp)
          .testTag("feed_retry_button"),
      ) {
        Text(
          text = "Retry Live Sync",
          style = MaterialTheme.typography.labelLarge,
          color = PulseOnPrimaryContainer,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LightFeedCard(
  article: NewsArticle,
  isLiked: Boolean,
  isSaved: Boolean,
  isPlayingAudio: Boolean,
  onReadStory: () -> Unit,
  onListenStory: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleSave: () -> Unit,
  onShare: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
      .clickable(onClick = onReadStory)
      .testTag("feed_story_card_${article.id}"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(188.dp)
        .background(PulseSurfaceContainerHigh),
    ) {
      PulseWireAsyncImage(
        imageUrl = article.imageUrl,
        contentDescription = article.imageCaption,
        contentScale = ContentScale.Crop,
        decodeTier = ImageDecodeTier.CARD,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colorStops = arrayOf(
                0.0f to Color.Transparent,
                0.55f to Color.Transparent,
                1.0f to PulseSurfaceContainer,
              )
            )
          )
      )
      CategoryBadge(
        text = "${article.sourceName} • ${article.publishedAgo}",
        accentColor = PulseTertiary,
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(12.dp),
      )
      Text(
        text = "${article.readMinutes} min",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = PulseOnSurface,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(12.dp)
          .clip(RoundedCornerShape(50))
          .background(PulseSurfaceContainerLowest.copy(alpha = 0.8f))
          .padding(horizontal = 9.dp, vertical = 4.dp),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = article.fullTitle,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontSize = 20.sp,
          lineHeight = 25.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = PulseOnSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = article.summary,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontSize = 14.sp,
          lineHeight = 20.sp,
        ),
        color = PulseOnSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(2.dp))

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.align(Alignment.CenterVertically),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(PulsePrimaryContainer)
              .clickable(onClick = onReadStory)
              .padding(horizontal = 16.dp, vertical = 11.dp)
              .testTag("feed_read_story_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Article,
              contentDescription = null,
              tint = PulseOnPrimaryContainer,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = stringResource(R.string.action_read_story),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              ),
              color = PulseOnPrimaryContainer,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(PulseSurfaceContainerHigh)
              .border(
                width = 1.dp,
                color = if (isPlayingAudio) PulsePrimary else PulseOutlineVariant.copy(alpha = 0.28f),
                shape = RoundedCornerShape(50),
              )
              .clickable(onClick = onListenStory)
              .padding(horizontal = 13.dp, vertical = 11.dp)
              .testTag("feed_listen_button"),
          ) {
            Icon(
              imageVector = if (isPlayingAudio) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
              contentDescription = null,
              tint = if (isPlayingAudio) PulsePrimary else PulseOnSurface,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (isPlayingAudio) "Playing" else stringResource(R.string.action_listen),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
              ),
              color = if (isPlayingAudio) PulsePrimary else PulseOnSurface,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onToggleLike,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reaction_like_button"),
          ) {
            Icon(
              imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(R.string.action_like),
              tint = if (isLiked) PulseError else PulseOnSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onToggleSave,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reaction_save_button"),
          ) {
            Icon(
              imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.action_save),
              tint = if (isSaved) PulsePrimary else PulseOnSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onShare,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reaction_share_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = PulseOnSurfaceVariant,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }
    }
  }
}
