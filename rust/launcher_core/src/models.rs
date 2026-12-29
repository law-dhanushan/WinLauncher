use serde::{Deserialize, Serialize};

/// Raw installed app metadata sent from Android PackageManager via JNI
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct RawApp {
    pub package_name: String,
    pub label: String,
    /// Android ApplicationInfo.category (-1 = UNDEFINED, 0 = GAME, 1 = AUDIO, 2 = VIDEO,
    /// 3 = IMAGE, 4 = SOCIAL, 5 = NEWS, 6 = MAPS, 7 = PRODUCTIVITY, 8 = ACCESSIBILITY)
    pub android_category: i32,
    pub is_system_app: bool,
}

/// Categorized app output returned to Android UI
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct CategorizedApp {
    pub package_name: String,
    pub label: String,
    pub category_id: String,
    pub category_name: String,
    pub accent_hex: String,
    pub sort_letter: String,
    pub priority_score: i32,
}

/// Category summary group for the Auto-Organized Category Drawer
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct CategoryGroup {
    pub id: String,
    pub name: String,
    pub accent_hex: String,
    pub order: u8,
    pub apps: Vec<CategorizedApp>,
}

/// Windows 10 Mobile Tile Sizes (Small = 1x1, Medium = 2x2, Wide = 4x2)
#[derive(Debug, Clone, Copy, PartialEq, Eq, Deserialize, Serialize)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum TileSize {
    Small,
    Medium,
    Wide,
}

impl TileSize {
    pub fn span_cols(self) -> u8 {
        match self {
            TileSize::Small => 1,
            TileSize::Medium => 2,
            TileSize::Wide => 4,
        }
    }

    pub fn span_rows(self) -> u8 {
        match self {
            TileSize::Small => 1,
            TileSize::Medium => 2,
            TileSize::Wide => 2,
        }
    }
}

/// A pinned Start Screen tile
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct TileItem {
    pub id: String,
    pub package_name: String,
    pub label: String,
    pub category_name: String,
    pub size: TileSize,
    pub accent_hex: Option<String>,
    pub row: u32,
    pub col: u32,
}

/// Complete processed launcher payload returned from Rust to Kotlin
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct LauncherPayload {
    pub total_apps: usize,
    pub all_apps: Vec<CategorizedApp>,
    pub categories: Vec<CategoryGroup>,
    pub default_tiles: Vec<TileItem>,
}

/// Ranked search result
#[derive(Debug, Clone, Deserialize, Serialize)]
pub struct SearchResult {
    pub app: CategorizedApp,
    pub score: i32,
}
