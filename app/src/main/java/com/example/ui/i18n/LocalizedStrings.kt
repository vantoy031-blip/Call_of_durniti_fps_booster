package com.example.ui.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.example.model.AppLanguage
import java.util.Locale

class LocalizedStringProvider(private val localizedContext: Context) {
  fun get(@StringRes id: Int): String = localizedContext.getString(id)
  fun get(@StringRes id: Int, vararg formatArgs: Any): String =
    localizedContext.getString(id, *formatArgs)
}

val LocalAppStrings = staticCompositionLocalOf<LocalizedStringProvider> {
  error("LocalizedStringProvider not provided")
}

@Composable
fun ProvideAppLanguage(
  language: AppLanguage,
  content: @Composable () -> Unit,
) {
  val baseContext = LocalContext.current
  val localizedProvider = remember(baseContext, language) {
    val locale = Locale(language.code)
    val config = Configuration(baseContext.resources.configuration).apply {
      setLocale(locale)
    }
    LocalizedStringProvider(baseContext.createConfigurationContext(config))
  }
  CompositionLocalProvider(LocalAppStrings provides localizedProvider) {
    content()
  }
}

@Composable
fun appString(@StringRes id: Int): String = LocalAppStrings.current.get(id)

@Composable
fun appString(@StringRes id: Int, vararg formatArgs: Any): String =
  LocalAppStrings.current.get(id, *formatArgs)
