package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.NewsArticle
import com.example.ui.theme.PulseError
import com.example.ui.theme.PulseGlassNav
import com.example.ui.theme.PulseGlassPanel
import com.example.ui.theme.PulseOnPrimary
import com.example.ui.theme.PulseOnSurface
import com.example.ui.theme.PulseOnSurfaceVariant
import com.example.ui.theme.PulseOutlineVariant
import com.example.ui.theme.PulsePrimary
import com.example.ui.theme.PulsePrimaryContainer
import com.example.ui.theme.PulseSurface
import com.example.ui.theme.PulseSurfaceContainer
import com.example.ui.theme.PulseSurfaceContainerHigh
import com.example.ui.theme.PulseSurfaceContainerLowest
import com.example.ui.theme.PulseTertiary

enum class MainNavTab {
  FEED,
  DISCOVER,
  PROFILE,
}

enum class ImageDecodeTier(val widthPx: Int, val heightPx: Int) {
  AVATAR(240, 240),
  THUMBNAIL(360, 360),
  CARD(720, 540),
  HERO(1080, 720),
}

private val PlaceholderPainter = ColorPainter(PulseSurfaceContainerHigh)
private val ErrorPainter = ColorPainter(PulseSurfaceContainer)

@Composable
fun PulseWireAsyncImage(
  imageUrl: String,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  decodeTier: ImageDecodeTier = ImageDecodeTier.CARD,
) {
  val context = LocalContext.current
  val request = remember(imageUrl, decodeTier, context) {
    ImageRequest.Builder(context)
      .data(imageUrl)
      .size(decodeTier.widthPx, decodeTier.heightPx)
      .precision(Precision.INEXACT)
      .allowRgb565(true)
      .diskCachePolicy(CachePolicy.ENABLED)
      .memoryCachePolicy(CachePolicy.ENABLED)
      .build()
  }
  AsyncImage(
    model = request,
    contentDescription = contentDescription,
    contentScale = contentScale,
    placeholder = PlaceholderPainter,
    error = ErrorPainter,
    modifier = modifier,
  )
}

@Composable
fun PulseWireTopBar(
  onSearchClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(PulseSurface.copy(alpha = 0.94f))
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .padding(horizontal = 20.dp, vertical = 12.dp),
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
          modifier = Modifier.size(24.dp),
        )
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
          ),
          color = PulseOnSurface,
        )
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
    HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f), thickness = 1.dp)
  }
}

@Composable
fun PulseWireDetailHeader(
  onBackClick: () -> Unit,
  centerContent: @Composable () -> Unit,
  trailingContent: @Composable RowScope.() -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(PulseSurface.copy(alpha = 0.94f))
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onBackClick,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("detail_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = PulseOnSurface,
        )
      }
      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        centerContent()
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        content = trailingContent,
      )
    }
    HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f), thickness = 1.dp)
  }
}

@Composable
fun PulseWireBottomNavBar(
  selectedTab: MainNavTab?,
  onSelectFeed: () -> Unit,
  onSelectDiscover: () -> Unit,
  onSelectProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 20.dp, vertical = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = 420.dp)
        .fillMaxWidth()
        .clip(RoundedCornerShape(50))
        .background(PulseGlassNav)
        .border(
          width = 1.dp,
          color = PulseOutlineVariant.copy(alpha = 0.34f),
          shape = RoundedCornerShape(50),
        )
        .padding(horizontal = 24.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavItem(
        label = stringResource(R.string.nav_feed),
        selected = selectedTab == MainNavTab.FEED,
        activeIcon = Icons.Filled.Newspaper,
        inactiveIcon = Icons.Outlined.Newspaper,
        testTag = "nav_feed",
        onClick = onSelectFeed,
      )
      BottomNavItem(
        label = stringResource(R.string.nav_discover),
        selected = selectedTab == MainNavTab.DISCOVER,
        activeIcon = Icons.Filled.Explore,
        inactiveIcon = Icons.Outlined.Explore,
        testTag = "nav_discover",
        onClick = onSelectDiscover,
      )
      BottomNavItem(
        label = stringResource(R.string.nav_profile),
        selected = selectedTab == MainNavTab.PROFILE,
        activeIcon = Icons.Filled.Person,
        inactiveIcon = Icons.Outlined.Person,
        testTag = "nav_profile",
        onClick = onSelectProfile,
      )
    }
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  selected: Boolean,
  activeIcon: ImageVector,
  inactiveIcon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
) {
  val contentColor by animateColorAsState(
    targetValue = if (selected) PulsePrimary else PulseOnSurfaceVariant.copy(alpha = 0.78f),
    label = "navColor",
  )
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(20.dp))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
      )
      .padding(horizontal = 12.dp, vertical = 2.dp)
      .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (selected) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .background(
              Brush.radialGradient(
                listOf(PulsePrimary.copy(alpha = 0.28f), Color.Transparent)
              ),
              shape = CircleShape,
            )
        )
      }
      Icon(
        imageVector = if (selected) activeIcon else inactiveIcon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.4.sp,
      ),
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun FloatingReactionBar(
  isLiked: Boolean,
  isSaved: Boolean,
  onLikeClick: () -> Unit,
  onSaveClick: () -> Unit,
  onShareClick: () -> Unit,
  buttonSize: Dp = 52.dp,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    ReactionActionButton(
      label = stringResource(R.string.action_like),
      icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
      tint = if (isLiked) PulseError else PulseOnSurface,
      active = isLiked,
      buttonSize = buttonSize,
      testTag = "reaction_like_button",
      onClick = onLikeClick,
    )
    ReactionActionButton(
      label = stringResource(R.string.action_save),
      icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
      tint = if (isSaved) PulsePrimary else PulseOnSurface,
      active = isSaved,
      buttonSize = buttonSize,
      testTag = "reaction_save_button",
      onClick = onSaveClick,
    )
    ReactionActionButton(
      label = stringResource(R.string.action_share),
      icon = Icons.Filled.Share,
      tint = PulseOnSurface,
      active = false,
      buttonSize = buttonSize,
      testTag = "reaction_share_button",
      onClick = onShareClick,
    )
  }
}

@Composable
private fun ReactionActionButton(
  label: String,
  icon: ImageVector,
  tint: Color,
  active: Boolean,
  buttonSize: Dp,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(buttonSize)
        .clip(CircleShape)
        .background(PulseGlassPanel)
        .border(
          width = 1.dp,
          color = if (active) tint.copy(alpha = 0.45f) else PulseOutlineVariant.copy(alpha = 0.28f),
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
        .testTag(testTag),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(24.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
      ),
      color = PulseOnSurfaceVariant,
    )
  }
}

@Composable
fun CategoryBadge(
  text: String,
  accentColor: Color = PulseTertiary,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(PulseSurfaceContainerLowest.copy(alpha = 0.85f))
      .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
      .padding(horizontal = 12.dp, vertical = 5.dp),
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
      ),
      color = accentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

fun shareArticle(context: Context, article: NewsArticle) {
  val shareText = "${article.fullTitle}\n\n${article.summary}\n\n— Read on PulseWire"
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, article.fullTitle)
    putExtra(Intent.EXTRA_TEXT, shareText)
  }
  context.startActivity(Intent.createChooser(intent, "Share Story"))
}

fun formatDuration(seconds: Int): String {
  val clamped = seconds.coerceAtLeast(0)
  val mins = clamped / 60
  val secs = clamped % 60
  return "%02d:%02d".format(mins, secs)
}

@Composable
fun MiniAudioPlayerBar(
  article: NewsArticle,
  isPlaying: Boolean,
  positionSeconds: Int,
  durationSeconds: Int,
  onTogglePlayPause: () -> Unit,
  onOpenPlayer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .widthIn(max = 420.dp)
      .fillMaxWidth()
      .clip(RoundedCornerShape(50))
      .background(PulseGlassNav)
      .border(1.dp, PulsePrimary.copy(alpha = 0.35f), RoundedCornerShape(50))
      .clickable(onClick = onOpenPlayer)
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .testTag("mini_audio_player_bar"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(PulsePrimary.copy(alpha = 0.18f)),
    ) {
      Icon(
        imageVector = Icons.Filled.GraphicEq,
        contentDescription = null,
        tint = PulsePrimary,
        modifier = Modifier.size(18.dp),
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
      Text(
        text = article.shortTitle,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
        color = PulseOnSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${formatDuration(positionSeconds)} / ${formatDuration(durationSeconds)} • ${article.sourceName}",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
        color = PulseOnSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(PulsePrimary)
        .clickable(onClick = onTogglePlayPause)
        .testTag("mini_audio_play_pause"),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        contentDescription = if (isPlaying) "Pause" else "Play",
        tint = PulseOnPrimary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
