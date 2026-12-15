package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AudioPlayerState
import com.example.data.NewsArticle
import com.example.ui.PulseWireUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ImageDecodeTier
import com.example.ui.components.PulseWireAsyncImage
import com.example.ui.components.PulseWireDetailHeader
import com.example.ui.components.formatDuration
import com.example.ui.components.shareArticle
import com.example.ui.theme.PulseOnPrimary
import com.example.ui.theme.PulseOnPrimaryContainer
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulseOnSurfaceVariant
import com.example.ui.theme.PulseOutlineVariant
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulsePrimaryContainer
import com.example.ui.theme.PulseSurfaceContainer
import com.example.ui.theme.PulseSurfaceContainerHigh
import com.example.ui.theme.PulseSurfaceContainerHighest
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseTertiary
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ArticleReaderScreen(
  articleId: String,
  uiState: PulseWireUiState,
  audioStateFlow: StateFlow<AudioPlayerState>,
  onBackClick: () -> Unit,
  onToggleSave: (String) -> Unit,
  onTogglePlayInlineAudio: (String) -> Unit,
  onOpenFullAudioPlayer: (String) -> Unit,
  onOpenRelatedArticle: (String) -> Unit,
  onDiscoverMoreClick: () -> Unit,
  onMarkRead: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val article = remember(
    articleId,
    uiState.articles,
    uiState.savedArticlesPool,
    uiState.remoteSearchResults,
  ) {
    (uiState.articles + uiState.savedArticlesPool + uiState.remoteSearchResults)
      .firstOrNull { it.id == articleId && it.isLive }
  }

  if (article == null) {
    Column(
      modifier = modifier
        .fillMaxSize()
        .background(PulseSurfaceContainerLowest)
    ) {
      PulseWireDetailHeader(
        onBackClick = onBackClick,
        centerContent = {},
        trailingContent = {},
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PulseSurfaceContainer)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .padding(24.dp),
        ) {
          Text(
            text = "Live story unavailable",
            style = MaterialTheme.typography.titleMedium,
            color = PulseOnSurface,
          )
          Text(
            text = "Pull to refresh the Feed to load the latest live dispatches.",
            style = MaterialTheme.typography.bodySmall,
            color = PulseOnSurfaceVariant,
          )
        }
      }
    }
    return
  }

  val relatedArticles = remember(article.id, uiState.articles) {
    uiState.articles
      .filter { it.isLive && it.id != article.id && it.topic == article.topic }
      .ifEmpty { uiState.articles.filter { it.isLive && it.id != article.id } }
      .take(2)
  }
  val isSaved = article.id in uiState.savedIds
  val context = LocalContext.current
  val quoteInsertIndex = remember(article.paragraphs.size) {
    if (article.paragraphs.size <= 1) 0 else 1
  }

  LaunchedEffect(article.id) {
    onMarkRead(article.id)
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
          text = "${article.topic.label.uppercase()} • ${article.readMinutes} MIN READ",
          style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
          ),
          color = PulseOnSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      trailingContent = {
        IconButton(
          onClick = { onToggleSave(article.id) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("article_bookmark_button"),
        ) {
          Icon(
            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Remove bookmark" else "Save story",
            tint = if (isSaved) PulsePrimary else PulseOnSurface,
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
        top = 24.dp,
        bottom = 132.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item(key = "header", contentType = "reader_header") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          CategoryBadge(
            text = if (article.isLive) "${article.sourceName} • ${article.topic.label}" else article.badgeLabel,
            accentColor = PulseTertiary,
          )
          Text(
            text = article.fullTitle,
            style = MaterialTheme.typography.headlineLarge.copy(
              fontSize = 31.sp,
              lineHeight = 36.sp,
              fontWeight = FontWeight.Bold,
            ),
            color = PulseOnSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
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
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(PulsePrimary.copy(alpha = 0.2f))
                  .border(1.dp, PulsePrimary.copy(alpha = 0.35f), CircleShape),
              ) {
                Text(
                  text = article.authorInitials,
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = PulsePrimary,
                )
              }
              Column {
                Text(
                  text = article.authorName,
                  style = MaterialTheme.typography.titleSmall,
                  color = PulseOnSurface,
                )
                Text(
                  text = "${article.authorRole} • ${article.publishedAgo}",
                  style = MaterialTheme.typography.bodySmall,
                  color = PulseOnSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            IconButton(
              onClick = { shareArticle(context, article) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = "Share story",
                tint = PulseOnSurfaceVariant,
              )
            }
          }
        }
      }

      item(key = "hero_image", contentType = "reader_hero") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(244.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(PulseSurfaceContainer)
              .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
          ) {
            PulseWireAsyncImage(
              imageUrl = article.imageUrl,
              contentDescription = article.imageCaption,
              contentScale = ContentScale.Crop,
              decodeTier = ImageDecodeTier.HERO,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Text(
            text = article.imageCaption,
            style = MaterialTheme.typography.bodySmall,
            color = PulseOnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }
      }

      item(key = "inline_audio", contentType = "reader_audio") {
        InlineAudioPlayerCard(
          article = article,
          audioStateFlow = audioStateFlow,
          onTogglePlayInlineAudio = { onTogglePlayInlineAudio(article.id) },
          onOpenFullAudioPlayer = { onOpenFullAudioPlayer(article.id) },
        )
      }

      item(key = "takeaways", contentType = "reader_takeaways") {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PulseSurfaceContainerHigh)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.key_takeaways).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.4.sp,
              fontWeight = FontWeight.Bold,
            ),
            color = PulseTertiary,
          )
          article.takeaways.forEach { bullet ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Box(
                modifier = Modifier
                  .padding(top = 7.dp)
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(PulsePrimary),
              )
              Text(
                text = bullet,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = PulseOnSurface,
              )
            }
          }
        }
      }

      itemsIndexed(
        items = article.paragraphs,
        key = { index, _ -> "para_${article.id}_$index" },
        contentType = { _, _ -> "reader_paragraph" },
      ) { index, paragraph ->
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
          Text(
            text = paragraph,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 16.sp,
              lineHeight = 27.sp,
            ),
            color = PulseOnSurface.copy(alpha = 0.92f),
          )
          if (index == quoteInsertIndex) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PulseSurfaceContainer)
                .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.FormatQuote,
                contentDescription = null,
                tint = PulsePrimary,
                modifier = Modifier.size(26.dp),
              )
              Text(
                text = article.quoteText,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontSize = 18.sp,
                  lineHeight = 25.sp,
                  fontWeight = FontWeight.Medium,
                ),
                color = PulseOnSurface,
              )
              Text(
                text = article.quoteAttribution,
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Normal),
                color = PulseOnSurfaceVariant,
              )
            }
          }
        }
      }

      if (!article.sourceUrl.isNullOrBlank()) {
        item(key = "open_original", contentType = "reader_cta") {
          Button(
            onClick = {
              runCatching {
                context.startActivity(
                  Intent(Intent.ACTION_VIEW, Uri.parse(article.sourceUrl))
                )
              }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
              containerColor = PulsePrimaryContainer,
              contentColor = PulseOnPrimaryContainer,
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("article_open_original_button"),
          ) {
            Text(
              text = stringResource(R.string.open_original_story),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      if (relatedArticles.isNotEmpty()) {
        item(key = "related", contentType = "reader_related") {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.related_coverage),
                style = MaterialTheme.typography.titleLarge,
                color = PulseOnSurface,
              )
              Text(
                text = stringResource(R.string.discover_more),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = PulsePrimary,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onDiscoverMoreClick)
                  .padding(horizontal = 8.dp, vertical = 6.dp),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              relatedArticles.forEach { related ->
                RelatedStoryCard(
                  article = related,
                  onClick = { onOpenRelatedArticle(related.id) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InlineAudioPlayerCard(
  article: NewsArticle,
  audioStateFlow: StateFlow<AudioPlayerState>,
  onTogglePlayInlineAudio: () -> Unit,
  onOpenFullAudioPlayer: () -> Unit,
) {
  val audioState by audioStateFlow.collectAsStateWithLifecycle()
  val isCurrentAudioTrack = audioState.currentArticleId == article.id
  val isPlayingThisArticle = isCurrentAudioTrack && audioState.isPlaying
  val audioProgress = if (isCurrentAudioTrack) {
    (audioState.positionSeconds.toFloat() /
      audioState.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
  } else {
    0f
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
      .padding(14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(46.dp)
        .clip(CircleShape)
        .background(PulsePrimary)
        .clickable(onClick = onTogglePlayInlineAudio)
        .testTag("article_inline_audio_play"),
    ) {
      Icon(
        imageVector = if (isPlayingThisArticle) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        contentDescription = if (isPlayingThisArticle) "Pause audio brief" else "Play audio brief",
        tint = PulseOnPrimary,
        modifier = Modifier.size(24.dp),
      )
    }
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isPlayingThisArticle) "Playing Audio Brief" else "Listen to Audio Brief",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
          color = PulseOnSurface,
        )
        Text(
          text = if (isCurrentAudioTrack) {
            "${formatDuration(audioState.positionSeconds)} / ${formatDuration(audioState.durationSeconds)}"
          } else {
            formatDuration(article.audioDurationSeconds)
          },
          style = MaterialTheme.typography.bodySmall,
          color = PulseOnSurfaceVariant,
        )
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(50))
          .background(PulseSurfaceContainerHighest),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(audioProgress)
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(PulsePrimary),
        )
      }
    }
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .background(PulseSurfaceContainerHigh)
        .clickable(onClick = onOpenFullAudioPlayer)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag("article_expand_audio_player"),
    ) {
      Icon(
        imageVector = Icons.Filled.GraphicEq,
        contentDescription = "Open full audio player",
        tint = PulseTertiary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun RelatedStoryCard(
  article: NewsArticle,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(172.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(PulseSurfaceContainer)
      .clickable(onClick = onClick)
      .testTag("related_story_${article.id}"),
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
              0.4f to PulseSurfaceContainerLowest.copy(alpha = 0.45f),
              1.0f to PulseSurfaceContainerLowest.copy(alpha = 0.94f),
            )
          )
        )
    )
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = article.shortTitle,
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = PulseOnSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${article.topic.label} • ${article.publishedAgo}",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
        color = PulseOnSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
