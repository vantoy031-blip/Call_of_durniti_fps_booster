package com.example.hardware

import android.view.Choreographer
import com.example.model.FrameStabilitySnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

/**
 * Measures real VSYNC frame pacing deltas inside THIS application window using Choreographer.
 *
 * IMPORTANT TRANSPARENCY RULE:
 * Android isolates third-party browser graphics buffers (Chrome / Call of Durniti).
 * This monitor NEVER reports these readings as game FPS. It strictly reflects this app's own
 * display frame-time pacing relative to the active display refresh rate budget.
 */
class FrameTimingMonitor {

  companion object {
    private const val MAX_SAMPLES = 72
    private const val PUBLISH_EVERY_N_FRAMES = 4
  }

  private val _snapshot = MutableStateFlow(FrameStabilitySnapshot())
  val snapshot: StateFlow<FrameStabilitySnapshot> = _snapshot.asStateFlow()

  private var isRunning = false
  private var lastFrameNanos = 0L
  private var targetRefreshHz = 60f
  private var frameCounter = 0
  private var totalFrames = 0
  private var droppedFrames = 0
  private val samples = ArrayDeque<Float>(MAX_SAMPLES)

  private val frameCallback = object : Choreographer.FrameCallback {
    override fun doFrame(frameTimeNanos: Long) {
      if (!isRunning) return

      if (lastFrameNanos > 0L) {
        val deltaMs = (frameTimeNanos - lastFrameNanos) / 1_000_000f
        // Ignore long background pauses (> 250ms) to keep graph accurate
        if (deltaMs in 1f..250f) {
          if (samples.size >= MAX_SAMPLES) samples.removeFirst()
          samples.addLast(deltaMs)
          totalFrames++
          val budgetMs = (1000f / targetRefreshHz.coerceAtLeast(30f))
          // A frame exceeds budget significantly if > 1.35x nominal frame interval
          if (deltaMs > budgetMs * 1.35f) {
            droppedFrames++
          }
          frameCounter++
          if (frameCounter >= PUBLISH_EVERY_N_FRAMES) {
            frameCounter = 0
            publishSnapshot(budgetMs)
          }
        }
      }
      lastFrameNanos = frameTimeNanos
      Choreographer.getInstance().postFrameCallback(this)
    }
  }

  fun updateTargetRefreshRate(refreshRateHz: Float) {
    targetRefreshHz = refreshRateHz.coerceIn(30f, 240f)
    val budget = 1000f / targetRefreshHz
    _snapshot.value = _snapshot.value.copy(targetBudgetMs = budget)
  }

  fun start() {
    if (isRunning) return
    isRunning = true
    lastFrameNanos = 0L
    _snapshot.value = _snapshot.value.copy(isMonitoring = true)
    Choreographer.getInstance().postFrameCallback(frameCallback)
  }

  fun stop() {
    if (!isRunning) return
    isRunning = false
    lastFrameNanos = 0L
    try {
      Choreographer.getInstance().removeFrameCallback(frameCallback)
    } catch (_: Exception) {
      // Safe cleanup
    }
    _snapshot.value = _snapshot.value.copy(isMonitoring = false)
  }

  fun resetStats() {
    samples.clear()
    totalFrames = 0
    droppedFrames = 0
    frameCounter = 0
    val budget = 1000f / targetRefreshHz.coerceAtLeast(30f)
    _snapshot.value = FrameStabilitySnapshot(
      isMonitoring = isRunning,
      targetBudgetMs = budget,
    )
  }

  private fun publishSnapshot(budgetMs: Float) {
    val list = samples.toList()
    if (list.isEmpty()) return
    val avg = list.average().toFloat()
    val max = list.maxOrNull() ?: avg
    val variance = list.map { (it - avg) * (it - avg) }.average()
    val jitter = sqrt(variance).toFloat()
    val jankPct = if (totalFrames > 0) {
      ((droppedFrames.toFloat() / totalFrames.toFloat()) * 100f).toInt().coerceIn(0, 100)
    } else {
      0
    }
    val stability = (100 - jankPct - (jitter * 2.5f).toInt()).coerceIn(0, 100)
    _snapshot.value = FrameStabilitySnapshot(
      isMonitoring = isRunning,
      frameTimesMs = list,
      targetBudgetMs = budgetMs,
      averageFrameTimeMs = avg,
      maxFrameTimeMs = max,
      jitterMs = jitter,
      jankPercent = jankPct,
      droppedFramesCount = droppedFrames,
      totalFramesCount = totalFrames,
      stabilityPercent = stability,
    )
  }
}
