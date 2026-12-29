package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.ui.FeedbackEvent
import com.example.ui.OptimizerViewModel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.ProvideAppLanguage
import com.example.ui.i18n.appString
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.OptimizeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CodFpsOptimizerTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val viewModel: OptimizerViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val lifecycleOwner = LocalLifecycleOwner.current

      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_START -> viewModel.onStart()
            Lifecycle.Event.ON_RESUME -> viewModel.syncWindowModeOnResume(this@MainActivity)
            Lifecycle.Event.ON_STOP -> viewModel.onStop()
            else -> Unit
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      ProvideAppLanguage(language = state.preferences.language) {
        CodFpsOptimizerTheme(language = state.preferences.language) {
          CodOptimizerApp(
            viewModel = viewModel,
            state = state,
          )
        }
      }
    }
  }
}

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val Destinations = listOf(
  NavDestination(
    tab = AppTab.DASHBOARD,
    labelRes = R.string.nav_dashboard,
    selectedIcon = Icons.Rounded.Dashboard,
    unselectedIcon = Icons.Outlined.Dashboard,
    testTag = "nav_dashboard",
  ),
  NavDestination(
    tab = AppTab.MONITOR,
    labelRes = R.string.nav_monitor,
    selectedIcon = Icons.Rounded.Analytics,
    unselectedIcon = Icons.Outlined.Analytics,
    testTag = "nav_monitor",
  ),
  NavDestination(
    tab = AppTab.OPTIMIZE,
    labelRes = R.string.nav_optimize,
    selectedIcon = Icons.Rounded.Tune,
    unselectedIcon = Icons.Outlined.Tune,
    testTag = "nav_optimize",
  ),
  NavDestination(
    tab = AppTab.SETTINGS,
    labelRes = R.string.nav_settings,
    selectedIcon = Icons.Rounded.Settings,
    unselectedIcon = Icons.Outlined.Settings,
    testTag = "nav_settings",
  ),
)

@Composable
private fun CodOptimizerApp(
  viewModel: OptimizerViewModel,
  state: com.example.ui.OptimizerUiState,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }
  val snackbarHostState = remember { SnackbarHostState() }
  val strings = LocalAppStrings.current

  // Navigate back to Dashboard from secondary tabs
  BackHandler(enabled = currentTab != AppTab.DASHBOARD) {
    currentTab = AppTab.DASHBOARD
  }

  LaunchedEffect(state.feedback) {
    val event = state.feedback as? FeedbackEvent.Simple ?: return@LaunchedEffect
    val message = if (event.arg != null) {
      strings.get(event.resId, event.arg)
    } else {
      strings.get(event.resId)
    }
    snackbarHostState.showSnackbar(
      message = message,
      duration = SnackbarDuration.Short,
    )
    viewModel.clearFeedback()
  }

  val ambientBackground = remember {
    Brush.radialGradient(
      colors = listOf(
        ElectricBlue.copy(alpha = 0.14f),
        ObsidianVoid,
      ),
      center = Offset(200f, 80f),
      radius = 1200f,
    )
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .background(ambientBackground),
  ) {
    val useNavRail = maxWidth >= 700.dp

    if (useNavRail) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        NavigationRail(
          containerColor = ObsidianSurface,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Destinations.forEach { dest ->
            val selected = currentTab == dest.tab
            NavigationRailItem(
              selected = selected,
              onClick = { currentTab = dest.tab },
              modifier = Modifier.testTag(dest.testTag),
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = appString(dest.labelRes),
                )
              },
              label = {
                Text(
                  text = appString(dest.labelRes),
                  style = MaterialTheme.typography.labelMedium,
                )
              },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
              ),
            )
          }
        }
        VerticalDivider(color = ObsidianBorder.copy(alpha = 0.6f))
        Scaffold(
          modifier = Modifier.weight(1f),
          containerColor = androidx.compose.ui.graphics.Color.Transparent,
          snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
              Snackbar(
                snackbarData = data,
                containerColor = ObsidianCardElevated,
                contentColor = TextPrimary,
                actionColor = NeonCyan,
              )
            }
          },
        ) { innerPadding ->
          TabContent(
            currentTab = currentTab,
            state = state,
            viewModel = viewModel,
            onNavigateToMonitor = { currentTab = AppTab.MONITOR },
            modifier = Modifier.padding(innerPadding),
          )
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
          SnackbarHost(hostState = snackbarHostState) { data ->
            Snackbar(
              snackbarData = data,
              containerColor = ObsidianCardElevated,
              contentColor = TextPrimary,
              actionColor = NeonCyan,
            )
          }
        },
        bottomBar = {
          Box {
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.65f))
            NavigationBar(
              containerColor = ObsidianSurface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              Destinations.forEach { dest ->
                val selected = currentTab == dest.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = dest.tab },
                  modifier = Modifier.testTag(dest.testTag),
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = appString(dest.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = appString(dest.labelRes),
                      style = MaterialTheme.typography.labelMedium,
                      maxLines = 1,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonCyan,
                    selectedTextColor = NeonCyan,
                    indicatorColor = NeonCyan.copy(alpha = 0.16f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        TabContent(
          currentTab = currentTab,
          state = state,
          viewModel = viewModel,
          onNavigateToMonitor = { currentTab = AppTab.MONITOR },
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun TabContent(
  currentTab: AppTab,
  state: com.example.ui.OptimizerUiState,
  viewModel: OptimizerViewModel,
  onNavigateToMonitor: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedContent(
    targetState = currentTab,
    transitionSpec = {
      fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
    },
    label = "tab_transition",
    modifier = modifier.fillMaxSize(),
  ) { tab ->
    when (tab) {
      AppTab.DASHBOARD -> DashboardScreen(
        state = state,
        onLaunchGame = viewModel::launchGame,
        onPinShortcut = viewModel::requestPinShortcut,
        onOpenDisplaySettings = viewModel::openDisplaySettings,
        onSelectRefreshTier = viewModel::applyPreferredRefreshRate,
        onToggleLanguage = {
          val next = if (state.preferences.language == AppLanguage.ENGLISH) {
            AppLanguage.BENGALI
          } else {
            AppLanguage.ENGLISH
          }
          viewModel.setLanguage(next)
        },
        onNavigateToMonitor = onNavigateToMonitor,
      )
      AppTab.MONITOR -> MonitorScreen(
        state = state,
        onToggleProbe = viewModel::toggleProbe,
        onResetProbe = viewModel::resetFrameProbe,
      )
      AppTab.OPTIMIZE -> OptimizeScreen(
        state = state,
        onToggleChecklist = viewModel::toggleChecklist,
        onCopyChromeFlag = viewModel::copyChromeFlag,
        onOpenDisplaySettings = viewModel::openDisplaySettings,
        onOpenChromeAppInfo = viewModel::openChromeAppInfo,
        onOpenBatterySaver = viewModel::openBatterySaverSettings,
        onOpenStorage = viewModel::openStorageSettings,
        onOpenDeveloperOptions = viewModel::openDeveloperOptions,
      )
      AppTab.SETTINGS -> SettingsScreen(
        state = state,
        onSelectLanguage = viewModel::setLanguage,
        onSelectRefreshRate = viewModel::applyPreferredRefreshRate,
        onRestoreRefreshRate = viewModel::restoreDisplayMode,
        onSelectPollingInterval = viewModel::setPollingInterval,
      )
    }
  }
}
