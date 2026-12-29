package com.metrorust.launcher.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.metrorust.launcher.data.LauncherRepository
import com.metrorust.launcher.model.CategorizedApp
import com.metrorust.launcher.model.CategoryGroup
import com.metrorust.launcher.model.DrawerMode
import com.metrorust.launcher.model.LauncherSettings
import com.metrorust.launcher.model.TileItem
import com.metrorust.launcher.model.TileSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<CategorizedApp> = emptyList(),
    val filteredApps: List<CategorizedApp> = emptyList(),
    val categories: List<CategoryGroup> = emptyList(),
    val pinnedTiles: List<TileItem> = emptyList(),
    val searchQuery: String = "",
    val drawerMode: DrawerMode = DrawerMode.CATEGORIES,
    val editingTileId: String? = null,
    val settings: LauncherSettings = LauncherSettings()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = LauncherRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        LauncherUiState(settings = repo.loadSettings())
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val cols = _uiState.value.settings.columns
            val payload = repo.loadAndCategorizeApps(cols)
            val installedPkgs = payload.allApps.map { it.packageName }.toSet()

            val savedTiles = repo.loadSavedTiles()
            val tilesToShow = if (savedTiles != null && savedTiles.isNotEmpty()) {
                val valid = savedTiles.filter {
                    it.packageName == "__CLOCK_LIVE__" || installedPkgs.contains(it.packageName)
                }
                repo.packTilesInRust(valid, cols)
            } else {
                repo.saveTiles(payload.defaultTiles)
                payload.defaultTiles
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    allApps = payload.allApps,
                    filteredApps = payload.allApps,
                    categories = payload.categories,
                    pinnedTiles = tilesToShow
                )
            }

            val q = _uiState.value.searchQuery
            if (q.isNotBlank()) {
                updateSearchQuery(q)
            }
        }
    }

    suspend fun getAppIcon(packageName: String): ImageBitmap? = repo.loadIcon(packageName)

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            val results = repo.searchInRust(_uiState.value.allApps, query)
            _uiState.update { it.copy(filteredApps = results) }
        }
    }

    fun setDrawerMode(mode: DrawerMode) {
        _uiState.update { it.copy(drawerMode = mode) }
    }

    fun setEditingTile(tileId: String?) {
        _uiState.update { it.copy(editingTileId = tileId) }
    }

    fun pinAppToStart(app: CategorizedApp) {
        viewModelScope.launch {
            val current = _uiState.value.pinnedTiles.toMutableList()
            if (current.any { it.packageName == app.packageName }) return@launch

            current.add(
                TileItem(
                    id = "tile_${app.packageName}_${System.currentTimeMillis()}",
                    packageName = app.packageName,
                    label = app.label,
                    categoryName = app.categoryName,
                    size = TileSize.MEDIUM,
                    accentHex = null
                )
            )
            val packed = repo.packTilesInRust(current, _uiState.value.settings.columns)
            repo.saveTiles(packed)
            _uiState.update { it.copy(pinnedTiles = packed) }
        }
    }

    fun unpinTile(tileId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.pinnedTiles.filterNot { it.id == tileId }
            val packed = repo.packTilesInRust(updated, _uiState.value.settings.columns)
            repo.saveTiles(packed)
            _uiState.update { it.copy(pinnedTiles = packed, editingTileId = null) }
        }
    }

    fun cycleTileSize(tileId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.pinnedTiles.map { tile ->
                if (tile.id == tileId) tile.copy(size = tile.size.next()) else tile
            }
            val packed = repo.packTilesInRust(updated, _uiState.value.settings.columns)
            repo.saveTiles(packed)
            _uiState.update { it.copy(pinnedTiles = packed) }
        }
    }

    fun moveTile(tileId: String, delta: Int) {
        viewModelScope.launch {
            val list = _uiState.value.pinnedTiles.toMutableList()
            val idx = list.indexOfFirst { it.id == tileId }
            if (idx == -1) return@launch
            val newIdx = (idx + delta).coerceIn(0, list.lastIndex)
            if (newIdx == idx) return@launch
            val item = list.removeAt(idx)
            list.add(newIdx, item)
            val packed = repo.packTilesInRust(list, _uiState.value.settings.columns)
            repo.saveTiles(packed)
            _uiState.update { it.copy(pinnedTiles = packed) }
        }
    }

    fun resetStartScreenAutoLayout() {
        viewModelScope.launch {
            repo.clearSavedTiles()
            refreshApps()
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val oldCols = _uiState.value.settings.columns
        val updated = transform(_uiState.value.settings)
        repo.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }

        if (updated.columns != oldCols) {
            viewModelScope.launch {
                val packed = repo.packTilesInRust(_uiState.value.pinnedTiles, updated.columns)
                repo.saveTiles(packed)
                _uiState.update { it.copy(pinnedTiles = packed) }
            }
        }
    }

    fun launchApp(packageName: String) {
        val ctx = getApplication<Application>().applicationContext
        val launchIntent = ctx.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(launchIntent)
        }
    }

    fun openAppInfo(packageName: String) {
        val ctx = getApplication<Application>().applicationContext
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    }

    fun uninstallApp(packageName: String) {
        val ctx = getApplication<Application>().applicationContext
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    }

    fun openDefaultHomeSettings() {
        val ctx = getApplication<Application>().applicationContext
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    }
}
