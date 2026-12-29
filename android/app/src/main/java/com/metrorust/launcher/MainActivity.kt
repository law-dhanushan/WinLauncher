package com.metrorust.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.metrorust.launcher.ui.AllAppsScreen
import com.metrorust.launcher.ui.SettingsOverlay
import com.metrorust.launcher.ui.StartScreen
import com.metrorust.launcher.ui.parseHexColor
import com.metrorust.launcher.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, filter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(packageReceiver, filter)
        }

        setContent {
            val state by viewModel.uiState.collectAsState()
            val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
            val scope = rememberCoroutineScope()
            var showSettings by remember { mutableStateOf(false) }

            // Smooth native launcher back-button navigation
            BackHandler(enabled = true) {
                when {
                    showSettings -> showSettings = false
                    state.editingTileId != null -> viewModel.setEditingTile(null)
                    pagerState.currentPage != 0 -> scope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                }
            }

            val rootBg = if (state.settings.showWallpaper) {
                Color.Black.copy(alpha = 0.25f)
            } else {
                Color.Black
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(rootBg)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = parseHexColor(state.settings.accentHex),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = 1
                    ) { page ->
                        when (page) {
                            0 -> StartScreen(
                                tiles = state.pinnedTiles,
                                allApps = state.allApps,
                                settings = state.settings,
                                editingTileId = state.editingTileId,
                                onTileClick = { tile ->
                                    if (tile.packageName != "__CLOCK_LIVE__") {
                                        viewModel.launchApp(tile.packageName)
                                    }
                                },
                                onTileLongPress = { tile ->
                                    viewModel.setEditingTile(tile.id)
                                },
                                onClearEdit = { viewModel.setEditingTile(null) },
                                onUnpin = { viewModel.unpinTile(it) },
                                onCycleSize = { viewModel.cycleTileSize(it) },
                                onMoveTile = { id, delta -> viewModel.moveTile(id, delta) },
                                onOpenAllApps = {
                                    scope.launch { pagerState.animateScrollToPage(1) }
                                },
                                onOpenSettings = { showSettings = true },
                                loadIcon = { pkg -> viewModel.getAppIcon(pkg) }
                            )

                            1 -> AllAppsScreen(
                                allApps = state.allApps,
                                filteredApps = state.filteredApps,
                                categories = state.categories,
                                searchQuery = state.searchQuery,
                                drawerMode = state.drawerMode,
                                settings = state.settings,
                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                onModeChange = { viewModel.setDrawerMode(it) },
                                onLaunchApp = { viewModel.launchApp(it) },
                                onPinApp = { app ->
                                    viewModel.pinAppToStart(app)
                                    scope.launch { pagerState.animateScrollToPage(0) }
                                },
                                onOpenInfo = { viewModel.openAppInfo(it) },
                                onUninstall = { viewModel.uninstallApp(it) },
                                loadIcon = { pkg -> viewModel.getAppIcon(pkg) }
                            )
                        }
                    }
                }

                if (showSettings) {
                    SettingsOverlay(
                        settings = state.settings,
                        onUpdateSettings = { viewModel.updateSettings(it) },
                        onResetAutoLayout = { viewModel.resetStartScreenAutoLayout() },
                        onOpenDefaultLauncher = { viewModel.openDefaultHomeSettings() },
                        onClose = { showSettings = false }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(packageReceiver)
        } catch (_: Exception) {
        }
    }
}
