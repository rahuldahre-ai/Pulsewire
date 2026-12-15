package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PulseWireCatalog
import com.example.ui.PulseWireUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ImageDecodeTier
import com.example.ui.components.PulseWireAsyncImage
import com.example.ui.components.PulseWireTopBar
import com.example.ui.theme.PulseError
import com.example.ui.theme.PulseOnPrimary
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  uiState: PulseWireUiState,
  onSearchClick: () -> Unit,
  onOpenSavedStories: () -> Unit,
  onToggleBeat: (String) -> Unit,
  onToggleBreakingAlerts: (Boolean) -> Unit,
  onToggleDailyBrief: (Boolean) -> Unit,
  onToggleAudioAutoPlay: (Boolean) -> Unit,
  onUpdateProfile: (String, String, String) -> Unit,
  onSignOut: () -> Unit,
  onSignBackIn: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditDialog by remember { mutableStateOf(false) }
  var showManageBeatsDialog by remember { mutableStateOf(false) }
  var showSubscriptionDialog by remember { mutableStateOf(false) }
  var showSecurityDialog by remember { mutableStateOf(false) }
  var showSignOutConfirm by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PulseSurfaceContainerLowest)
  ) {
    PulseWireTopBar(onSearchClick = onSearchClick)

    if (uiState.isSignedOut) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 132.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PulseSurfaceContainer)
            .border(1.dp, PulseOutlineVariant.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = "Signed Out",
            style = MaterialTheme.typography.headlineSmall,
            color = PulseOnSurface,
          )
          Text(
            text = "Your saved stories and preferences remain safely cached on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = PulseOnSurfaceVariant,
          )
          Button(
            onClick = onSignBackIn,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
              containerColor = PulsePrimaryContainer,
              contentColor = PulseOnSurface,
            ),
          ) {
            Text("Sign In as ${uiState.userProfile.name}")
          }
        }
      }
    } else {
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
        verticalArrangement = Arrangement.spacedBy(26.dp),
      ) {
        // Identity Block
        item(key = "identity_block", contentType = "identity") {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(PulseSurfaceContainer)
              .border(1.dp, PulseOutlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              PulseWireAsyncImage(
                imageUrl = uiState.userProfile.avatarUrl,
                contentDescription = "${uiState.userProfile.name} portrait",
                contentScale = ContentScale.Crop,
                decodeTier = ImageDecodeTier.AVATAR,
                modifier = Modifier
                  .size(64.dp)
                  .clip(CircleShape)
                  .border(2.dp, PulsePrimary.copy(alpha = 0.45f), CircleShape),
              )

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = uiState.userProfile.name,
                    style = MaterialTheme.typography.headlineSmall.copy(
                      fontSize = 21.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                    color = PulseOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  CategoryBadge(
                    text = uiState.userProfile.planLabel,
                    accentColor = PulseTertiary,
                  )
                }
                Text(
                  text = "${uiState.userProfile.handle} • ${uiState.userProfile.city}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = PulseOnSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(PulseSurfaceContainerHighest)
                  .clickable { showEditDialog = true }
                  .padding(horizontal = 16.dp, vertical = 9.dp)
                  .testTag("profile_edit_button"),
              ) {
                Text(
                  text = "Edit",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                  color = PulseOnSurface,
                )
              }
            }

            // Reader Metrics
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              MetricCard(
                value = "${uiState.savedIds.size}",
                label = "Saved",
                valueColor = PulseOnSurface,
                onClick = onOpenSavedStories,
                modifier = Modifier
                  .weight(1f)
                  .testTag("profile_metric_saved"),
              )
              MetricCard(
                value = "${uiState.totalReadCount}",
                label = "Read",
                valueColor = PulseOnSurface,
                onClick = null,
                modifier = Modifier.weight(1f),
              )
              MetricCard(
                value = "${uiState.userProfile.streakDays}d",
                label = "Streak",
                valueColor = PulsePrimary,
                onClick = null,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        // Followed Beats
        item(key = "followed_beats", contentType = "beats") {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.followed_beats),
                style = MaterialTheme.typography.titleLarge,
                color = PulseOnSurface,
              )
              Text(
                text = "Manage",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = PulsePrimary,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { showManageBeatsDialog = true }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("profile_manage_beats_button"),
              )
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              uiState.followedBeats.forEachIndexed { idx, beat ->
                val isPrimaryChip = idx == 0
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isPrimaryChip) PulsePrimary else PulseSurfaceContainerHighest)
                    .clickable { showManageBeatsDialog = true }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                  Text(
                    text = beat,
                    style = MaterialTheme.typography.labelLarge.copy(
                      fontSize = 12.sp,
                      fontWeight = if (isPrimaryChip) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (isPrimaryChip) PulseOnPrimary else PulseOnSurface,
                  )
                }
              }
            }
          }
        }

        // Briefings & Alerts
        item(key = "briefings_alerts", contentType = "toggles") {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.briefings_alerts),
              style = MaterialTheme.typography.titleLarge,
              color = PulseOnSurface,
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PulseSurfaceContainer)
                .border(1.dp, PulseOutlineVariant.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
            ) {
              PreferenceToggleRow(
                icon = Icons.Filled.Bolt,
                iconTint = PulsePrimary,
                iconContainer = PulsePrimary.copy(alpha = 0.16f),
                title = "Breaking News Alerts",
                subtitle = "Real-time dispatches on followed beats",
                checked = uiState.breakingAlerts,
                testTag = "toggle_breaking_alerts",
                onCheckedChange = onToggleBreakingAlerts,
              )
              HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f))
              PreferenceToggleRow(
                icon = Icons.Filled.WbTwilight,
                iconTint = PulseTertiary,
                iconContainer = PulseTertiary.copy(alpha = 0.16f),
                title = "Daily 5-Minute Brief",
                subtitle = "Delivered at 7:00 AM local time",
                checked = uiState.dailyBrief,
                testTag = "toggle_daily_brief",
                onCheckedChange = onToggleDailyBrief,
              )
              HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f))
              PreferenceToggleRow(
                icon = Icons.Filled.Podcasts,
                iconTint = PulseOnSurfaceVariant,
                iconContainer = PulseSurfaceContainerHighest,
                title = "Audio Auto-Play",
                subtitle = "Stream narrated briefs on feed open",
                checked = uiState.audioAutoPlay,
                testTag = "toggle_audio_autoplay",
                onCheckedChange = onToggleAudioAutoPlay,
              )
            }
          }
        }

        // Account Settings
        item(key = "account_settings", contentType = "account") {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.account),
              style = MaterialTheme.typography.titleLarge,
              color = PulseOnSurface,
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PulseSurfaceContainer)
                .border(1.dp, PulseOutlineVariant.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
            ) {
              AccountNavigationRow(
                icon = Icons.Filled.WorkspacePremium,
                iconTint = PulsePrimary,
                title = "Subscription",
                subtitle = uiState.userProfile.planRenewal,
                testTag = "account_subscription_row",
                onClick = { showSubscriptionDialog = true },
              )
              HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f))
              AccountNavigationRow(
                icon = Icons.Filled.Shield,
                iconTint = PulseOnSurfaceVariant,
                title = "Email & Security",
                subtitle = uiState.userProfile.email,
                testTag = "account_security_row",
                onClick = { showSecurityDialog = true },
              )
              HorizontalDivider(color = PulseOutlineVariant.copy(alpha = 0.16f))
              AccountNavigationRow(
                icon = Icons.Filled.DownloadForOffline,
                iconTint = PulseOnSurfaceVariant,
                title = "Offline Archive",
                subtitle = "${uiState.offlineIds.size} stories cached • ${uiState.cachedSizeMb} MB",
                testTag = "account_offline_archive_row",
                onClick = onOpenSavedStories,
              )
            }
          }
        }

        // Isolated Destructive Action
        item(key = "sign_out_action", contentType = "sign_out") {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(50))
              .background(PulseSurfaceContainerHigh)
              .border(1.dp, PulseError.copy(alpha = 0.30f), RoundedCornerShape(50))
              .clickable { showSignOutConfirm = true }
              .padding(vertical = 15.dp)
              .testTag("profile_sign_out_button"),
          ) {
            Text(
              text = stringResource(R.string.sign_out),
              style = MaterialTheme.typography.labelLarge,
              color = PulseError,
            )
          }
        }
      }
    }
  }

  if (showEditDialog) {
    var nameInput by remember(uiState.userProfile.name) { mutableStateOf(uiState.userProfile.name) }
    var handleInput by remember(uiState.userProfile.handle) { mutableStateOf(uiState.userProfile.handle) }
    var cityInput by remember(uiState.userProfile.city) { mutableStateOf(uiState.userProfile.city) }

    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      containerColor = PulseSurfaceContainer,
      title = { Text("Edit Profile", color = PulseOnSurface) },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Display Name") },
            singleLine = true,
          )
          OutlinedTextField(
            value = handleInput,
            onValueChange = { handleInput = it },
            label = { Text("Handle") },
            singleLine = true,
          )
          OutlinedTextField(
            value = cityInput,
            onValueChange = { cityInput = it },
            label = { Text("City") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateProfile(nameInput, handleInput, cityInput)
            showEditDialog = false
          }
        ) {
          Text("Save", color = PulsePrimary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditDialog = false }) {
          Text("Cancel", color = PulseOnSurfaceVariant)
        }
      },
    )
  }

  if (showManageBeatsDialog) {
    AlertDialog(
      onDismissRequest = { showManageBeatsDialog = false },
      containerColor = PulseSurfaceContainer,
      title = { Text("Followed Beats", color = PulseOnSurface) },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Choose topics prioritized in your breaking alerts and briefings.",
            style = MaterialTheme.typography.bodySmall,
            color = PulseOnSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          PulseWireCatalog.allAvailableBeats.forEach { beat ->
            val selected = beat in uiState.followedBeats
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) PulsePrimary.copy(alpha = 0.16f) else PulseSurfaceContainerHigh)
                .clickable { onToggleBeat(beat) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = beat,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) PulsePrimary else PulseOnSurface,
              )
              if (selected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Selected",
                  tint = PulsePrimary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showManageBeatsDialog = false }) {
          Text("Done", color = PulsePrimary)
        }
      },
    )
  }

  if (showSubscriptionDialog) {
    AlertDialog(
      onDismissRequest = { showSubscriptionDialog = false },
      containerColor = PulseSurfaceContainer,
      title = { Text("PulseWire Pro Brief", color = PulseOnSurface) },
      text = {
        Text(
          text = "Your annual Pro Brief membership is active and renews on Jan 14. Includes unlimited audio briefings, full deep-dive archives, and offline sync.",
          style = MaterialTheme.typography.bodyMedium,
          color = PulseOnSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(onClick = { showSubscriptionDialog = false }) {
          Text("Close", color = PulsePrimary)
        }
      },
    )
  }

  if (showSecurityDialog) {
    AlertDialog(
      onDismissRequest = { showSecurityDialog = false },
      containerColor = PulseSurfaceContainer,
      title = { Text("Email & Security", color = PulseOnSurface) },
      text = {
        Text(
          text = "Signed in with ${uiState.userProfile.email}. Two-factor passkey verification is enabled for this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = PulseOnSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(onClick = { showSecurityDialog = false }) {
          Text("Done", color = PulsePrimary)
        }
      },
    )
  }

  if (showSignOutConfirm) {
    AlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      containerColor = PulseSurfaceContainer,
      title = { Text("Sign Out?", color = PulseOnSurface) },
      text = {
        Text(
          text = "Your cached articles will remain available on this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = PulseOnSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutConfirm = false
            onSignOut()
          }
        ) {
          Text("Sign Out", color = PulseError)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutConfirm = false }) {
          Text("Cancel", color = PulseOnSurfaceVariant)
        }
      },
    )
  }
}

@Composable
private fun MetricCard(
  value: String,
  label: String,
  valueColor: Color,
  onClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(PulseSurfaceContainerHigh)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge.copy(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
      ),
      color = valueColor,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = PulseOnSurfaceVariant,
    )
  }
}

@Composable
private fun PreferenceToggleRow(
  icon: ImageVector,
  iconTint: Color,
  iconContainer: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  val trackColor by animateColorAsState(
    targetValue = if (checked) PulsePrimary else PulseSurfaceContainerHighest,
    label = "trackColor",
  )
  val thumbColor by animateColorAsState(
    targetValue = if (checked) PulseOnPrimary else PulseOnSurfaceVariant,
    label = "thumbColor",
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(16.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(iconContainer),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = PulseOnSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = PulseOnSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    Box(
      modifier = Modifier
        .size(width = 48.dp, height = 28.dp)
        .clip(RoundedCornerShape(50))
        .background(trackColor)
        .padding(4.dp),
      contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(thumbColor)
      )
    }
  }
}

@Composable
private fun AccountNavigationRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(16.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = PulseOnSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = PulseOnSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Icon(
      imageVector = Icons.Filled.ChevronRight,
      contentDescription = null,
      tint = PulseOnSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
  }
}
