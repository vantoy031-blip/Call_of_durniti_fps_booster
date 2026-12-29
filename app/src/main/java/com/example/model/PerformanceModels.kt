package com.example.model

enum class AppLanguage(val code: String) {
  ENGLISH("en"),
  BENGALI("bn");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
  }
}

enum class AppTab(val route: String) {
  DASHBOARD("dashboard"),
  MONITOR("monitor"),
  OPTIMIZE("optimize"),
  SETTINGS("settings"),
}

enum class ThermalLevel {
  UNKNOWN,
  NORMAL,
  LIGHT,
  MODERATE,
  SEVERE,
  CRITICAL,
  EMERGENCY,
  SHUTDOWN,
}

data class DisplayModeOption(
  val modeId: Int,
  val widthPx: Int,
  val heightPx: Int,
  val refreshRateHz: Float,
  val roundedHz: Int,
)

data class DisplayInfo(
  val currentRefreshRateHz: Float = 60f,
  val activeModeId: Int = 0,
  val preferredModeId: Int = 0,
  val resolutionText: String = "",
  val maxSupportedHz: Int = 60,
  val availableRefreshTiers: List<Int> = listOf(60),
  val supportedModes: List<DisplayModeOption> = emptyList(),
  val isHighRefreshSupported: Boolean = false,
  val isWindowOverrideActive: Boolean = false,
)

data class CpuInfo(
  val modelName: String = "",
  val hardware: String = "",
  val coreCount: Int = 0,
  val abis: String = "",
  val currentFreqMhz: Int? = null,
  val maxFreqMhz: Int? = null,
  val isFreqRestricted: Boolean = true,
)

data class RamInfo(
  val totalBytes: Long = 0L,
  val availableBytes: Long = 0L,
  val usedBytes: Long = 0L,
  val usagePercent: Int = 0,
  val lowMemoryThresholdBytes: Long = 0L,
  val isLowMemory: Boolean = false,
)

data class BatteryInfo(
  val levelPercent: Int = 0,
  val temperatureCelsius: Float? = null,
  val voltageMv: Int? = null,
  val isCharging: Boolean = false,
  val healthCode: Int = 0,
  val isPowerSaveMode: Boolean = false,
)

data class ThermalInfo(
  val level: ThermalLevel = ThermalLevel.UNKNOWN,
  val headroom: Float? = null,
  val isApiSupported: Boolean = false,
)

data class FrameStabilitySnapshot(
  val isMonitoring: Boolean = false,
  val frameTimesMs: List<Float> = emptyList(),
  val targetBudgetMs: Float = 16.67f,
  val averageFrameTimeMs: Float = 0f,
  val maxFrameTimeMs: Float = 0f,
  val jitterMs: Float = 0f,
  val jankPercent: Int = 0,
  val droppedFramesCount: Int = 0,
  val totalFramesCount: Int = 0,
  val stabilityPercent: Int = 100,
)

data class DeviceIdentity(
  val manufacturer: String = "",
  val model: String = "",
  val device: String = "",
  val androidRelease: String = "",
  val sdkInt: Int = 0,
  val isMotorolaEdge60Fusion: Boolean = false,
)

enum class OptimizationChecklistId(val key: String, val chromeFlagUrl: String? = null) {
  DISPLAY_HIGH_REFRESH("display_high_refresh"),
  CHROME_GPU_BLOCKLIST("chrome_gpu_blocklist", "chrome://flags/#ignore-gpu-blocklist"),
  CHROME_GPU_RASTER("chrome_gpu_raster", "chrome://flags/#enable-gpu-rasterization"),
  CHROME_BATTERY_UNRESTRICTED("chrome_battery_unrestricted"),
  BATTERY_SAVER_OFF("battery_saver_off"),
  FREE_STORAGE("free_storage"),
}

data class LaunchFeedback(
  val id: Long = System.nanoTime(),
  val messageKey: String,
)

data class ReadinessAssessment(
  val scorePercent: Int,
  val statusTier: ReadinessTier,
)

enum class ReadinessTier {
  OPTIMAL,
  GOOD,
  CAUTION,
}

object ReadinessCalculator {
  fun evaluate(
    displayInfo: DisplayInfo,
    ramInfo: RamInfo,
    batteryInfo: BatteryInfo,
    thermalInfo: ThermalInfo,
    checklistCompletedCount: Int,
    checklistTotalCount: Int,
  ): ReadinessAssessment {
    var score = 0

    // Display readiness (25 pts)
    val maxHz = displayInfo.maxSupportedHz.coerceAtLeast(60)
    val currentRatio = (displayInfo.currentRefreshRateHz / maxHz.toFloat()).coerceIn(0f, 1f)
    score += when {
      currentRatio >= 0.9f -> 25
      currentRatio >= 0.7f -> 18
      else -> 12
    }

    // RAM headroom (25 pts)
    score += when {
      ramInfo.isLowMemory -> 5
      ramInfo.usagePercent < 65 -> 25
      ramInfo.usagePercent < 80 -> 18
      ramInfo.usagePercent < 90 -> 11
      else -> 6
    }

    // Thermal & Battery temperature (25 pts)
    val thermalPenaltyScore = when (thermalInfo.level) {
      ThermalLevel.NORMAL, ThermalLevel.UNKNOWN -> 25
      ThermalLevel.LIGHT -> 20
      ThermalLevel.MODERATE -> 14
      ThermalLevel.SEVERE -> 7
      ThermalLevel.CRITICAL, ThermalLevel.EMERGENCY, ThermalLevel.SHUTDOWN -> 0
    }
    val tempPenalty = when {
      batteryInfo.temperatureCelsius == null -> 0
      batteryInfo.temperatureCelsius >= 44f -> 8
      batteryInfo.temperatureCelsius >= 40f -> 4
      else -> 0
    }
    score += (thermalPenaltyScore - tempPenalty).coerceAtLeast(0)

    // Power & battery state (15 pts)
    var powerScore = 15
    if (batteryInfo.isPowerSaveMode) powerScore -= 8
    if (batteryInfo.levelPercent in 1..15 && !batteryInfo.isCharging) powerScore -= 5
    score += powerScore.coerceAtLeast(0)

    // Safe checklist progress (10 pts)
    if (checklistTotalCount > 0) {
      score += ((checklistCompletedCount.toFloat() / checklistTotalCount) * 10f).toInt()
    }

    val clamped = score.coerceIn(0, 100)
    val tier = when {
      clamped >= 80 -> ReadinessTier.OPTIMAL
      clamped >= 55 -> ReadinessTier.GOOD
      else -> ReadinessTier.CAUTION
    }
    return ReadinessAssessment(scorePercent = clamped, statusTier = tier)
  }
}
