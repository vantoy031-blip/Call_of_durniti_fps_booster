package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.OptimizerUiState
import com.example.ui.components.FrameStabilityGraph
import com.example.ui.components.GamingCard
import com.example.ui.components.LinearTelemetryBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.appString
import com.example.ui.theme.ChakraPetchFont
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.formatBytes
import com.example.ui.util.thermalColor
import com.example.ui.util.thermalLabel
import java.util.Locale

@Composable
fun MonitorScreen(
  state: OptimizerUiState,
  onToggleProbe: () -> Unit,
  onResetProbe: () -> Unit,
  modifier: Modifier = Modifier,
) {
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
            text = appString(R.string.monitor_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
          )
          Text(
            text = appString(R.string.monitor_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Frame-Time Stability Visualizer (clearly labeled in-app probe, NOT game FPS)
      item {
        GamingCard(highlighted = true) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = appString(R.string.monitor_frame_title),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
            StatusPill(
              text = appString(R.string.monitor_frame_stability_fmt, state.frameStability.stabilityPercent),
              accentColor = when {
                state.frameStability.stabilityPercent >= 88 -> StatusOptimal
                state.frameStability.stabilityPercent >= 70 -> StatusWarning
                else -> StatusCritical
              },
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          StatusPill(
            text = appString(R.string.monitor_frame_disclaimer),
            accentColor = StatusWarning,
          )
          Spacer(modifier = Modifier.height(12.dp))

          FrameStabilityGraph(snapshot = state.frameStability)

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatCell(
              label = appString(R.string.monitor_frame_avg),
              value = if (state.frameStability.averageFrameTimeMs > 0f) {
                String.format(Locale.US, "%.1f ms", state.frameStability.averageFrameTimeMs)
              } else "--",
              modifier = Modifier.weight(1f),
            )
            StatCell(
              label = appString(R.string.monitor_frame_budget),
              value = String.format(Locale.US, "%.1f ms", state.frameStability.targetBudgetMs),
              valueColor = StatusOptimal,
              modifier = Modifier.weight(1f),
            )
            StatCell(
              label = appString(R.string.monitor_frame_jitter),
              value = if (state.frameStability.totalFramesCount > 0) {
                String.format(Locale.US, "%.1f ms", state.frameStability.jitterMs)
              } else "--",
              modifier = Modifier.weight(1f),
            )
            StatCell(
              label = appString(R.string.monitor_frame_jank),
              value = "${state.frameStability.jankPercent}%",
              valueColor = if (state.frameStability.jankPercent > 10) StatusWarning else NeonCyan,
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onToggleProbe,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("toggle_probe_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (state.frameStability.isMonitoring) ElectricBlue else NeonCyan,
                contentColor = if (state.frameStability.isMonitoring) TextPrimary else ObsidianVoid,
              ),
            ) {
              Icon(
                imageVector = if (state.frameStability.isMonitoring) Icons.Rounded.Pause
                else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = appString(
                  if (state.frameStability.isMonitoring) R.string.monitor_probe_pause
                  else R.string.monitor_probe_resume
                ),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            OutlinedButton(
              onClick = onResetProbe,
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("reset_probe_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ObsidianBorder),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = appString(R.string.monitor_probe_reset),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      // RAM Monitor Card
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.monitor_ram_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Text(
              text = "${state.ramInfo.usagePercent}%",
              fontFamily = ChakraPetchFont,
              fontWeight = FontWeight.Bold,
              fontSize = 36.sp,
              color = TextPrimary,
            )
            Text(
              text = appString(R.string.monitor_ram_total_fmt, formatBytes(state.ramInfo.totalBytes)),
              fontFamily = JetBrainsMonoFont,
              fontSize = 12.sp,
              color = TextSecondary,
              modifier = Modifier.padding(bottom = 6.dp),
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          LinearTelemetryBar(
            progress = state.ramInfo.usagePercent / 100f,
            color = if (state.ramInfo.usagePercent >= 85) StatusWarning else NeonCyan,
            height = 10.dp,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = appString(R.string.monitor_ram_used_fmt, formatBytes(state.ramInfo.usedBytes)),
              fontFamily = JetBrainsMonoFont,
              fontSize = 11.5.sp,
              color = TextSecondary,
            )
            Text(
              text = appString(R.string.monitor_ram_free_fmt, formatBytes(state.ramInfo.availableBytes)),
              fontFamily = JetBrainsMonoFont,
              fontSize = 11.5.sp,
              color = StatusOptimal,
            )
          }
          if (state.ramInfo.isLowMemory) {
            Spacer(modifier = Modifier.height(10.dp))
            StatusPill(
              text = appString(R.string.monitor_ram_low_warning),
              accentColor = StatusCritical,
              leadingIcon = Icons.Rounded.Warning,
            )
          }
        }
      }

      // Thermal & Battery Monitor Card
      item {
        val tColor = thermalColor(state.thermalInfo.level)
        GamingCard {
          SectionHeader(
            title = appString(R.string.monitor_thermal_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.Thermostat,
                contentDescription = null,
                tint = tColor,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = appString(R.string.metric_thermal_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = thermalLabel(state.thermalInfo.level),
                fontFamily = ChakraPetchFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = tColor,
              )
              state.thermalInfo.headroom?.let { headroom ->
                Text(
                  text = appString(R.string.monitor_headroom_fmt, headroom),
                  fontFamily = JetBrainsMonoFont,
                  fontSize = 10.5.sp,
                  color = TextSecondary,
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = appString(R.string.metric_battery_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "${state.batteryInfo.levelPercent}%",
                  fontFamily = ChakraPetchFont,
                  fontWeight = FontWeight.Bold,
                  fontSize = 24.sp,
                  color = TextPrimary,
                )
                if (state.batteryInfo.isCharging) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = StatusOptimal,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Text(
                text = state.batteryInfo.temperatureCelsius?.let {
                  appString(R.string.monitor_battery_temp_fmt, it)
                } ?: appString(R.string.monitor_temp_unavailable),
                fontFamily = JetBrainsMonoFont,
                fontSize = 11.5.sp,
                color = if ((state.batteryInfo.temperatureCelsius ?: 0f) >= 40f) StatusWarning else NeonCyan,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatusPill(
              text = appString(
                if (state.batteryInfo.isPowerSaveMode) R.string.monitor_power_save_on
                else R.string.monitor_power_save_off
              ),
              accentColor = if (state.batteryInfo.isPowerSaveMode) StatusWarning else StatusOptimal,
            )
            state.batteryInfo.voltageMv?.let { mv ->
              StatusPill(
                text = appString(R.string.monitor_voltage_fmt, mv),
                accentColor = ElectricBlue,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = appString(R.string.monitor_thermal_api_note),
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
          )
        }
      }

      // CPU & Platform Info Card
      item {
        GamingCard {
          SectionHeader(
            title = appString(R.string.monitor_cpu_title),
            trailing = {
              Icon(
                imageVector = Icons.Rounded.DeveloperBoard,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(20.dp),
              )
            },
          )
          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = state.cpuInfo.modelName.ifBlank { "ARM Platform" },
            fontFamily = ChakraPetchFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = appString(R.string.monitor_cpu_cores_fmt, state.cpuInfo.coreCount),
            fontFamily = JetBrainsMonoFont,
            fontSize = 12.sp,
            color = NeonCyan,
          )

          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.6f))
          Spacer(modifier = Modifier.height(10.dp))

          KeyValueRow(
            label = appString(R.string.monitor_cpu_hw_label),
            value = state.cpuInfo.hardware.ifBlank { "--" },
          )
          Spacer(modifier = Modifier.height(6.dp))
          KeyValueRow(
            label = appString(R.string.monitor_cpu_abi_label),
            value = state.cpuInfo.abis.ifBlank { "--" },
          )
          Spacer(modifier = Modifier.height(6.dp))
          val freqText = when {
            state.cpuInfo.currentFreqMhz != null && state.cpuInfo.maxFreqMhz != null ->
              appString(R.string.monitor_cpu_freq_fmt, state.cpuInfo.currentFreqMhz, state.cpuInfo.maxFreqMhz)
            state.cpuInfo.maxFreqMhz != null ->
              appString(R.string.monitor_cpu_max_only_fmt, state.cpuInfo.maxFreqMhz)
            else -> appString(R.string.monitor_cpu_freq_restricted)
          }
          Text(
            text = freqText,
            fontFamily = JetBrainsMonoFont,
            fontSize = 11.sp,
            color = if (state.cpuInfo.isFreqRestricted) TextMuted else NeonCyan,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun StatCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: androidx.compose.ui.graphics.Color = TextPrimary,
) {
  Column(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
      color = TextMuted,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      fontFamily = JetBrainsMonoFont,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = valueColor,
      maxLines = 1,
    )
  }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = TextMuted,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFont,
      fontSize = 11.5.sp,
      color = TextPrimary,
    )
  }
}
