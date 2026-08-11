package com.example.mylauncher

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.ui.drawer.AppDrawer
import com.example.mylauncher.ui.drawer.AppDrawerViewModel
import com.example.mylauncher.ui.home.HomeScreen
import com.example.mylauncher.ui.home.HomeViewModel
import com.example.mylauncher.ui.settings.SettingsScreen
import com.example.mylauncher.ui.settings.SettingsViewModel
import com.example.mylauncher.ui.theme.MyLauncherTheme
import com.example.mylauncher.util.SimpleViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class Screen { HOME, DRAWER, SETTINGS }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Let the system wallpaper show through our transparent background instead of
        // us decoding and holding a full-screen wallpaper Bitmap ourselves (cheaper,
        // and automatically respects whatever wallpaper the user has set system-wide).
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        enableEdgeToEdge()

        val app = application as LauncherApplication

        setContent {
            val homeViewModel: HomeViewModel = viewModel(
                factory = SimpleViewModelFactory {
                    HomeViewModel(app.appRepository, app.settingsRepository, app.layoutRepository)
                }
            )
            val drawerViewModel: AppDrawerViewModel = viewModel(
                factory = SimpleViewModelFactory {
                    AppDrawerViewModel(app.appRepository, app.settingsRepository)
                }
            )
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SimpleViewModelFactory { SettingsViewModel(app.settingsRepository) }
            )

            val settings by settingsViewModel.settings.collectAsState()

            MyLauncherTheme(themeMode = settings.themeMode) {
                LauncherRoot(
                    homeViewModel = homeViewModel,
                    drawerViewModel = drawerViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

private data class ContextMenuTarget(val app: AppInfo, val inDock: Boolean, val inDrawerOnly: Boolean)

@Composable
private fun LauncherRoot(
    homeViewModel: HomeViewModel,
    drawerViewModel: AppDrawerViewModel,
    settingsViewModel: SettingsViewModel
) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var contextMenuTarget by remember { mutableStateOf<ContextMenuTarget?>(null) }
    var showAddToHomeSheet by remember { mutableStateOf(false) }

    val homeState by homeViewModel.uiState.collectAsState()
    val drawerState by drawerViewModel.uiState.collectAsState()

    BackHandler(enabled = screen != Screen.HOME) {
        screen = Screen.HOME
    }

    Surface(modifier = Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Transparent) {
        AnimatedVisibility(
            visible = screen == Screen.HOME,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            HomeScreen(
                state = homeState,
                onAppClick = { homeViewModel.launchApp(it) },
                onAppLongClick = { app ->
                    val inDock = homeState.dockApps.any { it.componentKey == app.componentKey }
                    contextMenuTarget = ContextMenuTarget(app, inDock, inDrawerOnly = false)
                },
                onEmptyAreaLongPress = { showAddToHomeSheet = true },
                onOpenDrawer = { screen = Screen.DRAWER }
            )
        }

        AnimatedVisibility(
            visible = screen == Screen.DRAWER,
            enter = slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(180)) { it / 3 } + fadeOut(tween(180))
        ) {
            AppDrawer(
                state = drawerState,
                iconSizeDp = homeState.settings.iconSizeDp,
                onQueryChange = drawerViewModel::onQueryChange,
                onAppClick = { drawerViewModel.launchApp(it) },
                onAppLongClick = { app ->
                    contextMenuTarget = ContextMenuTarget(app, inDock = false, inDrawerOnly = true)
                },
                onSwipeDownToClose = { screen = Screen.HOME }
            )
        }

        AnimatedVisibility(
            visible = screen == Screen.SETTINGS,
            enter = slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(180)) { it / 3 } + fadeOut(tween(180))
        ) {
            SettingsScreen(viewModel = settingsViewModel, onBack = { screen = Screen.HOME })
        }
    }

    // Long-press-empty-area customization entry point: currently offers the two most
    // useful actions (open full app drawer to add something, or open Settings). Kept
    // as a simple dialog so it never blocks the home screen for long.
    if (showAddToHomeSheet) {
        AlertDialog(
            onDismissRequest = { showAddToHomeSheet = false },
            title = { Text("Customize home screen") },
            text = { Text("Open the app drawer to add apps to this page, or open Settings to change grid size, theme, and more.") },
            confirmButton = {
                TextButton(onClick = {
                    showAddToHomeSheet = false
                    screen = Screen.DRAWER
                }) { Text("Add apps") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddToHomeSheet = false
                    screen = Screen.SETTINGS
                }) { Text("Settings") }
            }
        )
    }

    contextMenuTarget?.let { target ->
        AppContextMenu(
            target = target,
            onDismiss = { contextMenuTarget = null },
            onAppInfo = {
                homeViewModel.openAppInfo(target.app)
                contextMenuTarget = null
            },
            onUninstall = {
                drawerViewModel.requestUninstall(target.app)
                contextMenuTarget = null
            },
            onToggleDock = {
                if (target.inDock) homeViewModel.removeFromDock(target.app) else homeViewModel.addToDock(target.app)
                contextMenuTarget = null
            },
            onAddToHome = {
                homeViewModel.placeOnHome(target.app, page = 0, row = 0, column = 0)
                contextMenuTarget = null
                screen = Screen.HOME
            },
            onRemoveFromHome = {
                homeViewModel.removeFromHome(target.app)
                contextMenuTarget = null
            }
        )
    }
}

@Composable
private fun AppContextMenu(
    target: ContextMenuTarget,
    onDismiss: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onToggleDock: () -> Unit,
    onAddToHome: () -> Unit,
    onRemoveFromHome: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(target.app.label) },
        text = {
            androidx.compose.foundation.layout.Column {
                MenuAction("App info", onAppInfo)
                if (target.inDrawerOnly) {
                    MenuAction("Add to home screen", onAddToHome)
                } else {
                    MenuAction(if (target.inDock) "Remove from dock" else "Add to dock", onToggleDock)
                    MenuAction("Remove from home screen", onRemoveFromHome)
                }
                MenuAction("Uninstall", onUninstall)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun MenuAction(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label)
    }
}
