package com.example.hardware

import android.app.Activity
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import com.example.model.DisplayInfo
import com.example.model.DisplayModeOption
import kotlin.math.roundToInt

/**
 * Queries real display capabilities using officially supported Android DisplayManager APIs.
 * Uses only Window.attributes.preferredDisplayModeId for in-app preview requests and restores
 * the previous mode on reset or destruction. Never attempts system-level overrides.
 */
class DisplayRefreshManager(context: Context) {

  private val displayManager: DisplayManager? =
    context.getSystemService(DisplayManager::class.java)
  private var originalModeId: Int? = null

  fun readDisplayInfo(preferredHzRequest: Int = 0): DisplayInfo {
    val display = getDefaultDisplay() ?: return DisplayInfo()
    val activeMode = display.mode
    val supportedModes = display.supportedModes.orEmpty()
      .map { mode ->
        DisplayModeOption(
          modeId = mode.modeId,
          widthPx = mode.physicalWidth,
          heightPx = mode.physicalHeight,
          refreshRateHz = mode.refreshRate,
          roundedHz = normalizeRefreshTier(mode.refreshRate),
        )
      }
      .sortedWith(
        compareByDescending<DisplayModeOption> { it.widthPx * it.heightPx }
          .thenBy { it.roundedHz }
      )

    // Filter refresh tiers matching current physical resolution so modes remain accurate
    val sameResTiers = supportedModes
      .filter { it.widthPx == activeMode.physicalWidth && it.heightPx == activeMode.physicalHeight }
      .map { it.roundedHz }
      .distinct()
      .sorted()

    val availableTiers = if (sameResTiers.isNotEmpty()) {
      sameResTiers
    } else {
      supportedModes.map { it.roundedHz }.distinct().sorted().ifEmpty {
        listOf(normalizeRefreshTier(display.refreshRate))
      }
    }

    val maxSupportedHz = availableTiers.maxOrNull() ?: normalizeRefreshTier(display.refreshRate)
    val selectedModeId = if (preferredHzRequest > 0) {
      findBestModeIdForHz(display, preferredHzRequest) ?: 0
    } else {
      0
    }

    return DisplayInfo(
      currentRefreshRateHz = display.refreshRate,
      activeModeId = activeMode.modeId,
      preferredModeId = selectedModeId,
      resolutionText = "${activeMode.physicalWidth} × ${activeMode.physicalHeight}",
      maxSupportedHz = maxSupportedHz,
      availableRefreshTiers = availableTiers,
      supportedModes = supportedModes,
      isHighRefreshSupported = maxSupportedHz >= 90,
      isWindowOverrideActive = selectedModeId != 0,
    )
  }

  /**
   * Requests a preferred display mode for this app window only.
   * Returns true if a matching supported mode was applied, or false if unavailable.
   * Note: Android does NOT permit this to force Chrome or system-wide refresh rate.
   */
  fun applyWindowPreferredRefreshRate(activity: Activity, targetHz: Int): Boolean {
    val window = activity.window ?: return false
    val params = window.attributes
    if (originalModeId == null) {
      originalModeId = params.preferredDisplayModeId
    }

    if (targetHz <= 0) {
      params.preferredDisplayModeId = originalModeId ?: 0
      window.attributes = params
      return true
    }

    val display = getDefaultDisplay() ?: return false
    val targetModeId = findBestModeIdForHz(display, targetHz) ?: return false
    params.preferredDisplayModeId = targetModeId
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      // Hint preferred rate cleanly through LayoutParams only
      params.preferredRefreshRate = targetHz.toFloat()
    }
    window.attributes = params
    return true
  }

  fun restoreOriginalMode(activity: Activity) {
    val window = activity.window ?: return
    val params = window.attributes
    params.preferredDisplayModeId = originalModeId ?: 0
    params.preferredRefreshRate = 0f
    window.attributes = params
  }

  fun registerDisplayListener(onChanged: () -> Unit): DisplayManager.DisplayListener? {
    val manager = displayManager ?: return null
    val listener = object : DisplayManager.DisplayListener {
      override fun onDisplayAdded(displayId: Int) = onChanged()
      override fun onDisplayRemoved(displayId: Int) = onChanged()
      override fun onDisplayChanged(displayId: Int) {
        if (displayId == Display.DEFAULT_DISPLAY) onChanged()
      }
    }
    manager.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
    return listener
  }

  fun unregisterDisplayListener(listener: DisplayManager.DisplayListener?) {
    if (listener != null) {
      displayManager?.unregisterDisplayListener(listener)
    }
  }

  private fun getDefaultDisplay(): Display? {
    return displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
  }

  private fun findBestModeIdForHz(display: Display, targetHz: Int): Int? {
    val active = display.mode
    val candidates = display.supportedModes.orEmpty()
    // Prefer same resolution with closest refresh rate
    val sameResMatch = candidates
      .filter { it.physicalWidth == active.physicalWidth && it.physicalHeight == active.physicalHeight }
      .minByOrNull { kotlin.math.abs(it.refreshRate - targetHz) }
    if (sameResMatch != null && kotlin.math.abs(sameResMatch.refreshRate - targetHz) <= 5f) {
      return sameResMatch.modeId
    }
    val anyMatch = candidates.minByOrNull { kotlin.math.abs(it.refreshRate - targetHz) }
    return if (anyMatch != null && kotlin.math.abs(anyMatch.refreshRate - targetHz) <= 5f) {
      anyMatch.modeId
    } else {
      null
    }
  }

  private fun normalizeRefreshTier(hz: Float): Int {
    return when {
      hz >= 140f -> 144
      hz >= 115f -> 120
      hz >= 85f -> 90
      hz >= 55f -> 60
      else -> hz.roundToInt().coerceAtLeast(1)
    }
  }
}
