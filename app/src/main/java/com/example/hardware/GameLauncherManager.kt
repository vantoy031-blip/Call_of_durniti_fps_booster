package com.example.hardware

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.R

/**
 * Handles launching Call of Durniti safely via Chrome (or default browser fallback),
 * creating pinned home screen shortcuts, and opening official Android system settings screens.
 */
class GameLauncherManager(private val context: Context) {

  companion object {
    const val GAME_URL = "https://callofdurniti.com/"
    const val CHROME_PACKAGE = "com.android.chrome"
    const val CHROME_SHORTCUT_ID = "call_of_durniti_launcher"
  }

  enum class LaunchResult {
    OPENED_IN_CHROME,
    OPENED_IN_BROWSER,
    FAILED,
  }

  fun isChromeInstalled(): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
          CHROME_PACKAGE,
          PackageManager.PackageInfoFlags.of(0L),
        )
      } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(CHROME_PACKAGE, 0)
      }
      true
    } catch (_: PackageManager.NameNotFoundException) {
      false
    } catch (_: Exception) {
      false
    }
  }

  fun launchCallOfDurniti(): LaunchResult {
    val gameUri = Uri.parse(GAME_URL)
    if (isChromeInstalled()) {
      val chromeIntent = Intent(Intent.ACTION_VIEW, gameUri).apply {
        setPackage(CHROME_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      try {
        context.startActivity(chromeIntent)
        return LaunchResult.OPENED_IN_CHROME
      } catch (_: ActivityNotFoundException) {
        // Fallback below
      } catch (_: SecurityException) {
        // Fallback below
      }
    }

    val browserIntent = Intent(Intent.ACTION_VIEW, gameUri).apply {
      addCategory(Intent.CATEGORY_BROWSABLE)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
      context.startActivity(browserIntent)
      LaunchResult.OPENED_IN_BROWSER
    } catch (_: Exception) {
      LaunchResult.FAILED
    }
  }

  fun requestPinGameShortcut(shortcutLabel: String): Boolean {
    return try {
      if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
      val launchIntent = Intent(Intent.ACTION_VIEW, Uri.parse(GAME_URL)).apply {
        if (isChromeInstalled()) setPackage(CHROME_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      val shortcut = ShortcutInfoCompat.Builder(context, CHROME_SHORTCUT_ID)
        .setShortLabel(shortcutLabel)
        .setLongLabel(shortcutLabel)
        .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
        .setIntent(launchIntent)
        .build()
      ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    } catch (_: Exception) {
      false
    }
  }

  fun openDisplaySettings(): Boolean = startSafeIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))

  fun openBatterySaverSettings(): Boolean {
    return startSafeIntent(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) ||
      startSafeIntent(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))
  }

  fun openChromeAppInfo(): Boolean {
    val pkg = if (isChromeInstalled()) CHROME_PACKAGE else context.packageName
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.fromParts("package", pkg, null)
    }
    return startSafeIntent(intent)
  }

  fun openStorageSettings(): Boolean =
    startSafeIntent(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))

  fun openDeveloperOptions(): Boolean =
    startSafeIntent(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))

  fun copyToClipboard(label: String, text: String): Boolean {
    return try {
      val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return false
      clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun startSafeIntent(intent: Intent): Boolean {
    return try {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }
}
