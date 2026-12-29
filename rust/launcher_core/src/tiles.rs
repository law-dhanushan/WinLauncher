use crate::models::{CategorizedApp, TileItem, TileSize};

pub fn pack_tiles(mut tiles: Vec<TileItem>, columns: u32) -> Vec<TileItem> {
    let cols = columns.max(4) as usize;
    let mut occupied: Vec<Vec<bool>> = Vec::new();

    for tile in &mut tiles {
        let mut w = tile.size.span_cols() as usize;
        let h = tile.size.span_rows() as usize;
        if w > cols {
            w = cols;
        }

        'place: for r in 0..1000usize {
            while occupied.len() < r + h {
                occupied.push(vec![false; cols]);
            }

            for c in 0..=(cols - w) {
                let mut fits = true;
                for dr in 0..h {
                    for dc in 0..w {
                        if occupied[r + dr][c + dc] {
                            fits = false;
                            break;
                        }
                    }
                    if !fits {
                        break;
                    }
                }

                if fits {
                    for dr in 0..h {
                        for dc in 0..w {
                            occupied[r + dr][c + dc] = true;
                        }
                    }
                    tile.row = r as u32;
                    tile.col = c as u32;
                    break 'place;
                }
            }
        }
    }

    tiles
}

pub fn generate_default_start_screen(all_apps: &[CategorizedApp], columns: u32) -> Vec<TileItem> {
    let mut ranked: Vec<&CategorizedApp> = all_apps.iter().collect();
    ranked.sort_by(|a, b| {
        b.priority_score
            .cmp(&a.priority_score)
            .then_with(|| a.label.to_lowercase().cmp(&b.label.to_lowercase()))
    });

    let mut tiles: Vec<TileItem> = Vec::new();

    tiles.push(TileItem {
        id: "tile_clock_live".to_string(),
        package_name: "__CLOCK_LIVE__".to_string(),
        label: "Start".to_string(),
        category_name: "Live Tile".to_string(),
        size: TileSize::Wide,
        accent_hex: None,
        row: 0,
        col: 0,
    });

    let max_pinned = 12usize;
    let mut selected: Vec<&CategorizedApp> = Vec::new();

    let mut per_cat_count = std::collections::HashMap::<&str, usize>::new();
    for app in &ranked {
        if selected.len() >= max_pinned {
            break;
        }
        let count = per_cat_count.entry(app.category_id.as_str()).or_insert(0);
        if *count < 2 {
            selected.push(app);
            *count += 1;
        }
    }

    if selected.len() < max_pinned {
        for app in &ranked {
            if selected.len() >= max_pinned {
                break;
            }
            if !selected.iter().any(|s| s.package_name == app.package_name) {
                selected.push(app);
            }
        }
    }

    let size_pattern = [
        TileSize::Medium,
        TileSize::Medium,
        TileSize::Wide,
        TileSize::Small,
        TileSize::Small,
        TileSize::Small,
        TileSize::Small,
        TileSize::Medium,
        TileSize::Medium,
        TileSize::Wide,
        TileSize::Medium,
        TileSize::Medium,
    ];

    for (idx, app) in selected.into_iter().enumerate() {
        let size = size_pattern.get(idx).copied().unwrap_or(TileSize::Medium);
        tiles.push(TileItem {
            id: format!("tile_{}", app.package_name),
            package_name: app.package_name.clone(),
            label: app.label.clone(),
            category_name: app.category_name.clone(),
            size,
            accent_hex: None,
            row: 0,
            col: 0,
        });
    }

    pack_tiles(tiles, columns)
}
