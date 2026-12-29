package com.example

import com.example.model.AppLanguage
import com.example.model.BatteryInfo
import com.example.model.DisplayInfo
import com.example.model.RamInfo
import com.example.model.ReadinessCalculator
import com.example.model.ReadinessTier
import com.example.model.ThermalInfo
import com.example.model.ThermalLevel
import com.example.ui.util.formatBytes
import com.example.ui.util.formatHz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun readiness_optimalWhenCoolHighRefreshAndFreeRam() {
    val result = ReadinessCalculator.evaluate(
      displayInfo = DisplayInfo(currentRefreshRateHz = 120f, maxSupportedHz = 120),
      ramInfo = RamInfo(usagePercent = 45, isLowMemory = false),
      batteryInfo = BatteryInfo(levelPercent = 85, temperatureCelsius = 32f, isPowerSaveMode = false),
      thermalInfo = ThermalInfo(level = ThermalLevel.NORMAL, isApiSupported = true),
      checklistCompletedCount = 6,
      checklistTotalCount = 6,
    )
    assertEquals(100, result.scorePercent)
    assertEquals(ReadinessTier.OPTIMAL, result.statusTier)
  }

  @Test
  fun readiness_cautionWhenHotAndPowerSaveActive() {
    val result = ReadinessCalculator.evaluate(
      displayInfo = DisplayInfo(currentRefreshRateHz = 60f, maxSupportedHz = 120),
      ramInfo = RamInfo(usagePercent = 92, isLowMemory = true),
      batteryInfo = BatteryInfo(levelPercent = 12, temperatureCelsius = 45f, isPowerSaveMode = true),
      thermalInfo = ThermalInfo(level = ThermalLevel.SEVERE, isApiSupported = true),
      checklistCompletedCount = 0,
      checklistTotalCount = 6,
    )
    assertTrue(result.scorePercent < 55)
    assertEquals(ReadinessTier.CAUTION, result.statusTier)
  }

  @Test
  fun languageParsing_defaultsToEnglish() {
    assertEquals(AppLanguage.BENGALI, AppLanguage.fromCode("bn"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
  }

  @Test
  fun formatHelpers_formatCleanly() {
    assertEquals("120", formatHz(120.0f))
    assertEquals("90", formatHz(89.9f))
    assertEquals("512 MB", formatBytes(512L * 1024L * 1024L))
    assertEquals("2.00 GB", formatBytes(2L * 1024L * 1024L * 1024L))
  }
}
