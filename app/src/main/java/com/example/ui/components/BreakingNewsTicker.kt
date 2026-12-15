package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.ui.theme.PulseOnErrorContainer
import com.example.ui.theme.PulseOnPrimaryContainer
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulsePrimaryContainer
import com.example.ui.theme.PulseTertiary
import com.example.ui.theme.PulseUrgentCrimson
import com.example.ui.theme.PulseUrgentSurface
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun BreakingNewsTickerBanner(
  articles: List<NewsArticle>,
  selectedTopic: NewsTopic,
  onHeadlineClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tickerArticles = remember(articles) {
    articles.filter { it.isLive }.take(10)
  }
  if (tickerArticles.isEmpty()) return

  val listState = rememberLazyListState()
  LaunchedEffect(selectedTopic) {
    listState.scrollToItem(0)
  }
  val density = LocalDensity.current
  val speedPxPerSec = remember(density) { with(density) { 92.dp.toPx() } }

  var isHeld by remember { mutableStateOf(false) }
  var isPaused by remember { mutableStateOf(false) }

  LaunchedEffect(isHeld) {
    if (isHeld) {
      isPaused = true
    } else {
      delay(600L)
      isPaused = false
    }
  }

  val pulseTransition = rememberInfiniteTransition(label = "breakingPulse")
  val pulseAlpha by pulseTransition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 550),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "breakingDotAlpha",
  )

  val badgeBgColor by animateColorAsState(
    targetValue = if (isPaused) PulsePrimaryContainer else PulseUrgentCrimson,
    animationSpec = tween(durationMillis = 180),
    label = "breakingBadgeBg",
  )
  val badgeBorderColor by animateColorAsState(
    targetValue = if (isPaused) PulsePrimary.copy(alpha = 0.65f) else Color.Transparent,
    animationSpec = tween(durationMillis = 180),
    label = "breakingBadgeBorder",
  )

  LaunchedEffect(tickerArticles, speedPxPerSec, isPaused) {
    if (isPaused) return@LaunchedEffect
    while (currentCoroutineContext().isActive) {
      if (listState.isScrollInProgress) {
        delay(250)
        continue
      }
      try {
        listState.scroll(MutatePriority.Default) {
          var lastFrameNanos = 0L
          while (currentCoroutineContext().isActive) {
            withFrameNanos { frameNanos ->
              if (lastFrameNanos != 0L) {
                val dtSeconds = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                  .coerceIn(0f, 0.05f)
                val delta = speedPxPerSec * dtSeconds
                if (delta > 0f) {
                  scrollBy(delta)
                }
              }
              lastFrameNanos = frameNanos
            }
          }
        }
      } catch (cancel: CancellationException) {
        if (!currentCoroutineContext().isActive) throw cancel
        delay(1100)
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(PulseUrgentSurface)
      .testTag("breaking_news_ticker_banner"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .height(48.dp)
        .padding(start = 16.dp, end = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        modifier = Modifier
          .widthIn(min = 80.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(badgeBgColor)
          .border(1.dp, badgeBorderColor, RoundedCornerShape(6.dp))
          .padding(horizontal = 9.dp, vertical = 5.dp)
          .testTag("breaking_pulse_badge"),
      ) {
        if (isPaused) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = stringResource(R.string.paused_badge),
            tint = PulseOnPrimaryContainer,
            modifier = Modifier.size(11.dp),
          )
        } else {
          Box(
            modifier = Modifier
              .size(6.dp)
              .alpha(pulseAlpha)
              .clip(CircleShape)
              .background(Color.White)
          )
        }
        Text(
          text = stringResource(if (isPaused) R.string.paused_badge else R.string.breaking_badge),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.1.sp,
          ),
          color = if (isPaused) PulseOnPrimaryContainer else Color.White,
          maxLines = 1,
        )
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .pointerInput(Unit) {
            awaitEachGesture {
              awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
              isHeld = true
              try {
                while (true) {
                  val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                  if (event.changes.none { it.pressed }) break
                }
              } finally {
                isHeld = false
              }
            }
          },
      ) {
        LazyRow(
          state = listState,
          modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .testTag("breaking_ticker_marquee"),
          contentPadding = PaddingValues(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          items(
            count = Int.MAX_VALUE,
            key = { index -> "ticker_$index" },
            contentType = { "ticker_headline" },
          ) { index ->
            val article = tickerArticles[index % tickerArticles.size]
            TickerHeadlineChip(
              article = article,
              onClick = { onHeadlineClick(article.id) },
            )
          }
        }

        Box(
          modifier = Modifier
            .align(Alignment.CenterStart)
            .width(12.dp)
            .fillMaxHeight()
            .background(
              Brush.horizontalGradient(
                listOf(PulseUrgentSurface, Color.Transparent)
              )
            )
        )
        Box(
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .width(18.dp)
            .fillMaxHeight()
            .background(
              Brush.horizontalGradient(
                listOf(Color.Transparent, PulseUrgentSurface)
              )
            )
        )
      }
    }
    HorizontalDivider(
      color = if (isPaused) PulsePrimary.copy(alpha = 0.4f) else PulseUrgentCrimson.copy(alpha = 0.35f),
      thickness = 1.dp,
    )
  }
}

@Composable
private fun TickerHeadlineChip(
  article: NewsArticle,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp)
      .testTag("breaking_ticker_item_${article.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = article.sourceName.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
      ),
      color = PulseOnErrorContainer,
      maxLines = 1,
    )
    Text(
      text = article.fullTitle,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
      ),
      color = PulseOnSurface,
      maxLines = 1,
    )
    Text(
      text = "•",
      style = MaterialTheme.typography.bodyMedium,
      color = PulseTertiary.copy(alpha = 0.7f),
    )
  }
}
