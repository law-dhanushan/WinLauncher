package com.metrorust.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.metrorust.launcher.bridge.RustBridge
import com.metrorust.launcher.model.CategorizedApp
import com.metrorust.launcher.model.LauncherPayload
import com.metrorust.launcher.model.LauncherSettings
import com.metrorust.launcher.model.RawApp
import com.metrorust.launcher.model.SearchResult
import com.metrorust.launcher.model.TileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LauncherRepository(private val context: Context) {

    private val gson = Gson()
    private val prefs = context.getSharedPreferences("metrorust_prefs", Context.MODE_PRIVATE)
    private val iconCache = LruCache<String, ImageBitmap>(200)

    suspend fun loadAndCategorizeApps(columns: Int): LauncherPayload = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val myPkg = context.packageName
        val seen = HashSet<String>()
        val rawApps = ArrayList<RawApp>(resolveInfos.size)

        for (info in resolveInfos) {
            val pkg = info.activityInfo.packageName
            if (pkg == myPkg || !seen.add(pkg)) continue

            val appInfo = info.activityInfo.applicationInfo
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            val androidCategory = appInfo.category
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

            rawApps.add(
                RawApp(
                    packageName = pkg,
                    label = label,
                    androidCategory = androidCategory,
                    isSystemApp = isSystem
                )
            )
        }

        val rawJson = gson.toJson(rawApps)
        val resultJson = RustBridge.processApps(rawJson, columns)
        gson.fromJson(resultJson, LauncherPayload::class.java) ?: LauncherPayload()
    }

    suspend fun searchInRust(apps: List<CategorizedApp>, query: String): List<CategorizedApp> =
        withContext(Dispatchers.Default) {
            val appsJson = gson.toJson(apps)
            val resultJson = RustBridge.searchApps(appsJson, query)
            val type = object : TypeToken<List<SearchResult>>() {}.type
            val results: List<SearchResult> = gson.fromJson(resultJson, type) ?: emptyList()
            results.map { it.app }
        }

    suspend fun packTilesInRust(tiles: List<TileItem>, columns: Int): List<TileItem> =
        withContext(Dispatchers.Default) {
            val tilesJson = gson.toJson(tiles)
            val resultJson = RustBridge.packTiles(tilesJson, columns)
            val type = object : TypeToken<List<TileItem>>() {}.type
            gson.fromJson(resultJson, type) ?: tiles
        }

    suspend fun loadIcon(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache.get(packageName)?.let { return@withContext it }
        try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = drawableToBitmap(drawable, 128).asImageBitmap()
            iconCache.put(packageName, bmp)
            bmp
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    fun loadSavedTiles(): List<TileItem>? {
        val json = prefs.getString("pinned_tiles_v1", null) ?: return null
        return try {
            val type = object : TypeToken<List<TileItem>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            null
        }
    }

    fun saveTiles(tiles: List<TileItem>) {
        prefs.edit().putString("pinned_tiles_v1", gson.toJson(tiles)).apply()
    }

    fun clearSavedTiles() {
        prefs.edit().remove("pinned_tiles_v1").apply()
    }

    fun loadSettings(): LauncherSettings {
        return LauncherSettings(
            accentHex = prefs.getString("accent_hex", "#0078D7") ?: "#0078D7",
            tileOpacity = prefs.getFloat("tile_opacity", 0.84f),
            showWallpaper = prefs.getBoolean("show_wallpaper", true),
            columns = prefs.getInt("columns", 4),
            useCategoryTileColors = prefs.getBoolean("use_cat_colors", false)
        )
    }

    fun saveSettings(settings: LauncherSettings) {
        prefs.edit()
            .putString("accent_hex", settings.accentHex)
            .putFloat("tile_opacity", settings.tileOpacity)
            .putBoolean("show_wallpaper", settings.showWallpaper)
            .putInt("columns", settings.columns)
            .putBoolean("use_cat_colors", settings.useCategoryTileColors)
            .apply()
    }
}
