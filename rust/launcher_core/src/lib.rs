pub mod categorizer;
pub mod models;
pub mod search;
pub mod tiles;

use jni::objects::{JClass, JString};
use jni::sys::{jint, jstring};
use jni::JNIEnv;
use models::{CategorizedApp, LauncherPayload, RawApp, TileItem};

pub fn process_apps_json(apps_json: &str, columns: u32) -> Result<String, String> {
    let raw_apps: Vec<RawApp> =
        serde_json::from_str(apps_json).map_err(|e| format!("Invalid raw apps JSON: {e}"))?;

    let (all_apps, categories) = categorizer::categorize_all(&raw_apps);
    let default_tiles = tiles::generate_default_start_screen(&all_apps, columns);

    let payload = LauncherPayload {
        total_apps: all_apps.len(),
        all_apps,
        categories,
        default_tiles,
    };

    serde_json::to_string(&payload).map_err(|e| format!("Serialization error: {e}"))
}

pub fn search_apps_json(apps_json: &str, query: &str) -> Result<String, String> {
    let apps: Vec<CategorizedApp> =
        serde_json::from_str(apps_json).map_err(|e| format!("Invalid apps JSON: {e}"))?;
    let results = search::search_apps(&apps, query);
    serde_json::to_string(&results).map_err(|e| format!("Serialization error: {e}"))
}

pub fn pack_tiles_json(tiles_json: &str, columns: u32) -> Result<String, String> {
    let items: Vec<TileItem> =
        serde_json::from_str(tiles_json).map_err(|e| format!("Invalid tiles JSON: {e}"))?;
    let packed = tiles::pack_tiles(items, columns);
    serde_json::to_string(&packed).map_err(|e| format!("Serialization error: {e}"))
}

fn to_jstring(env: &mut JNIEnv, value: &str) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_metrorust_launcher_bridge_RustBridge_processApps(
    mut env: JNIEnv,
    _class: JClass,
    apps_json: JString,
    columns: jint,
) -> jstring {
    let input: String = match env.get_string(&apps_json) {
        Ok(s) => s.into(),
        Err(_) => return to_jstring(&mut env, r#"{"error":"Failed to read apps_json"}"#),
    };

    let cols = if columns >= 4 { columns as u32 } else { 4 };
    match process_apps_json(&input, cols) {
        Ok(json) => to_jstring(&mut env, &json),
        Err(err) => to_jstring(&mut env, &format!(r#"{{"error":"{}"}}"#, err.replace('"', "'"))),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_metrorust_launcher_bridge_RustBridge_searchApps(
    mut env: JNIEnv,
    _class: JClass,
    apps_json: JString,
    query: JString,
) -> jstring {
    let apps_str: String = match env.get_string(&apps_json) {
        Ok(s) => s.into(),
        Err(_) => return to_jstring(&mut env, "[]"),
    };
    let query_str: String = match env.get_string(&query) {
        Ok(s) => s.into(),
        Err(_) => return to_jstring(&mut env, "[]"),
    };

    match search_apps_json(&apps_str, &query_str) {
        Ok(json) => to_jstring(&mut env, &json),
        Err(_) => to_jstring(&mut env, "[]"),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_metrorust_launcher_bridge_RustBridge_packTiles(
    mut env: JNIEnv,
    _class: JClass,
    tiles_json: JString,
    columns: jint,
) -> jstring {
    let tiles_str: String = match env.get_string(&tiles_json) {
        Ok(s) => s.into(),
        Err(_) => return to_jstring(&mut env, "[]"),
    };
    let cols = if columns >= 4 { columns as u32 } else { 4 };

    match pack_tiles_json(&tiles_str, cols) {
        Ok(json) => to_jstring(&mut env, &json),
        Err(_) => to_jstring(&mut env, "[]"),
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use models::TileSize;

    #[test]
    fn test_categorization_and_packing() {
        let sample = vec![
            RawApp {
                package_name: "com.whatsapp".into(),
                label: "WhatsApp".into(),
                android_category: 4,
                is_system_app: false,
            },
            RawApp {
                package_name: "net.metaquotes.metatrader5".into(),
                label: "MetaTrader 5".into(),
                android_category: -1,
                is_system_app: false,
            },
            RawApp {
                package_name: "com.spotify.music".into(),
                label: "Spotify".into(),
                android_category: 1,
                is_system_app: false,
            },
            RawApp {
                package_name: "com.sec.android.app.camera".into(),
                label: "Camera".into(),
                android_category: 3,
                is_system_app: true,
            },
            RawApp {
                package_name: "org.lichess.mobileapp".into(),
                label: "Lichess".into(),
                android_category: 0,
                is_system_app: false,
            },
        ];

        let json = serde_json::to_string(&sample).unwrap();
        let out_json = process_apps_json(&json, 4).unwrap();
        let payload: LauncherPayload = serde_json::from_str(&out_json).unwrap();

        assert_eq!(payload.total_apps, 5);
        assert!(payload.categories.iter().any(|c| c.id == "finance"));
        assert!(payload.categories.iter().any(|c| c.id == "communication"));
        assert!(payload.categories.iter().any(|c| c.id == "games"));
        assert!(!payload.default_tiles.is_empty());
        assert_eq!(payload.default_tiles[0].size, TileSize::Wide);
    }

    #[test]
    fn test_fuzzy_and_category_search() {
        let sample = vec![
            RawApp {
                package_name: "com.whatsapp".into(),
                label: "WhatsApp".into(),
                android_category: -1,
                is_system_app: false,
            },
            RawApp {
                package_name: "net.metaquotes.metatrader5".into(),
                label: "MetaTrader 5".into(),
                android_category: -1,
                is_system_app: false,
            },
        ];

        let (apps, _) = categorizer::categorize_all(&sample);

        let res1 = search::search_apps(&apps, "wapp");
        assert_eq!(res1.len(), 1);
        assert_eq!(res1[0].app.label, "WhatsApp");

        let res2 = search::search_apps(&apps, "trading");
        assert_eq!(res2.len(), 1);
        assert_eq!(res2[0].app.label, "MetaTrader 5");
    }
}
