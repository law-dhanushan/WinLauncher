package com.metrorust.launcher.model

import com.google.gson.annotations.SerializedName

data class RawApp(
    @SerializedName("package_name") val packageName: String,
    @SerializedName("label") val label: String,
    @SerializedName("android_category") val androidCategory: Int,
    @SerializedName("is_system_app") val isSystemApp: Boolean
)

data class CategorizedApp(
    @SerializedName("package_name") val packageName: String,
    @SerializedName("label") val label: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("accent_hex") val accentHex: String,
    @SerializedName("sort_letter") val sortLetter: String,
    @SerializedName("priority_score") val priorityScore: Int
)

data class CategoryGroup(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("accent_hex") val accentHex: String,
    @SerializedName("order") val order: Int,
    @SerializedName("apps") val apps: List<CategorizedApp>
)

enum class TileSize {
    @SerializedName("SMALL") SMALL,
    @SerializedName("MEDIUM") MEDIUM,
    @SerializedName("WIDE") WIDE;

    fun next(): TileSize = when (this) {
        SMALL -> MEDIUM
        MEDIUM -> WIDE
        WIDE -> SMALL
    }

    fun spanCols(): Int = when (this) {
        SMALL -> 1
        MEDIUM -> 2
        WIDE -> 4
    }

    fun spanRows(): Int = when (this) {
        SMALL -> 1
        MEDIUM -> 2
        WIDE -> 2
    }
}

data class TileItem(
    @SerializedName("id") val id: String,
    @SerializedName("package_name") val packageName: String,
    @SerializedName("label") val label: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("size") val size: TileSize,
    @SerializedName("accent_hex") val accentHex: String? = null,
    @SerializedName("row") val row: Int = 0,
    @SerializedName("col") val col: Int = 0
)

data class LauncherPayload(
    @SerializedName("total_apps") val totalApps: Int = 0,
    @SerializedName("all_apps") val allApps: List<CategorizedApp> = emptyList(),
    @SerializedName("categories") val categories: List<CategoryGroup> = emptyList(),
    @SerializedName("default_tiles") val defaultTiles: List<TileItem> = emptyList()
)

data class SearchResult(
    @SerializedName("app") val app: CategorizedApp,
    @SerializedName("score") val score: Int
)

enum class DrawerMode {
    CATEGORIES,
    ALPHABETICAL
}

data class LauncherSettings(
    val accentHex: String = "#0078D7",
    val tileOpacity: Float = 0.84f,
    val showWallpaper: Boolean = true,
    val columns: Int = 4,
    val useCategoryTileColors: Boolean = false
)

val METRO_ACCENT_PALETTE = listOf(
    "Cobalt" to "#0078D7",
    "Emerald" to "#107C10",
    "Crimson" to "#E81123",
    "Teal" to "#008272",
    "Violet" to "#744DA9",
    "Tangerine" to "#D83B01",
    "Cyan" to "#0099BC",
    "Magenta" to "#C239B3",
    "Amber" to "#CA5010",
    "Steel" to "#4C4A48",
    "Indigo" to "#4A5459",
    "Midnight" to "#1F1F1F"
)
