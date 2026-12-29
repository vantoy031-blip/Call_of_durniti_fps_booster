package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.OptimizerUiState
import com.example.ui.components.GamingCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.appString
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
  state: OptimizerUiState,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectRefreshRate: (Activity, Int) -> Unit,
  onRestoreRefreshRate: (Activity) -> Unit,
  onSelectPollingInterval: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activity = LocalContext.current as? Activity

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
      item {
        Column {
          Text(
            text = appString(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
          )
          Text(
            text = appString(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Language Switcher (English & Bengali)
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.settings_language_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OptionChipButton(
              label = appString(R.string.settings_language_en),
              selected = state.preferences.language == AppLanguage.ENGLISH,
              onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
              modifier = Modifier
                .weight(1f)
                .testTag("lang_en_button"),
            )
            OptionChipButton(
              label = appString(R.string.settings_language_bn),
              selected = state.preferences.language == AppLanguage.BENGALI,
              onClick = { onSelectLanguage(AppLanguage.BENGALI) },
              modifier = Modifier
                .weight(1f)
                .testTag("lang_bn_button"),
            )
          }
        }
      }

      // In-App Display Mode Preference + Restore
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.settings_refresh_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = appString(R.string.settings_refresh_note),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OptionChipButton(
              label = appString(R.string.settings_refresh_auto),
              selected = state.preferences.preferredRefreshHz == 0,
              onClick = { if (activity != null) onSelectRefreshRate(activity, 0) },
              modifier = Modifier
                .weight(1.2f)
                .testTag("pref_hz_auto"),
            )
            state.displayInfo.availableRefreshTiers.take(3).forEach { hz ->
              OptionChipButton(
                label = "${hz}Hz",
                selected = state.preferences.preferredRefreshHz == hz,
                onClick = { if (activity != null) onSelectRefreshRate(activity, hz) },
                modifier = Modifier
                  .weight(0.9f)
                  .testTag("pref_hz_$hz"),
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = { if (activity != null) onRestoreRefreshRate(activity) },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("restore_display_mode_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ObsidianBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
          ) {
            Icon(
              imageVector = Icons.Rounded.Restore,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = appString(R.string.settings_restore_default),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // Telemetry Refresh Interval
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.settings_polling_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Update,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OptionChipButton(
              label = appString(R.string.settings_polling_fast),
              selected = state.preferences.pollingIntervalMs == 1000L,
              onClick = { onSelectPollingInterval(1000L) },
              modifier = Modifier.weight(1f),
            )
            OptionChipButton(
              label = appString(R.string.settings_polling_balanced),
              selected = state.preferences.pollingIntervalMs == 1500L,
              onClick = { onSelectPollingInterval(1500L) },
              modifier = Modifier.weight(1f),
            )
            OptionChipButton(
              label = appString(R.string.settings_polling_eco),
              selected = state.preferences.pollingIntervalMs == 3000L,
              onClick = { onSelectPollingInterval(3000L) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Target Device Profile
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.settings_device_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Smartphone,
                contentDescription = null,
                tint = if (state.deviceIdentity.isMotorolaEdge60Fusion) StatusOptimal else NeonCyan,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (state.deviceIdentity.isMotorolaEdge60Fusion) {
            StatusPill(
              text = appString(R.string.settings_device_moto_match),
              accentColor = StatusOptimal,
            )
          } else {
            Text(
              text = appString(
                R.string.settings_device_other_fmt,
                state.deviceIdentity.manufacturer,
                state.deviceIdentity.model,
              ),
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = appString(
              R.string.settings_device_android_fmt,
              state.deviceIdentity.androidRelease,
              state.deviceIdentity.sdkInt,
            ),
            fontFamily = JetBrainsMonoFont,
            fontSize = 11.5.sp,
            color = TextSecondary,
          )
        }
      }

      // Offline & Zero-Permission Design Card
      item {
        GamingCard {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = StatusOptimal,
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = appString(R.string.settings_privacy_title),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = appString(R.string.settings_privacy_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = appString(R.string.settings_version_fmt, BuildConfig.VERSION_NAME),
            fontFamily = JetBrainsMonoFont,
            fontSize = 10.5.sp,
            color = TextMuted,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun OptionChipButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 48.dp),
    shape = RoundedCornerShape(12.dp),
    color = if (selected) NeonCyan.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color(0xFF0A111D),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) NeonCyan else ObsidianBorder,
    ),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontSize = 12.sp,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (selected) NeonCyan else TextSecondary,
        maxLines = 1,
      )
    }
  }
}
