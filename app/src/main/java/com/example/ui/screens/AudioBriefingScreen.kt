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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
fun AudioBriefingScreen(
  initialArticleId: String,
  uiState: PulseWireUiState,
  audioStateFlow: StateFlow<AudioPlayerState>,
  onSelectTrack: (String, Boolean) -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Int) -> Unit,
  onSkipBy: (Int) -> Unit,
  onCycleSpeed: () -> Unit,
  onReadTranscript: (String) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(initialArticleId) {
    onSelectTrack(initialArticleId, false)
  }

  val currentArticleId by remember(audioStateFlow) {
    audioStateFlow.map { it.currentArticleId }.distinctUntilChanged()
  }.collectAsStateWithLifecycle(initialValue = initialArticleId)

  val activeArticle = remember(
    currentArticleId,
    uiState.articles,
    uiState.savedArticlesPool,
    uiState.remoteSearchResults,
  ) {
    (uiState.articles + uiState.savedArticlesPool + uiState.remoteSearchResults)
      .firstOrNull { it.id == currentArticleId && it.isLive }
      ?: uiState.articles.firstOrNull { it.isLive }
  }

  val upNext = remember(activeArticle?.id, uiState.articles) {
    val activeId = activeArticle?.id
    uiState.articles
      .filter { it.isLive && it.id != activeId }
      .take(5)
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
          text = stringResource(R.string.live_briefing).uppercase(),
          style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
          ),
          color = PulseTertiary,
        )
      },
      trailingContent = {
        if (activeArticle != null) {
          AudioSpeedButton(
            audioStateFlow = audioStateFlow,
            onCycleSpeed = onCycleSpeed,
          )
        }
      },
    )

    if (activeArticle == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PulseSurfaceContainer)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .padding(24.dp),
        ) {
          Text(
            text = if (uiState.isRefreshingNews) "Syncing live briefing…" else "No live audio briefing loaded",
            style = MaterialTheme.typography.titleMedium,
            color = PulseOnSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Return to the Feed once live dispatches finish syncing.",
            style = MaterialTheme.typography.bodySmall,
            color = PulseOnSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
      return@Column
    }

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
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      item(key = "artwork_${activeArticle.id}", contentType = "audio_artwork") {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          Box(
            modifier = Modifier
              .widthIn(max = 296.dp)
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(PulseSurfaceContainer)
              .border(1.dp, PulseOutlineVariant.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
          ) {
            PulseWireAsyncImage(
              imageUrl = activeArticle.imageUrl,
              contentDescription = activeArticle.shortTitle,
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
                      1.0f to PulseSurfaceContainerLowest.copy(alpha = 0.88f),
                    )
                  )
                )
            )
            Row(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CategoryBadge(text = activeArticle.audioEpisodeLabel, accentColor = PulseTertiary)
              Text(
                text = formatDuration(activeArticle.audioDurationSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = PulseOnSurface,
              )
            }
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = activeArticle.shortTitle,
              style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
              ),
              color = PulseOnSurface,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${activeArticle.topic.label} • Narrated by ${activeArticle.authorName}",
              style = MaterialTheme.typography.bodyMedium,
              color = PulseOnSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      item(key = "controls_card", contentType = "audio_controls") {
        AudioPlayerControlsCard(
          articleId = activeArticle.id,
          audioStateFlow = audioStateFlow,
          onTogglePlayPause = onTogglePlayPause,
          onSeekTo = onSeekTo,
          onSkipBy = onSkipBy,
          onReadTranscript = { onReadTranscript(activeArticle.id) },
        )
      }

      if (upNext.isNotEmpty()) {
        item(key = "up_next_header", contentType = "up_next_header") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.up_next),
              style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
              color = PulseOnSurface,
            )
            Text(
              text = "${upNext.size} dispatches",
              style = MaterialTheme.typography.bodySmall,
              color = PulseOnSurfaceVariant,
            )
          }
        }

        itemsIndexed(
          items = upNext,
          key = { _, item -> "up_next_${item.id}" },
          contentType = { _, _ -> "up_next_row" },
        ) { idx, itemArticle ->
          val shape = when {
            upNext.size == 1 -> RoundedCornerShape(12.dp)
            idx == 0 -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            idx == upNext.lastIndex -> RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
            else -> RoundedCornerShape(0.dp)
          }
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(shape)
              .background(PulseSurfaceContainer)
              .border(1.dp, PulseOutlineVariant.copy(alpha = 0.14f), shape),
          ) {
            UpNextRow(
              article = itemArticle,
              onClick = { onSelectTrack(itemArticle.id, true) },
            )
            if (idx < upNext.lastIndex) {
              HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AudioSpeedButton(
  audioStateFlow: StateFlow<AudioPlayerState>,
  onCycleSpeed: () -> Unit,
) {
  val speed by remember(audioStateFlow) {
    audioStateFlow.map { it.speed }.distinctUntilChanged()
  }.collectAsStateWithLifecycle(initialValue = 1.0f)

  val speedLabel = when (speed) {
    1.25f -> "1.25x"
    1.5f -> "1.5x"
    2.0f -> "2.0x"
    else -> "1.0x"
  }

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(50))
      .background(PulseSurfaceContainerHighest)
      .clickable(onClick = onCycleSpeed)
      .padding(horizontal = 12.dp, vertical = 6.dp)
      .testTag("audio_speed_button"),
  ) {
    Text(
      text = speedLabel,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
      ),
      color = PulseOnSurface,
    )
  }
}

@Composable
private fun AudioPlayerControlsCard(
  articleId: String,
  audioStateFlow: StateFlow<AudioPlayerState>,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Int) -> Unit,
  onSkipBy: (Int) -> Unit,
  onReadTranscript: () -> Unit,
) {
  val audioState by audioStateFlow.collectAsStateWithLifecycle()
  var draggingPosition by remember(articleId) { mutableStateOf<Int?>(null) }
  val displayedPosition = draggingPosition ?: audioState.positionSeconds

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(PulseSurfaceContainer)
      .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      val duration = audioState.durationSeconds.coerceAtLeast(1)
      Slider(
        value = displayedPosition.toFloat().coerceIn(0f, duration.toFloat()),
        onValueChange = { draggingPosition = it.toInt() },
        onValueChangeFinished = {
          val target = draggingPosition
          draggingPosition = null
          if (target != null) onSeekTo(target)
        },
        valueRange = 0f..duration.toFloat(),
        colors = SliderDefaults.colors(
          thumbColor = PulsePrimary,
          activeTrackColor = PulsePrimary,
          inactiveTrackColor = PulseSurfaceContainerHighest,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("audio_scrubber_slider"),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatDuration(displayedPosition),
          style = MaterialTheme.typography.bodySmall,
          color = PulseOnSurfaceVariant,
        )
        Text(
          text = formatDuration(audioState.durationSeconds),
          style = MaterialTheme.typography.bodySmall,
          color = PulseOnSurfaceVariant,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = { onSkipBy(-10) },
        modifier = Modifier
          .size(52.dp)
          .testTag("audio_rewind_10"),
      ) {
        Icon(
          imageVector = Icons.Filled.Replay10,
          contentDescription = "Rewind 10 seconds",
          tint = PulseOnSurface,
          modifier = Modifier.size(28.dp),
        )
      }

      Spacer(modifier = Modifier.width(24.dp))

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(68.dp)
          .clip(CircleShape)
          .background(PulsePrimaryContainer)
          .border(2.dp, PulsePrimary.copy(alpha = 0.4f), CircleShape)
          .clickable(onClick = onTogglePlayPause)
          .testTag("audio_main_play_button"),
      ) {
        Icon(
          imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
          contentDescription = if (audioState.isPlaying) "Pause" else "Play",
          tint = PulseOnPrimaryContainer,
          modifier = Modifier.size(34.dp),
        )
      }

      Spacer(modifier = Modifier.width(24.dp))

      IconButton(
        onClick = { onSkipBy(30) },
        modifier = Modifier
          .size(52.dp)
          .testTag("audio_forward_30"),
      ) {
        Icon(
          imageVector = Icons.Filled.Forward30,
          contentDescription = "Forward 30 seconds",
          tint = PulseOnSurface,
          modifier = Modifier.size(28.dp),
        )
      }
    }

    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(PulseSurfaceContainerHigh)
          .border(1.dp, PulseOutlineVariant.copy(alpha = 0.25f), RoundedCornerShape(50))
          .clickable(onClick = onReadTranscript)
          .padding(horizontal = 20.dp, vertical = 10.dp)
          .testTag("audio_read_transcript_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Article,
          contentDescription = null,
          tint = PulseOnSurface,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.read_full_transcript),
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
          color = PulseOnSurface,
        )
      }
    }
  }
}

@Composable
private fun UpNextRow(
  article: NewsArticle,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(16.dp)
      .testTag("audio_up_next_${article.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    PulseWireAsyncImage(
      imageUrl = article.imageUrl,
      contentDescription = article.shortTitle,
      contentScale = ContentScale.Crop,
      decodeTier = ImageDecodeTier.THUMBNAIL,
      modifier = Modifier
        .size(46.dp)
        .clip(RoundedCornerShape(6.dp)),
    )
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = article.shortTitle,
        style = MaterialTheme.typography.titleSmall,
        color = PulseOnSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${article.topic.label} • ${article.authorName}",
        style = MaterialTheme.typography.bodySmall,
        color = PulseOnSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = formatDuration(article.audioDurationSeconds),
      style = MaterialTheme.typography.bodySmall,
      color = PulseOnSurfaceVariant,
    )
  }
}
