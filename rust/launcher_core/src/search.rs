use crate::models::{CategorizedApp, SearchResult};

fn is_subsequence(needle: &str, haystack: &str) -> bool {
    let mut n_chars = needle.chars();
    let mut current = match n_chars.next() {
        Some(c) => c,
        None => return true,
    };

    for h in haystack.chars() {
        if h == current {
            match n_chars.next() {
                Some(next_c) => current = next_c,
                None => return true,
            }
        }
    }
    false
}

pub fn search_apps(apps: &[CategorizedApp], query: &str) -> Vec<SearchResult> {
    let q = query.trim().to_lowercase();
    if q.is_empty() {
        return apps
            .iter()
            .cloned()
            .map(|app| SearchResult { app, score: 100 })
            .collect();
    }

    let mut results: Vec<SearchResult> = apps
        .iter()
        .filter_map(|app| {
            let label = app.label.to_lowercase();
            let category = app.category_name.to_lowercase();
            let pkg = app.package_name.to_lowercase();

            let score = if label == q {
                1000
            } else if label.starts_with(&q) {
                850 - (label.len() as i32).min(50)
            } else if label.split_whitespace().any(|w| w.starts_with(&q)) {
                720
            } else if label.contains(&q) {
                600
            } else if category.starts_with(&q) || category.contains(&q) {
                480
            } else if is_subsequence(&q, &label) {
                360
            } else if pkg.contains(&q) {
                250
            } else {
                return None;
            };

            Some(SearchResult {
                app: app.clone(),
                score,
            })
        })
        .collect();

    results.sort_by(|a, b| {
        b.score
            .cmp(&a.score)
            .then_with(|| a.app.label.to_lowercase().cmp(&b.app.label.to_lowercase()))
    });

    results
}
