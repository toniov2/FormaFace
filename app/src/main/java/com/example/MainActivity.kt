package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.BuiltInWatchfaces
import com.example.model.WatchShortcutAction
import com.example.ui.OnboardingState
import com.example.ui.UiToastEvent
import com.example.ui.WatchStudioViewModel
import com.example.ui.components.WatchShortcutSheet
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.OnboardingTutorialScreen
import com.example.ui.screens.WatchConnectionScreen
import com.example.ui.screens.WatchfaceEditorScreen
import com.example.ui.theme.WatchStudioTheme

const val ROUTE_GALLERY = "gallery"
const val ROUTE_EDITOR = "editor"
const val ROUTE_WATCH = "watch"

private data class NavDestinationItem(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { WatchStudioApp() }
  }
}

@Composable
fun WatchStudioApp(viewModel: WatchStudioViewModel = viewModel()) {
  val appPaletteId by viewModel.appPaletteId.collectAsStateWithLifecycle()
  val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()
  val onboardingState by viewModel.onboardingState.collectAsStateWithLifecycle()

  val watchfaces by viewModel.watchfaces.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val selectedWatchfaceId by viewModel.selectedWatchfaceId.collectAsStateWithLifecycle()
  val editorDraft by viewModel.editorDraft.collectAsStateWithLifecycle()
  val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
  val bleState by viewModel.bleState.collectAsStateWithLifecycle()
  val compatSettings by viewModel.compatSettings.collectAsStateWithLifecycle()

  var activeShortcutSheet by remember { mutableStateOf<WatchShortcutAction?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is UiToastEvent.Message -> snackbarHostState.showSnackbar(event.text)
        is UiToastEvent.SharePackage -> {
          runCatching { context.startActivity(event.intent) }
            .onFailure {
              snackbarHostState.showSnackbar("Не найдено приложение для открытия файла или Mi Fitness")
            }
        }
      }
    }
  }

  WatchStudioTheme(
    paletteId = appPaletteId,
    useDynamicColor = useDynamicColor,
  ) {
    when (onboardingState) {
      OnboardingState.LOADING -> {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
      }

      OnboardingState.SHOW_TUTORIAL -> {
        OnboardingTutorialScreen(onFinishTutorial = viewModel::completeTutorial)
      }

      OnboardingState.COMPLETED -> {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route ?: ROUTE_GALLERY
        val haptic = LocalHapticFeedback.current

        val navItems =
          listOf(
            NavDestinationItem(
              route = ROUTE_GALLERY,
              labelRes = R.string.nav_gallery,
              selectedIcon = Icons.Rounded.Watch,
              unselectedIcon = Icons.Outlined.Watch,
              testTag = "nav_gallery",
            ),
            NavDestinationItem(
              route = ROUTE_EDITOR,
              labelRes = R.string.nav_editor,
              selectedIcon = Icons.Rounded.DashboardCustomize,
              unselectedIcon = Icons.Outlined.DashboardCustomize,
              testTag = "nav_editor",
            ),
            NavDestinationItem(
              route = ROUTE_WATCH,
              labelRes = R.string.nav_watch,
              selectedIcon = Icons.Rounded.BluetoothConnected,
              unselectedIcon = Icons.Outlined.Bluetooth,
              testTag = "nav_watch",
            ),
          )

        fun navigateTo(route: String) {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
          }
        }

        val selectedWatchface =
          watchfaces.firstOrNull { it.id == selectedWatchfaceId }
            ?: watchfaces.firstOrNull()
            ?: BuiltInWatchfaces.defaults.first()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useRail = maxWidth >= 600.dp

          Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
              if (!useRail) {
                NavigationBar(
                  windowInsets = WindowInsets.navigationBars,
                  containerColor = MaterialTheme.colorScheme.surfaceContainer,
                  tonalElevation = 6.dp,
                ) {
                  navItems.forEach { item ->
                    val selected = currentRoute == item.route
                    val iconScale by
                      animateFloatAsState(
                        targetValue = if (selected) 1.15f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "nav_icon_scale",
                      )
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateTo(item.route) },
                      icon = {
                        AnimatedContent(
                          targetState = selected,
                          transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(120))
                          },
                          label = "nav_icon_morph",
                        ) { isSelected ->
                          Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = stringResource(item.labelRes),
                            modifier = Modifier.scale(iconScale),
                          )
                        }
                      },
                      label = { Text(stringResource(item.labelRes)) },
                      modifier = Modifier.testTag(item.testTag),
                    )
                  }
                }
              }
            },
          ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
              if (useRail) {
                NavigationRail(
                  containerColor = MaterialTheme.colorScheme.surfaceContainer,
                  modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
                ) {
                  navItems.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationRailItem(
                      selected = selected,
                      onClick = { navigateTo(item.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                          contentDescription = stringResource(item.labelRes),
                        )
                      },
                      label = { Text(stringResource(item.labelRes)) },
                      modifier = Modifier.testTag(item.testTag),
                    )
                  }
                }
              }

              NavHost(
                navController = navController,
                startDestination = ROUTE_GALLERY,
                enterTransition = {
                  slideInHorizontally(tween(300)) { it / 6 } + fadeIn(tween(260)) + scaleIn(initialScale = 0.97f)
                },
                exitTransition = {
                  slideOutHorizontally(tween(240)) { -it / 6 } + fadeOut(tween(200))
                },
                popEnterTransition = {
                  slideInHorizontally(tween(300)) { -it / 6 } + fadeIn(tween(260))
                },
                popExitTransition = {
                  slideOutHorizontally(tween(240)) { it / 6 } + fadeOut(tween(200))
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
              ) {
                composable(ROUTE_GALLERY) {
                  GalleryScreen(
                    watchfaces = watchfaces,
                    selectedCategory = selectedCategory,
                    selectedWatchfaceId = selectedWatchfaceId,
                    telemetry = telemetry,
                    bleState = bleState,
                    compatSettings = compatSettings,
                    onSelectCategory = viewModel::selectCategory,
                    onSelectWatchface = viewModel::selectWatchface,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onEditWatchface = { wf ->
                      viewModel.startEditing(wf, asNewCopy = wf.isBuiltIn)
                      navigateTo(ROUTE_EDITOR)
                    },
                    onCreateNew = {
                      viewModel.createBlankCustomWatchface()
                      navigateTo(ROUTE_EDITOR)
                    },
                    onDuplicateWatchface = viewModel::duplicateWatchface,
                    onDeleteWatchface = viewModel::deleteWatchface,
                    onExportWallpaper = { wf -> viewModel.exportMiFitnessWallpaper(wf) },
                    onVerifyAndExportZip = viewModel::exportMiCreateProject,
                    onToggleAod = viewModel::toggleAodPreview,
                    onOpenWatchConnection = { navigateTo(ROUTE_WATCH) },
                    onQuickApplyShape = viewModel::quickApplyShapeToSelected,
                    onQuickApplyPalette = viewModel::quickApplyPaletteToSelected,
                    onShortcutClick = { action -> activeShortcutSheet = action },
                    onOpenTutorial = viewModel::reopenTutorial,
                  )
                }

                composable(ROUTE_EDITOR) {
                  WatchfaceEditorScreen(
                    draft = editorDraft,
                    telemetry = telemetry,
                    appPaletteId = appPaletteId,
                    useDynamicColor = useDynamicColor,
                    onUpdateDraft = viewModel::updateDraft,
                    onSaveDraft = viewModel::saveDraft,
                    onExportWallpaper = viewModel::saveDraftAndExportWallpaper,
                    onExportMiCreateZip = viewModel::saveDraftAndExportProject,
                    onToggleAod = viewModel::toggleAodPreview,
                    onShortcutClick = { action -> activeShortcutSheet = action },
                    onUpdateTelemetry = viewModel::updateTelemetry,
                    onSetAppPalette = viewModel::setAppThemePalette,
                  )
                }

                composable(ROUTE_WATCH) {
                  WatchConnectionScreen(
                    bleManager = viewModel.bleManager,
                    bleState = bleState,
                    compatSettings = compatSettings,
                    selectedWatchface = selectedWatchface,
                    onConnectDevice = viewModel::connectWatch,
                    onDisconnect = { viewModel.bleManager.disconnect() },
                    onUpdateCompat = viewModel::updateCompatSettings,
                    onVerifyWatchface = { viewModel.verifyAndPrepareWatchface(selectedWatchface) },
                    onExportWallpaper = { viewModel.exportMiFitnessWallpaper(selectedWatchface) },
                    onExportMiCreateZip = { viewModel.exportMiCreateProject(selectedWatchface) },
                  )
                }
              }
            }
          }

          activeShortcutSheet?.let { shortcut ->
            WatchShortcutSheet(
              action = shortcut,
              telemetry = telemetry,
              bleState = bleState,
              onUpdateTelemetry = viewModel::updateTelemetry,
              onOpenWatchTab = { navigateTo(ROUTE_WATCH) },
              onDismiss = { activeShortcutSheet = null },
            )
          }
        }
      }
    }
  }
}
