package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.data.SavedFilter
import com.example.ui.PulseWireUiState
import com.example.ui.components.ImageDecodeTier
import com.example.ui.components.PulseWireAsyncImage
import com.example.ui.components.PulseWireDetailHeader
import com.example.ui.theme.PulseOnPrimary
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulseOnSurfaceVariant
import com.example.ui.theme.PulseOutlineVariant
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulseSurfaceContainer
import com.example.ui.theme.PulseSurfaceContainerHighest
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseTertiary

@Composable
fun SavedStoriesScreen(
  uiState: PulseWireUiState,
  onBackClick: () -> Unit,
  onSyncNow: () -> Unit,
  onSelectFilter: (SavedFilter) -> Unit,
  onOpenArticle: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredStories = remember(
    uiState.savedArticlesPool,
    uiState.articles,
    uiState.remoteSearchResults,
    uiState.savedIds,
    uiState.offlineIds,
    uiState.selectedSavedFilter,
  ) {
    uiState.filteredSavedArticles
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PulseSurfaceContainerLowest)
  ) {
    PulseWireDetailHeader(
      onBackClick = onBackClick,
      centerContent = {
        Text(
          text = stringResource(R.string.saved_stories),
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
          color = PulseOnSurface,
        )
      },
      trailingContent = {
        IconButton(
          onClick = onSyncNow,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Filled.DownloadDone,
            contentDescription = "Offline status",
            tint = PulseTertiary,
          )
        }
      },
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally),
      contentPadding = PaddingValues(
        start = 20.dp,
        end = 20.dp,
        top = 20.dp,
        bottom = if (uiState.playingArticleId != null) 196.dp else 132.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Storage & Cache Banner
      item(key = "storage_banner", contentType = "storage_banner") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PulseSurfaceContainer)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PulseTertiary.copy(alpha = 0.16f)),
            ) {
              Icon(
                imageVector = Icons.Filled.OfflinePin,
                contentDescription = null,
                tint = PulseTertiary,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${uiState.offlineIds.size} Offline • ${uiState.savedIds.size} Saved",
                style = MaterialTheme.typography.titleSmall,
                color = PulseOnSurface,
              )
              Text(
                text = "${uiState.cachedSizeMb} MB cached on device",
                style = MaterialTheme.typography.bodySmall,
                color = PulseOnSurfaceVariant,
              )
            }
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(PulseSurfaceContainerHighest)
              .clickable(enabled = !uiState.isSyncingOffline, onClick = onSyncNow)
              .padding(horizontal = 16.dp, vertical = 10.dp)
              .testTag("saved_sync_now_button"),
          ) {
            if (uiState.isSyncingOffline) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = PulseTertiary,
              )
            } else {
              Text(
                text = stringResource(R.string.sync_now),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = PulseOnSurface,
              )
            }
          }
        }
      }

      // Filter Chips
      item(key = "filter_chips", contentType = "filter_chips") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(SavedFilter.entries, key = { it.name }) { filter ->
            val selected = uiState.selectedSavedFilter == filter
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .background(if (selected) PulsePrimary else PulseSurfaceContainerHighest)
                .clickable { onSelectFilter(filter) }
                .padding(horizontal = 18.dp, vertical = 9.dp)
                .testTag("saved_filter_${filter.name.lowercase()}"),
            ) {
              Text(
                text = filter.label,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 12.sp,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) PulseOnPrimary else PulseOnSurfaceVariant,
              )
            }
          }
        }
      }

      // Saved Story Cards
      if (filteredStories.isEmpty()) {
        item(key = "empty_saved", contentType = "empty_saved") {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(PulseSurfaceContainer)
              .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.BookmarkBorder,
              contentDescription = null,
              tint = PulseOnSurfaceVariant,
              modifier = Modifier.size(34.dp),
            )
            Text(
              text = "No saved stories here",
              style = MaterialTheme.typography.titleMedium,
              color = PulseOnSurface,
            )
            Text(
              text = "Bookmark dispatches from Feed or Discover to read them offline anytime.",
              style = MaterialTheme.typography.bodySmall,
              color = PulseOnSurfaceVariant,
            )
          }
        }
      } else {
        items(
          items = filteredStories,
          key = { it.id },
          contentType = { "saved_card" },
        ) { article ->
          SavedStoryCard(
            article = article,
            isOffline = article.id in uiState.offlineIds,
            onOpenClick = { onOpenArticle(article.id) },
            onToggleBookmark = { onToggleSave(article.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun SavedStoryCard(
  article: NewsArticle,
  isOffline: Boolean,
  onOpenClick: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
      .clickable(onClick = onOpenClick)
      .padding(14.dp)
      .testTag("saved_story_${article.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    PulseWireAsyncImage(
      imageUrl = article.imageUrl,
      contentDescription = article.shortTitle,
      contentScale = ContentScale.Crop,
      decodeTier = ImageDecodeTier.THUMBNAIL,
      modifier = Modifier
        .size(80.dp)
        .clip(RoundedCornerShape(8.dp)),
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val labelColor = when (article.topic) {
          NewsTopic.MARKETS -> PulsePrimary
          NewsTopic.WORLD -> PulseOnSurfaceVariant
          else -> PulseTertiary
        }
        Text(
          text = article.topic.label.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold,
          ),
          color = labelColor,
        )
        if (isOffline) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(PulseSurfaceContainerHighest)
              .padding(horizontal = 8.dp, vertical = 2.dp),
          ) {
            Text(
              text = "Offline",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp,
              ),
              color = PulseOnSurfaceVariant,
            )
          }
        }
      }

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
        text = "${article.readMinutes} min read • ${article.savedAtLabel}",
        style = MaterialTheme.typography.bodySmall,
        color = PulseOnSurfaceVariant,
        maxLines = 1,
      )
    }

    IconButton(
      onClick = onToggleBookmark,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("saved_remove_bookmark_${article.id}"),
    ) {
      Icon(
        imageVector = Icons.Filled.Bookmark,
        contentDescription = "Remove bookmark",
        tint = PulsePrimary,
      )
    }
  }
}
