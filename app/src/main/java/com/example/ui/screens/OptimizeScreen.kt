package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.OptimizationChecklistId
import com.example.ui.OptimizerUiState
import com.example.ui.components.GamingCard
import com.example.ui.components.LinearTelemetryBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.appString
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OptimizeScreen(
  state: OptimizerUiState,
  onToggleChecklist: (OptimizationChecklistId) -> Unit,
  onCopyChromeFlag: (String, String) -> Unit,
  onOpenDisplaySettings: () -> Unit,
  onOpenChromeAppInfo: () -> Unit,
  onOpenBatterySaver: () -> Unit,
  onOpenStorage: () -> Unit,
  onOpenDeveloperOptions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedKeys = state.preferences.completedChecklistKeys
  val total = OptimizationChecklistId.entries.size
  val completedCount = completedKeys.size.coerceAtMost(total)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column {
          Text(
            text = appString(R.string.optimize_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
          )
          Text(
            text = appString(R.string.optimize_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Checklist progress overview
      item {
        GamingCard(highlighted = true) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = appString(R.string.optimize_section_checklist),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            StatusPill(
              text = appString(R.string.optimize_progress_fmt, completedCount, total),
              accentColor = if (completedCount == total) StatusOptimal else NeonCyan,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          LinearTelemetryBar(
            progress = if (total > 0) completedCount.toFloat() / total else 0f,
            color = if (completedCount == total) StatusOptimal else NeonCyan,
            height = 8.dp,
          )
        }
      }

      // Interactive Checklist Items
      items(OptimizationChecklistId.entries, key = { it.key }) { item ->
        val isChecked = item.key in completedKeys
        val (titleRes, descRes) = checklistStrings(item)
        ChecklistItemCard(
          title = appString(titleRes),
          description = appString(descRes),
          flagUrl = item.chromeFlagUrl,
          checked = isChecked,
          onToggle = { onToggleChecklist(item) },
          onCopyFlag = { url -> onCopyChromeFlag(item.key, url) },
          testTag = "checklist_${item.key}",
        )
      }

      // Android System Setting Shortcuts
      item {
        Spacer(modifier = Modifier.height(4.dp))
        SectionHeader(title = appString(R.string.optimize_section_shortcuts))
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ShortcutRowCard(
            title = appString(R.string.shortcut_display_title),
            subtitle = appString(R.string.shortcut_display_desc),
            icon = Icons.Rounded.DisplaySettings,
            accent = NeonCyan,
            onClick = onOpenDisplaySettings,
            testTag = "shortcut_display",
          )
          ShortcutRowCard(
            title = appString(R.string.shortcut_chrome_title),
            subtitle = appString(R.string.shortcut_chrome_desc),
            icon = Icons.Rounded.Public,
            accent = ElectricBlue,
            onClick = onOpenChromeAppInfo,
            testTag = "shortcut_chrome",
          )
          ShortcutRowCard(
            title = appString(R.string.shortcut_battery_title),
            subtitle = appString(R.string.shortcut_battery_desc),
            icon = Icons.Rounded.BatterySaver,
            accent = StatusOptimal,
            onClick = onOpenBatterySaver,
            testTag = "shortcut_battery",
          )
          ShortcutRowCard(
            title = appString(R.string.shortcut_storage_title),
            subtitle = appString(R.string.shortcut_storage_desc),
            icon = Icons.Rounded.Storage,
            accent = NeonCyan,
            onClick = onOpenStorage,
            testTag = "shortcut_storage",
          )
          ShortcutRowCard(
            title = appString(R.string.shortcut_dev_title),
            subtitle = appString(R.string.shortcut_dev_desc),
            icon = Icons.Rounded.DeveloperMode,
            accent = ElectricBlue,
            onClick = onOpenDeveloperOptions,
            testTag = "shortcut_developer",
          )
        }
      }

      // Transparency & Safety Card
      item {
        Spacer(modifier = Modifier.height(4.dp))
        GamingCard {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = StatusOptimal,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = appString(R.string.safety_title),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = appString(R.string.safety_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

private fun checklistStrings(id: OptimizationChecklistId): Pair<Int, Int> = when (id) {
  OptimizationChecklistId.DISPLAY_HIGH_REFRESH ->
    R.string.check_display_title to R.string.check_display_desc
  OptimizationChecklistId.CHROME_GPU_BLOCKLIST ->
    R.string.check_gpu_blocklist_title to R.string.check_gpu_blocklist_desc
  OptimizationChecklistId.CHROME_GPU_RASTER ->
    R.string.check_gpu_raster_title to R.string.check_gpu_raster_desc
  OptimizationChecklistId.CHROME_BATTERY_UNRESTRICTED ->
    R.string.check_chrome_battery_title to R.string.check_chrome_battery_desc
  OptimizationChecklistId.BATTERY_SAVER_OFF ->
    R.string.check_battery_saver_title to R.string.check_battery_saver_desc
  OptimizationChecklistId.FREE_STORAGE ->
    R.string.check_storage_title to R.string.check_storage_desc
}

@Composable
private fun ChecklistItemCard(
  title: String,
  description: String,
  flagUrl: String?,
  checked: Boolean,
  onToggle: () -> Unit,
  onCopyFlag: (String) -> Unit,
  testTag: String,
) {
  val cd = appString(if (checked) R.string.cd_checked else R.string.cd_unchecked)

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggle)
      .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    color = ObsidianCard,
    border = BorderStroke(
      1.dp,
      if (checked) StatusOptimal.copy(alpha = 0.55f) else ObsidianBorder,
    ),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
          contentDescription = cd,
          tint = if (checked) StatusOptimal else TextMuted,
          modifier = Modifier
            .padding(top = 2.dp)
            .size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (checked) StatusOptimal else TextPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      if (flagUrl != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = flagUrl,
            fontFamily = JetBrainsMonoFont,
            fontSize = 10.sp,
            color = NeonCyan.copy(alpha = 0.85f),
            modifier = Modifier
              .weight(1f)
              .padding(end = 8.dp),
          )
          OutlinedButton(
            onClick = { onCopyFlag(flagUrl) },
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = appString(R.string.optimize_copy_flag),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShortcutRowCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = ObsidianCard,
    border = BorderStroke(1.dp, ObsidianBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        modifier = Modifier.size(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = TextSecondary,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = TextMuted,
      )
    }
  }
}
