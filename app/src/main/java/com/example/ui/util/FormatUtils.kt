package com.example.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.ReadinessTier
import com.example.model.ThermalLevel
import com.example.ui.i18n.appString
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import java.util.Locale
import kotlin.math.roundToInt

fun formatBytes(bytes: Long): String {
  if (bytes <= 0L) return "0 MB"
  val mb = bytes / (1024.0 * 1024.0)
  return if (mb >= 1024.0) {
    String.format(Locale.US, "%.2f GB", mb / 1024.0)
  } else {
    String.format(Locale.US, "%d MB", mb.roundToInt())
  }
}

fun formatHz(hz: Float): String {
  val rounded = hz.roundToInt()
  return if (kotlin.math.abs(hz - rounded) < 0.25f) {
    "$rounded"
  } else {
    String.format(Locale.US, "%.1f", hz)
  }
}

@Composable
fun thermalLabel(level: ThermalLevel): String = when (level) {
  ThermalLevel.NORMAL -> appString(R.string.thermal_normal)
  ThermalLevel.LIGHT -> appString(R.string.thermal_light)
  ThermalLevel.MODERATE -> appString(R.string.thermal_moderate)
  ThermalLevel.SEVERE -> appString(R.string.thermal_severe)
  ThermalLevel.CRITICAL -> appString(R.string.thermal_critical)
  ThermalLevel.EMERGENCY -> appString(R.string.thermal_emergency)
  ThermalLevel.SHUTDOWN -> appString(R.string.thermal_shutdown)
  ThermalLevel.UNKNOWN -> appString(R.string.thermal_unknown)
}

fun thermalColor(level: ThermalLevel): Color = when (level) {
  ThermalLevel.NORMAL -> StatusOptimal
  ThermalLevel.LIGHT -> NeonCyan
  ThermalLevel.MODERATE -> StatusWarning
  ThermalLevel.SEVERE,
  ThermalLevel.CRITICAL,
  ThermalLevel.EMERGENCY,
  ThermalLevel.SHUTDOWN -> StatusCritical
  ThermalLevel.UNKNOWN -> Color(0xFF9CB0C9)
}

@Composable
fun readinessLabel(tier: ReadinessTier): String = when (tier) {
  ReadinessTier.OPTIMAL -> appString(R.string.readiness_optimal)
  ReadinessTier.GOOD -> appString(R.string.readiness_good)
  ReadinessTier.CAUTION -> appString(R.string.readiness_caution)
}

fun readinessColor(tier: ReadinessTier): Color = when (tier) {
  ReadinessTier.OPTIMAL -> StatusOptimal
  ReadinessTier.GOOD -> NeonCyan
  ReadinessTier.CAUTION -> StatusWarning
}
