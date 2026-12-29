package com.example.ui

import android.app.Activity
import android.app.Application
import android.hardware.display.DisplayManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.hardware.DisplayRefreshManager
import com.example.hardware.FrameTimingMonitor
import com.example.hardware.GameLauncherManager
import com.example.hardware.PerformanceTelemetryMonitor
import com.example.model.AppLanguage
import com.example.model.BatteryInfo
import com.example.model.CpuInfo
import com.example.model.DeviceIdentity
import com.example.model.DisplayInfo
import com.example.model.FrameStabilitySnapshot
import com.example.model.OptimizationChecklistId
import com.example.model.RamInfo
import com.example.model.ReadinessAssessment
import com.example.model.ReadinessCalculator
import com.example.model.ThermalInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface FeedbackEvent {
  data class Simple(val id: Long = System.nanoTime(), val resId: Int, val arg: Int? = null) : FeedbackEvent
}

data class OptimizerUiState(
  val preferences: UserPreferences = UserPreferences(),
  val deviceIdentity: DeviceIdentity = DeviceIdentity(),
  val displayInfo: DisplayInfo = DisplayInfo(),
  val cpuInfo: CpuInfo = CpuInfo(),
  val ramInfo: RamInfo = RamInfo(),
  val batteryInfo: BatteryInfo = BatteryInfo(),
  val thermalInfo: ThermalInfo = ThermalInfo(),
  val frameStability: FrameStabilitySnapshot = FrameStabilitySnapshot(),
  val readiness: ReadinessAssessment = ReadinessCalculator.evaluate(
    DisplayInfo(), RamInfo(), BatteryInfo(), ThermalInfo(), 0, OptimizationChecklistId.entries.size
  ),
  val isChromeInstalled: Boolean = false,
  val feedback: FeedbackEvent? = null,
)

class OptimizerViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = PreferencesRepository(application)
  private val displayManager = DisplayRefreshManager(application)
  private val telemetryMonitor = PerformanceTelemetryMonitor(application)
  private val frameMonitor = FrameTimingMonitor()
  private val launcherManager = GameLauncherManager(application)

  private val _uiState = MutableStateFlow(OptimizerUiState())
  val uiState: StateFlow<OptimizerUiState> = _uiState.asStateFlow()

  private var pollingJob: Job? = null
  private var displayListener: DisplayManager.DisplayListener? = null
  private var thermalListener: Any? = null
  private var isForeground = false

  init {
    val device = telemetryMonitor.readDeviceIdentity()
    val chromeInstalled = launcherManager.isChromeInstalled()
    _uiState.update {
      it.copy(
        deviceIdentity = device,
        isChromeInstalled = chromeInstalled,
      )
    }

    viewModelScope.launch {
      prefsRepo.preferencesFlow.collect { prefs ->
        _uiState.update { state ->
          val updatedReadiness = ReadinessCalculator.evaluate(
            displayInfo = state.displayInfo,
            ramInfo = state.ramInfo,
            batteryInfo = state.batteryInfo,
            thermalInfo = state.thermalInfo,
            checklistCompletedCount = prefs.completedChecklistKeys.size,
            checklistTotalCount = OptimizationChecklistId.entries.size,
          )
          state.copy(preferences = prefs, readiness = updatedReadiness)
        }
        if (isForeground) {
          if (prefs.probeEnabled) {
            frameMonitor.start()
          } else {
            frameMonitor.stop()
          }
          restartPollingLoop(prefs.pollingIntervalMs)
        }
      }
    }

    viewModelScope.launch {
      frameMonitor.snapshot.collect { snap ->
        _uiState.update { it.copy(frameStability = snap) }
      }
    }

    refreshAllMetricsNow()
  }

  fun onStart() {
    isForeground = true
    _uiState.update { it.copy(isChromeInstalled = launcherManager.isChromeInstalled()) }
    refreshAllMetricsNow()

    displayListener = displayManager.registerDisplayListener {
      refreshDisplayOnly()
    }
    thermalListener = telemetryMonitor.registerThermalListener { level ->
      _uiState.update { state ->
        val newThermal = state.thermalInfo.copy(level = level, isApiSupported = true)
        state.copy(
          thermalInfo = newThermal,
          readiness = computeReadiness(state.copy(thermalInfo = newThermal)),
        )
      }
    }

    if (_uiState.value.preferences.probeEnabled) {
      frameMonitor.start()
    }
    restartPollingLoop(_uiState.value.preferences.pollingIntervalMs)
  }

  fun onStop() {
    isForeground = false
    pollingJob?.cancel()
    pollingJob = null
    frameMonitor.stop()
    displayManager.unregisterDisplayListener(displayListener)
    displayListener = null
    telemetryMonitor.unregisterThermalListener(thermalListener)
    thermalListener = null
  }

  fun applyPreferredRefreshRate(activity: Activity, targetHz: Int) {
    val applied = displayManager.applyWindowPreferredRefreshRate(activity, targetHz)
    if (applied) {
      viewModelScope.launch { prefsRepo.setPreferredRefreshHz(targetHz) }
      refreshDisplayOnly()
      emitFeedback(
        if (targetHz <= 0) com.example.R.string.feedback_mode_restored
        else com.example.R.string.feedback_mode_applied,
        arg = if (targetHz > 0) targetHz else null,
      )
    } else {
      emitFeedback(com.example.R.string.feedback_mode_unsupported)
    }
  }

  fun restoreDisplayMode(activity: Activity) {
    displayManager.restoreOriginalMode(activity)
    viewModelScope.launch { prefsRepo.setPreferredRefreshHz(0) }
    refreshDisplayOnly()
    emitFeedback(com.example.R.string.feedback_mode_restored)
  }

  fun syncWindowModeOnResume(activity: Activity) {
    val preferredHz = _uiState.value.preferences.preferredRefreshHz
    if (preferredHz > 0) {
      displayManager.applyWindowPreferredRefreshRate(activity, preferredHz)
      refreshDisplayOnly()
    }
  }

  fun launchGame() {
    val result = launcherManager.launchCallOfDurniti()
    when (result) {
      GameLauncherManager.LaunchResult.OPENED_IN_CHROME -> {
        viewModelScope.launch { prefsRepo.recordGameLaunch() }
        emitFeedback(com.example.R.string.feedback_opened_chrome)
      }
      GameLauncherManager.LaunchResult.OPENED_IN_BROWSER -> {
        viewModelScope.launch { prefsRepo.recordGameLaunch() }
        emitFeedback(com.example.R.string.feedback_opened_browser)
      }
      GameLauncherManager.LaunchResult.FAILED -> {
        emitFeedback(com.example.R.string.feedback_launch_failed)
      }
    }
  }

  fun requestPinShortcut(label: String) {
    val ok = launcherManager.requestPinGameShortcut(label)
    emitFeedback(
      if (ok) com.example.R.string.feedback_shortcut_requested
      else com.example.R.string.feedback_shortcut_unsupported
    )
  }

  fun openDisplaySettings() {
    emitFeedback(
      if (launcherManager.openDisplaySettings()) com.example.R.string.feedback_settings_opened
      else com.example.R.string.feedback_settings_unavailable
    )
  }

  fun openChromeAppInfo() {
    emitFeedback(
      if (launcherManager.openChromeAppInfo()) com.example.R.string.feedback_settings_opened
      else com.example.R.string.feedback_settings_unavailable
    )
  }

  fun openBatterySaverSettings() {
    emitFeedback(
      if (launcherManager.openBatterySaverSettings()) com.example.R.string.feedback_settings_opened
      else com.example.R.string.feedback_settings_unavailable
    )
  }

  fun openStorageSettings() {
    emitFeedback(
      if (launcherManager.openStorageSettings()) com.example.R.string.feedback_settings_opened
      else com.example.R.string.feedback_settings_unavailable
    )
  }

  fun openDeveloperOptions() {
    emitFeedback(
      if (launcherManager.openDeveloperOptions()) com.example.R.string.feedback_settings_opened
      else com.example.R.string.feedback_settings_unavailable
    )
  }

  fun copyChromeFlag(label: String, flagUrl: String) {
    if (launcherManager.copyToClipboard(label, flagUrl)) {
      emitFeedback(com.example.R.string.feedback_flag_copied)
    }
  }

  fun toggleChecklist(item: OptimizationChecklistId) {
    viewModelScope.launch { prefsRepo.toggleChecklistKey(item.key) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun setPollingInterval(intervalMs: Long) {
    viewModelScope.launch { prefsRepo.setPollingIntervalMs(intervalMs) }
  }

  fun toggleProbe() {
    val next = !_uiState.value.preferences.probeEnabled
    viewModelScope.launch { prefsRepo.setProbeEnabled(next) }
    if (next && isForeground) {
      frameMonitor.start()
    } else {
      frameMonitor.stop()
    }
  }

  fun resetFrameProbe() {
    frameMonitor.resetStats()
  }

  fun clearFeedback() {
    _uiState.update { it.copy(feedback = null) }
  }

  private fun emitFeedback(resId: Int, arg: Int? = null) {
    _uiState.update { it.copy(feedback = FeedbackEvent.Simple(resId = resId, arg = arg)) }
  }

  private fun refreshDisplayOnly() {
    val info = displayManager.readDisplayInfo(_uiState.value.preferences.preferredRefreshHz)
    frameMonitor.updateTargetRefreshRate(info.currentRefreshRateHz)
    _uiState.update { state ->
      val updated = state.copy(displayInfo = info)
      updated.copy(readiness = computeReadiness(updated))
    }
  }

  private fun refreshAllMetricsNow() {
    viewModelScope.launch {
      val snapshot = withContext(Dispatchers.IO) {
        val display = displayManager.readDisplayInfo(_uiState.value.preferences.preferredRefreshHz)
        val cpu = telemetryMonitor.readCpuInfo()
        val ram = telemetryMonitor.readRamInfo()
        val battery = telemetryMonitor.readBatteryInfo()
        val thermal = telemetryMonitor.readThermalInfo()
        QuadMetrics(display, cpu, ram, battery, thermal)
      }
      frameMonitor.updateTargetRefreshRate(snapshot.display.currentRefreshRateHz)
      _uiState.update { state ->
        val updated = state.copy(
          displayInfo = snapshot.display,
          cpuInfo = snapshot.cpu,
          ramInfo = snapshot.ram,
          batteryInfo = snapshot.battery,
          thermalInfo = snapshot.thermal,
        )
        updated.copy(readiness = computeReadiness(updated))
      }
    }
  }

  private fun restartPollingLoop(intervalMs: Long) {
    pollingJob?.cancel()
    pollingJob = viewModelScope.launch {
      while (isActive) {
        delay(intervalMs.coerceIn(1000L, 5000L))
        refreshAllMetricsNow()
      }
    }
  }

  private fun computeReadiness(state: OptimizerUiState): ReadinessAssessment {
    return ReadinessCalculator.evaluate(
      displayInfo = state.displayInfo,
      ramInfo = state.ramInfo,
      batteryInfo = state.batteryInfo,
      thermalInfo = state.thermalInfo,
      checklistCompletedCount = state.preferences.completedChecklistKeys.size,
      checklistTotalCount = OptimizationChecklistId.entries.size,
    )
  }

  override fun onCleared() {
    onStop()
    super.onCleared()
  }

  private data class QuadMetrics(
    val display: DisplayInfo,
    val cpu: CpuInfo,
    val ram: RamInfo,
    val battery: BatteryInfo,
    val thermal: ThermalInfo,
  )
}
