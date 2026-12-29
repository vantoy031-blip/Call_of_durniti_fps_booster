package com.example.hardware

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import com.example.model.BatteryInfo
import com.example.model.CpuInfo
import com.example.model.DeviceIdentity
import com.example.model.RamInfo
import com.example.model.ThermalInfo
import com.example.model.ThermalLevel
import java.io.File
import java.util.concurrent.Executors

/**
 * Reads genuine device hardware metrics via officially permitted Android APIs.
 * Gracefully reports restricted fields as null/unavailable rather than fabricating values.
 */
class PerformanceTelemetryMonitor(private val context: Context) {

  private val activityManager: ActivityManager? =
    context.getSystemService(ActivityManager::class.java)
  private val powerManager: PowerManager? =
    context.getSystemService(PowerManager::class.java)

  private val cachedCpuStatic: CpuInfo by lazy { readStaticCpuInfo() }

  fun readDeviceIdentity(): DeviceIdentity {
    val manufacturer = Build.MANUFACTURER.orEmpty()
    val model = Build.MODEL.orEmpty()
    val device = Build.DEVICE.orEmpty()
    val combined = "$manufacturer $model $device".lowercase()
    val isMotoEdge60Fusion = combined.contains("edge 60 fusion") ||
      (combined.contains("motorola") && combined.contains("edge 60") && combined.contains("fusion"))
    return DeviceIdentity(
      manufacturer = manufacturer.replaceFirstChar { it.uppercase() },
      model = model,
      device = device,
      androidRelease = Build.VERSION.RELEASE ?: "",
      sdkInt = Build.VERSION.SDK_INT,
      isMotorolaEdge60Fusion = isMotoEdge60Fusion,
    )
  }

  fun readCpuInfo(): CpuInfo {
    val curFreqMhz = readFrequencyMhz("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
    val maxFreqMhz = readFrequencyMhz("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
      ?: cachedCpuStatic.maxFreqMhz
    return cachedCpuStatic.copy(
      currentFreqMhz = curFreqMhz,
      maxFreqMhz = maxFreqMhz,
      isFreqRestricted = curFreqMhz == null && maxFreqMhz == null,
    )
  }

  fun readRamInfo(): RamInfo {
    val am = activityManager ?: return RamInfo()
    val memInfo = ActivityManager.MemoryInfo()
    am.getMemoryInfo(memInfo)
    val total = memInfo.totalMem.coerceAtLeast(1L)
    val avail = memInfo.availMem.coerceAtLeast(0L)
    val used = (total - avail).coerceAtLeast(0L)
    val pct = ((used.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    return RamInfo(
      totalBytes = memInfo.totalMem,
      availableBytes = avail,
      usedBytes = used,
      usagePercent = pct,
      lowMemoryThresholdBytes = memInfo.threshold,
      isLowMemory = memInfo.lowMemory,
    )
  }

  fun readBatteryInfo(): BatteryInfo {
    val intent = try {
      context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) {
      null
    }
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
    val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0

    val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
      ?: Int.MIN_VALUE
    val tempC = if (rawTemp != Int.MIN_VALUE && rawTemp > -200 && rawTemp < 1200) {
      rawTemp / 10f
    } else {
      null
    }

    val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)?.takeIf { it > 0 }
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
      status == BatteryManager.BATTERY_STATUS_FULL
    val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, 0) ?: 0

    return BatteryInfo(
      levelPercent = pct,
      temperatureCelsius = tempC,
      voltageMv = voltage,
      isCharging = isCharging,
      healthCode = health,
      isPowerSaveMode = powerManager?.isPowerSaveMode ?: false,
    )
  }

  fun readThermalInfo(): ThermalInfo {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || powerManager == null) {
      return ThermalInfo(level = ThermalLevel.UNKNOWN, headroom = null, isApiSupported = false)
    }
    val statusLevel = mapThermalStatus(powerManager.currentThermalStatus)
    val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      try {
        val value = powerManager.getThermalHeadroom(10)
        if (value.isNaN() || value < 0f) null else value
      } catch (_: Exception) {
        null
      }
    } else {
      null
    }
    return ThermalInfo(
      level = statusLevel,
      headroom = headroom,
      isApiSupported = true,
    )
  }

  fun registerThermalListener(onChanged: (ThermalLevel) -> Unit): Any? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || powerManager == null) return null
    val listener = PowerManager.OnThermalStatusChangedListener { status ->
      onChanged(mapThermalStatus(status))
    }
    return try {
      powerManager.addThermalStatusListener(Executors.newSingleThreadExecutor(), listener)
      listener
    } catch (_: Exception) {
      null
    }
  }

  fun unregisterThermalListener(listener: Any?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
      listener is PowerManager.OnThermalStatusChangedListener
    ) {
      try {
        powerManager?.removeThermalStatusListener(listener)
      } catch (_: Exception) {
        // Ignore if already unregistered
      }
    }
  }

  private fun readStaticCpuInfo(): CpuInfo {
    val coreCount = Runtime.getRuntime().availableProcessors()
    val abis = Build.SUPPORTED_ABIS.orEmpty().joinToString(", ")
    var cpuModel = ""
    var cpuHardware = Build.HARDWARE.orEmpty()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val socModel = Build.SOC_MODEL.orEmpty()
      if (socModel.isNotBlank() && !socModel.equals("unknown", ignoreCase = true)) {
        cpuModel = socModel
      }
    }

    try {
      val cpuInfoFile = File("/proc/cpuinfo")
      if (cpuInfoFile.canRead()) {
        cpuInfoFile.useLines { lines ->
          lines.take(80).forEach { line ->
            val parts = line.split(":", limit = 2)
            if (parts.size == 2) {
              val key = parts[0].trim().lowercase()
              val value = parts[1].trim()
              if (value.isNotEmpty()) {
                when (key) {
                  "hardware" -> if (cpuHardware.isBlank() || cpuHardware.equals("qcom", true)) {
                    cpuHardware = value
                  }
                  "model name", "processor" -> {
                    if (cpuModel.isBlank() && value.length > 2 && !value.all { it.isDigit() }) {
                      cpuModel = value
                    }
                  }
                }
              }
            }
          }
        }
      }
    } catch (_: Exception) {
      // SELinux may restrict /proc/cpuinfo on newer Android builds
    }

    if (cpuModel.isBlank()) {
      cpuModel = cpuHardware.ifBlank { Build.BOARD.orEmpty() }
    }

    val maxFreq = readFrequencyMhz("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
    return CpuInfo(
      modelName = cpuModel,
      hardware = cpuHardware,
      coreCount = coreCount,
      abis = abis,
      maxFreqMhz = maxFreq,
      isFreqRestricted = maxFreq == null,
    )
  }

  private fun readFrequencyMhz(path: String): Int? {
    return try {
      val file = File(path)
      if (!file.canRead()) return null
      val khz = file.readText().trim().toLongOrNull() ?: return null
      if (khz <= 0L) null else (khz / 1000L).toInt()
    } catch (_: Exception) {
      null
    }
  }

  private fun mapThermalStatus(status: Int): ThermalLevel = when (status) {
    PowerManager.THERMAL_STATUS_NONE -> ThermalLevel.NORMAL
    PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
    PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
    PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
    PowerManager.THERMAL_STATUS_CRITICAL -> ThermalLevel.CRITICAL
    PowerManager.THERMAL_STATUS_EMERGENCY -> ThermalLevel.EMERGENCY
    PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalLevel.SHUTDOWN
    else -> ThermalLevel.UNKNOWN
  }
}
