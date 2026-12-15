package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeedSourceStatus
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.ui.PulseWireUiState
import com.example.ui.components.FloatingReactionBar
import com.example.ui.components.ImageDecodeTier
import com.example.ui.components.PulseWireAsyncImage
import com.example.ui.components.PulseWireTopBar
import com.example.ui.components.shareArticle
import com.example.ui.theme.PulseOnPrimary
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulseOnSurfaceVariant
import com.example.ui.theme.PulseOutlineVariant
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulseSuccess
import com.example.ui.theme.PulseSurfaceContainer
import com.example.ui.theme.PulseSurfaceContainerHigh
import com.example.ui.theme.PulseSurfaceContainerHighest
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseTertiary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
  uiState: PulseWireUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectTopic: (NewsTopic) -> Unit,
  onToggleDeepDives: () -> Unit,
  onResetFilters: () -> Unit,
  onRefreshNews: () -> Unit,
  onOpenArticle: (String) -> Unit,
  onOpenAudioBriefing: (String) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val gridState = rememberLazyStaggeredGridState()
  val coroutineScope = rememberCoroutineScope()
  val searchFocusRequester = remember { FocusRequester() }
  val context = LocalContext.current

  val featuredBrief = remember(uiState.articles) {
    uiState.articles.firstOrNull { it.isLive }
  }

  val filteredArticles = remember(
    uiState.articles,
    uiState.remoteSearchResults,
    uiState.searchQuery,
    uiState.selectedDiscoverTopic,
    uiState.deepDivesOnly,
  ) {
    uiState.filteredDiscoverArticles
  }

  val bottomClearance = if (uiState.playingArticleId != null) 196.dp else 128.dp

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(PulseSurfaceContainerLowest)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      PulseWireTopBar(
        onSearchClick = {
          coroutineScope.launch {
            gridState.animateScrollToItem(0)
            runCatching { searchFocusRequester.requestFocus() }
          }
        }
      )

      PullToRefreshBox(
        isRefreshing = uiState.isRefreshingNews,
        onRefresh = onRefreshNews,
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .align(Alignment.CenterHorizontally)
          .testTag("discover_pull_to_refresh"),
      ) {
        LazyVerticalStaggeredGrid(
          columns = StaggeredGridCells.Fixed(2),
          state = gridState,
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = bottomClearance,
          ),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalItemSpacing = 14.dp,
        ) {
          // Search Bar
          item(key = "search_bar", span = StaggeredGridItemSpan.FullLine, contentType = "search") {
            SearchPillBar(
              query = uiState.searchQuery,
              isSearchingRemote = uiState.isSearchingRemote,
              onQueryChange = onSearchQueryChange,
              focusRequester = searchFocusRequester,
            )
          }

          // Topic Chips
          item(key = "topic_chips", span = StaggeredGridItemSpan.FullLine, contentType = "chips") {
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(vertical = 4.dp),
            ) {
              items(NewsTopic.entries, key = { it.name }) { topic ->
                val selected = !uiState.deepDivesOnly && uiState.selectedDiscoverTopic == topic
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(
                      if (selected) PulsePrimary else PulseSurfaceContainerHighest
                    )
                    .clickable { onSelectTopic(topic) }
                    .padding(horizontal = 22.dp, vertical = 10.dp)
                    .testTag("discover_topic_${topic.name.lowercase()}"),
                ) {
                  Text(
                    text = topic.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                      fontSize = 13.sp,
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (selected) PulseOnPrimary else PulseOnSurfaceVariant,
                  )
                }
              }
            }
          }

          // Section 1 Header
          item(key = "breaking_header", span = StaggeredGridItemSpan.FullLine, contentType = "header") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = if (uiState.deepDivesOnly) {
                    "Deep Dive Essays"
                  } else {
                    stringResource(R.string.section_breaking_trending)
                  },
                  style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                  color = PulseOnSurface,
                )
                LiveStatusChip(
                  status = uiState.feedSourceStatus,
                  onRetry = onRefreshNews,
                )
              }
              Text(
                text = if (uiState.selectedDiscoverTopic != NewsTopic.ALL || uiState.deepDivesOnly || uiState.searchQuery.isNotEmpty()) {
                  "Reset"
                } else {
                  stringResource(R.string.see_all)
                },
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = PulsePrimary,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onResetFilters)
                  .padding(horizontal = 8.dp, vertical = 6.dp),
              )
            }
          }

          // Virtualized Staggered Masonry Cards or Empty State
          if (filteredArticles.isEmpty()) {
            item(key = "empty_state", span = StaggeredGridItemSpan.FullLine, contentType = "empty") {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(PulseSurfaceContainer)
                  .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                  .padding(28.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  if ((uiState.isRefreshingNews && uiState.articles.isEmpty()) || uiState.isSearchingRemote) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(26.dp),
                      strokeWidth = 2.5.dp,
                      color = PulsePrimary,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Filled.Search,
                      contentDescription = null,
                      tint = PulseOnSurfaceVariant,
                      modifier = Modifier.size(32.dp),
                    )
                  }
                  Text(
                    text = when {
                      uiState.isSearchingRemote -> "Searching live news…"
                      uiState.isRefreshingNews && uiState.articles.isEmpty() -> "Syncing live dispatches…"
                      uiState.articles.isEmpty() -> "Offline — no cached live news"
                      else -> "No matching dispatches"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = PulseOnSurface,
                  )
                  Text(
                    text = when {
                      uiState.isRefreshingNews && uiState.articles.isEmpty() ->
                        "Pulling live feeds across World, Tech & AI, Markets, Climate, and Culture."
                      uiState.articles.isEmpty() ->
                        "Connect to the internet or retry to load live stories."
                      else ->
                        "Try a broader keyword or pull down to refresh live feeds."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseOnSurfaceVariant,
                  )
                  if (!uiState.isRefreshingNews && uiState.articles.isEmpty()) {
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier
                        .padding(top = 4.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(PulsePrimary)
                        .clickable(onClick = onRefreshNews)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("discover_retry_live_sync"),
                    ) {
                      Text(
                        text = "Retry Live Sync",
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontSize = 13.sp,
                          fontWeight = FontWeight.SemiBold,
                        ),
                        color = PulseOnPrimary,
                      )
                    }
                  }
                }
              }
            }
          } else {
            itemsIndexed(
              items = filteredArticles,
              key = { _, item -> item.id },
              contentType = { _, _ -> "masonry_card" },
            ) { idx, article ->
              val cardHeight = if (idx % 3 == 0 || idx % 4 == 3) 228.dp else 184.dp
              MasonryStoryCard(
                article = article,
                cardHeight = cardHeight,
                onClick = { onOpenArticle(article.id) },
              )
            }
          }

          // Section 2: Live Briefing & Formats
          if (featuredBrief != null) {
            item(key = "morning_briefing", span = StaggeredGridItemSpan.FullLine, contentType = "briefing") {
              Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = stringResource(R.string.section_morning_briefing),
                    style = MaterialTheme.typography.headlineSmall.copy(
                      fontSize = 23.sp,
                      fontWeight = FontWeight.SemiBold,
                    ),
                    color = PulseOnSurface,
                  )
                  Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = PulsePrimary,
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onOpenAudioBriefing(featuredBrief.id) }
                      .padding(horizontal = 8.dp, vertical = 6.dp),
                  )
                }

                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PulseSurfaceContainer)
                    .clickable { onOpenArticle(featuredBrief.id) }
                    .testTag("discover_morning_brief_card"),
                ) {
                  PulseWireAsyncImage(
                    imageUrl = featuredBrief.imageUrl,
                    contentDescription = featuredBrief.shortTitle,
                    contentScale = ContentScale.Crop,
                    decodeTier = ImageDecodeTier.CARD,
                    modifier = Modifier.fillMaxSize(),
                  )
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(
                        Brush.horizontalGradient(
                          colorStops = arrayOf(
                            0.0f to PulseSurfaceContainerLowest,
                            0.55f to PulseSurfaceContainerLowest.copy(alpha = 0.65f),
                            1.0f to Color.Transparent,
                          )
                        )
                      )
                  )
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                  ) {
                    Text(
                      text = "LIVE BRIEFING • ${featuredBrief.sourceName.uppercase()}",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                      color = PulseTertiary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = featuredBrief.shortTitle,
                      style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                      color = Color.White,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PulsePrimary)
                        .clickable { onOpenArticle(featuredBrief.id) }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("discover_read_now_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Article,
                        contentDescription = null,
                        tint = PulseOnPrimary,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = "Read Now",
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontSize = 13.sp,
                          fontWeight = FontWeight.SemiBold,
                        ),
                        color = PulseOnPrimary,
                      )
                    }
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  FormatTile(
                    title = "Live Audio",
                    subtitle = "${uiState.articles.size} Briefings",
                    icon = Icons.Filled.Podcasts,
                    accentColor = PulseTertiary,
                    selected = false,
                    onClick = { onOpenAudioBriefing(featuredBrief.id) },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("discover_live_audio_card"),
                  )
                  val deepDiveCount = uiState.articles.count { it.isDeepDive }
                  FormatTile(
                    title = "Deep Dives",
                    subtitle = "$deepDiveCount Essays",
                    icon = Icons.Filled.AutoAwesome,
                    accentColor = PulsePrimary,
                    selected = uiState.deepDivesOnly,
                    onClick = {
                      onToggleDeepDives()
                      coroutineScope.launch { gridState.animateScrollToItem(2) }
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("discover_deep_dives_card"),
                  )
                }
              }
            }
          }
        }
      }
    }

    if (featuredBrief != null) {
      FloatingReactionBar(
        isLiked = featuredBrief.id in uiState.likedIds,
        isSaved = featuredBrief.id in uiState.savedIds,
        onLikeClick = { onToggleLike(featuredBrief.id) },
        onSaveClick = { onToggleSave(featuredBrief.id) },
        onShareClick = { shareArticle(context, featuredBrief) },
        buttonSize = 48.dp,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .navigationBarsPadding()
          .padding(end = 16.dp, bottom = if (uiState.playingArticleId != null) 172.dp else 108.dp),
      )
    }
  }
}

@Composable
private fun LiveStatusChip(
  status: FeedSourceStatus,
  onRetry: () -> Unit,
) {
  val (label, dotColor) = when (status) {
    FeedSourceStatus.LIVE -> "Live" to PulseSuccess
    FeedSourceStatus.CACHED_OFFLINE -> "Cached" to PulseTertiary
    FeedSourceStatus.LOADING -> "Syncing" to PulsePrimary
    FeedSourceStatus.ERROR_FALLBACK -> "Offline" to PulseOnSurfaceVariant
  }
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(PulseSurfaceContainerHigh)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.22f), RoundedCornerShape(50))
      .clickable(onClick = onRetry)
      .padding(horizontal = 9.dp, vertical = 4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .clip(CircleShape)
        .background(dotColor)
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
      color = PulseOnSurfaceVariant,
    )
  }
}

@Composable
private fun SearchPillBar(
  query: String,
  isSearchingRemote: Boolean,
  onQueryChange: (String) -> Unit,
  focusRequester: FocusRequester,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(50))
      .background(PulseSurfaceContainerHigh)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(50))
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Filled.Search,
      contentDescription = null,
      tint = PulseOnSurfaceVariant.copy(alpha = 0.6f),
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Box(modifier = Modifier.weight(1f)) {
      if (query.isEmpty()) {
        Text(
          text = stringResource(R.string.search_placeholder),
          style = MaterialTheme.typography.bodyMedium,
          color = PulseOnSurfaceVariant.copy(alpha = 0.45f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = PulseOnSurface),
        cursorBrush = SolidColor(PulsePrimary),
        modifier = Modifier
          .fillMaxWidth()
          .focusRequester(focusRequester)
          .testTag("discover_search_input"),
      )
    }
    if (isSearchingRemote) {
      Spacer(modifier = Modifier.width(8.dp))
      CircularProgressIndicator(
        modifier = Modifier.size(16.dp),
        strokeWidth = 2.dp,
        color = PulsePrimary,
      )
    }
    if (query.isNotEmpty()) {
      Spacer(modifier = Modifier.width(6.dp))
      IconButton(
        onClick = { onQueryChange("") },
        modifier = Modifier.size(24.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Clear search",
          tint = PulseOnSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun MasonryStoryCard(
  article: NewsArticle,
  cardHeight: Dp,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(cardHeight)
      .clip(RoundedCornerShape(12.dp))
      .background(PulseSurfaceContainer)
      .clickable(onClick = onClick)
      .testTag("discover_story_${article.id}"),
  ) {
    PulseWireAsyncImage(
      imageUrl = article.imageUrl,
      contentDescription = article.shortTitle,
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
              0.42f to Color.Transparent,
              1.0f to PulseSurfaceContainerLowest.copy(alpha = 0.94f),
            )
          )
        )
    )
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = article.shortTitle,
        style = MaterialTheme.typography.titleMedium.copy(
          fontSize = 16.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = PulseOnSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = if (article.isLive) {
          "${article.sourceName} • ${article.publishedAgo}"
        } else {
          "${article.topic.label} • ${article.publishedAgo}"
        },
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
        color = PulseOnSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FormatTile(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(PulseSurfaceContainerHigh)
      .border(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) accentColor else PulseOutlineVariant.copy(alpha = 0.16f),
        shape = RoundedCornerShape(12.dp),
      )
      .clickable(onClick = onClick)
      .padding(vertical = 18.dp, horizontal = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(48.dp)
        .clip(CircleShape)
        .background(accentColor.copy(alpha = 0.18f)),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = accentColor,
        modifier = Modifier.size(22.dp),
      )
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
      color = PulseOnSurface,
      maxLines = 1,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = PulseOnSurfaceVariant,
      maxLines = 1,
    )
  }
}
