package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.OptimizerUiState
import com.example.ui.components.GamingCard
import com.example.ui.components.LinearTelemetryBar
import com.example.ui.components.RefreshRateHeroGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.appString
import com.example.ui.theme.ChakraPetchFont
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.formatBytes
import com.example.ui.util.readinessColor
import com.example.ui.util.readinessLabel
import com.example.ui.util.thermalColor
import com.example.ui.util.thermalLabel

@Composable
fun DashboardScreen(
  state: OptimizerUiState,
  onLaunchGame: () -> Unit,
  onPinShortcut: (String) -> Unit,
  onOpenDisplaySettings: () -> Unit,
  onSelectRefreshTier: (Activity, Int) -> Unit,
  onToggleLanguage: () -> Unit,
  onNavigateToMonitor: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activity = context as? Activity
  val shortcutLabel = appString(R.string.shortcut_call_of_durniti)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Gaming Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = appString(R.string.brand_title),
              fontFamily = ChakraPetchFont,
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
              color = TextPrimary,
              letterSpacing = 1.sp,
            )
            Text(
              text = appString(R.string.brand_subtitle),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = NeonCyan.copy(alpha = 0.85f),
            )
          }

          Surface(
            onClick = onToggleLanguage,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("language_toggle_button"),
            shape = RoundedCornerShape(14.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, ObsidianBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = if (state.preferences.language == AppLanguage.ENGLISH) "বাংলা" else "EN",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = NeonCyan,
              )
            }
          }
        }
      }

      // Hero Display Refresh Rate Gauge Card
      item {
        GamingCard(highlighted = true) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = appString(R.string.dashboard_display_cap),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            StatusPill(
              text = appString(R.string.dashboard_max_supported, state.displayInfo.maxSupportedHz),
              accentColor = if (state.displayInfo.maxSupportedHz >= 120) NeonCyan else ElectricBlue,
              leadingIcon = Icons.Rounded.Speed,
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            RefreshRateHeroGauge(
              currentHz = state.displayInfo.currentRefreshRateHz,
              maxHz = state.displayInfo.maxSupportedHz,
              availableTiers = state.displayInfo.availableRefreshTiers,
              resolutionText = state.displayInfo.resolutionText,
            )
          }

          // Supported Refresh Tier Selector (real device modes only)
          val tiers = state.displayInfo.availableRefreshTiers
          if (tiers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              tiers.take(4).forEach { hz ->
                val isSelected = state.preferences.preferredRefreshHz == hz ||
                  (state.preferences.preferredRefreshHz == 0 &&
                    kotlin.math.abs(state.displayInfo.currentRefreshRateHz - hz) <= 4f)
                RefreshTierChip(
                  hz = hz,
                  selected = isSelected,
                  onClick = {
                    if (activity != null) {
                      onSelectRefreshTier(activity, hz)
                    }
                  },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("refresh_tier_${hz}_chip"),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = appString(R.string.dashboard_android_limit_short),
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedButton(
            onClick = onOpenDisplaySettings,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("open_display_settings_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
          ) {
            Icon(
              imageVector = Icons.Rounded.DisplaySettings,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = appString(R.string.dashboard_open_display_settings),
              style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }

      // Dedicated Call of Durniti Game Launcher Card
      item {
        CallOfDurnitiBannerCard(
          isChromeInstalled = state.isChromeInstalled,
          onLaunchGame = onLaunchGame,
          onPinShortcut = { onPinShortcut(shortcutLabel) },
        )
      }

      // Live Telemetry Summary Grid (2x2)
      item {
        SectionHeader(title = appString(R.string.nav_monitor))
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickTelemetryTile(
              title = appString(R.string.metric_ram_title),
              value = "${state.ramInfo.usagePercent}%",
              subtitle = appString(R.string.metric_ram_avail_fmt, formatBytes(state.ramInfo.availableBytes)),
              accent = if (state.ramInfo.usagePercent >= 85) StatusWarning else NeonCyan,
              progress = state.ramInfo.usagePercent / 100f,
              icon = Icons.Rounded.Memory,
              onClick = onNavigateToMonitor,
              modifier = Modifier
                .weight(1f)
                .testTag("tile_ram"),
            )
            val tColor = thermalColor(state.thermalInfo.level)
            QuickTelemetryTile(
              title = appString(R.string.metric_thermal_title),
              value = thermalLabel(state.thermalInfo.level),
              subtitle = state.batteryInfo.temperatureCelsius?.let {
                appString(R.string.monitor_battery_temp_fmt, it)
              } ?: appString(R.string.monitor_temp_unavailable),
              accent = tColor,
              progress = null,
              icon = Icons.Rounded.Thermostat,
              onClick = onNavigateToMonitor,
              modifier = Modifier
                .weight(1f)
                .testTag("tile_thermal"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val bAccent = when {
              state.batteryInfo.isCharging -> StatusOptimal
              state.batteryInfo.levelPercent <= 20 -> StatusWarning
              else -> ElectricBlue
            }
            QuickTelemetryTile(
              title = appString(R.string.metric_battery_title),
              value = "${state.batteryInfo.levelPercent}%",
              subtitle = if (state.batteryInfo.isCharging) {
                appString(R.string.metric_battery_charging)
              } else {
                state.batteryInfo.voltageMv?.let {
                  appString(R.string.monitor_voltage_fmt, it)
                } ?: appString(R.string.monitor_power_save_off)
              },
              accent = bAccent,
              progress = state.batteryInfo.levelPercent / 100f,
              icon = if (state.batteryInfo.isCharging) Icons.Rounded.BatteryChargingFull
              else Icons.Rounded.BatteryStd,
              onClick = onNavigateToMonitor,
              modifier = Modifier
                .weight(1f)
                .testTag("tile_battery"),
            )
            val rColor = readinessColor(state.readiness.statusTier)
            QuickTelemetryTile(
              title = appString(R.string.metric_readiness_title),
              value = "${state.readiness.scorePercent}",
              subtitle = readinessLabel(state.readiness.statusTier),
              accent = rColor,
              progress = state.readiness.scorePercent / 100f,
              icon = Icons.Rounded.VerifiedUser,
              onClick = onNavigateToMonitor,
              modifier = Modifier
                .weight(1f)
                .testTag("tile_readiness"),
            )
          }
        }
      }

      // Honest Game FPS Availability Card
      item {
        GamingCard(
          modifier = Modifier.testTag("game_fps_honesty_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = StatusWarning,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = appString(R.string.game_fps_status_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
            }
            StatusPill(
              text = appString(R.string.badge_display_hz_only),
              accentColor = StatusWarning,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = appString(R.string.game_fps_status_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun RefreshTierChip(
  hz: Int,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor = if (selected) NeonCyan.copy(alpha = 0.16f) else Color(0xFF0A111D)
  val borderColor = if (selected) NeonCyan else ObsidianBorder
  val textColor = if (selected) NeonCyan else TextSecondary

  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 48.dp),
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = "${hz} Hz",
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = textColor,
      )
    }
  }
}

@Composable
private fun CallOfDurnitiBannerCard(
  isChromeInstalled: Boolean,
  onLaunchGame: () -> Unit,
  onPinShortcut: () -> Unit,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_game_banner)
  } else {
    null
  }
  val cdBanner = appString(R.string.cd_game_banner)

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .border(
        width = 1.dp,
        brush = Brush.linearGradient(
          listOf(NeonCyan.copy(alpha = 0.7f), ElectricBlue.copy(alpha = 0.45f))
        ),
        shape = RoundedCornerShape(22.dp),
      )
      .background(ObsidianCard)
  ) {
    AsyncImage(
      model = R.drawable.img_game_banner,
      contentDescription = cdBanner,
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .matchParentSize(),
    )

    // Dark readability scrim gradient
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              ObsidianVoid.copy(alpha = 0.94f),
              ObsidianVoid.copy(alpha = 0.78f),
              ObsidianVoid.copy(alpha = 0.35f),
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      StatusPill(
        text = if (isChromeInstalled) {
          appString(R.string.dashboard_chrome_detected)
        } else {
          appString(R.string.dashboard_browser_fallback)
        },
        accentColor = if (isChromeInstalled) StatusOptimal else StatusWarning,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = appString(R.string.dashboard_game_title),
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = TextPrimary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = appString(R.string.dashboard_game_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
      Text(
        text = "callofdurniti.com",
        fontFamily = JetBrainsMonoFont,
        fontSize = 11.sp,
        color = NeonCyan.copy(alpha = 0.9f),
        modifier = Modifier.padding(top = 2.dp),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onLaunchGame,
          modifier = Modifier
            .weight(1.3f)
            .heightIn(min = 48.dp)
            .testTag("launch_game_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NeonCyan,
            contentColor = ObsidianVoid,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = appString(R.string.dashboard_launch_button),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }

        OutlinedButton(
          onClick = onPinShortcut,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("pin_shortcut_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.45f)),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ObsidianVoid.copy(alpha = 0.5f),
            contentColor = TextPrimary,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddToHomeScreen,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = appString(R.string.dashboard_pin_shortcut),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun QuickTelemetryTile(
  title: String,
  value: String,
  subtitle: String,
  accent: Color,
  progress: Float?,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
    color = ObsidianCard,
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = value,
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        fontFamily = JetBrainsMonoFont,
        fontSize = 10.5.sp,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (progress != null) {
        Spacer(modifier = Modifier.height(8.dp))
        LinearTelemetryBar(progress = progress, color = accent, height = 5.dp)
      }
    }
  }
}
