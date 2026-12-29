use crate::models::{CategorizedApp, CategoryGroup, RawApp};
use std::collections::HashMap;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum AppCategory {
    Communication,
    Social,
    Finance,
    Productivity,
    Media,
    Photography,
    Games,
    Navigation,
    Shopping,
    NewsReading,
    HealthFitness,
    ToolsSystem,
}

impl AppCategory {
    pub fn id(self) -> &'static str {
        match self {
            AppCategory::Communication => "communication",
            AppCategory::Social => "social",
            AppCategory::Finance => "finance",
            AppCategory::Productivity => "productivity",
            AppCategory::Media => "media",
            AppCategory::Photography => "photography",
            AppCategory::Games => "games",
            AppCategory::Navigation => "navigation",
            AppCategory::Shopping => "shopping",
            AppCategory::NewsReading => "news_reading",
            AppCategory::HealthFitness => "health_fitness",
            AppCategory::ToolsSystem => "tools_system",
        }
    }

    pub fn display_name(self) -> &'static str {
        match self {
            AppCategory::Communication => "Communication",
            AppCategory::Social => "Social",
            AppCategory::Finance => "Finance & Trading",
            AppCategory::Productivity => "Productivity",
            AppCategory::Media => "Media & Music",
            AppCategory::Photography => "Photos & Camera",
            AppCategory::Games => "Games",
            AppCategory::Navigation => "Maps & Travel",
            AppCategory::Shopping => "Shopping & Food",
            AppCategory::NewsReading => "News & Reading",
            AppCategory::HealthFitness => "Health & Fitness",
            AppCategory::ToolsSystem => "Tools & System",
        }
    }

    pub fn accent_hex(self) -> &'static str {
        match self {
            AppCategory::Communication => "#107C10",
            AppCategory::Social => "#0078D7",
            AppCategory::Finance => "#008272",
            AppCategory::Productivity => "#2B579A",
            AppCategory::Media => "#E81123",
            AppCategory::Photography => "#744DA9",
            AppCategory::Games => "#107C10",
            AppCategory::Navigation => "#0099BC",
            AppCategory::Shopping => "#D83B01",
            AppCategory::NewsReading => "#C239B3",
            AppCategory::HealthFitness => "#00B294",
            AppCategory::ToolsSystem => "#4C4A48",
        }
    }

    pub fn order(self) -> u8 {
        match self {
            AppCategory::Communication => 1,
            AppCategory::Social => 2,
            AppCategory::Productivity => 3,
            AppCategory::Finance => 4,
            AppCategory::Media => 5,
            AppCategory::Photography => 6,
            AppCategory::Navigation => 7,
            AppCategory::Shopping => 8,
            AppCategory::NewsReading => 9,
            AppCategory::Games => 10,
            AppCategory::HealthFitness => 11,
            AppCategory::ToolsSystem => 12,
        }
    }
}

const PACKAGE_PREFIX_RULES: &[(&str, AppCategory, i32)] = &[
    // Communication
    ("com.whatsapp", AppCategory::Communication, 100),
    ("org.telegram", AppCategory::Communication, 95),
    ("org.thoughtcrime.securesms", AppCategory::Communication, 90),
    ("com.viber", AppCategory::Communication, 85),
    ("com.google.android.dialer", AppCategory::Communication, 100),
    ("com.samsung.android.dialer", AppCategory::Communication, 100),
    ("com.android.dialer", AppCategory::Communication, 100),
    ("com.google.android.apps.messaging", AppCategory::Communication, 98),
    ("com.samsung.android.messaging", AppCategory::Communication, 98),
    ("com.google.android.gm", AppCategory::Communication, 95),
    ("com.microsoft.office.outlook", AppCategory::Communication, 92),
    ("com.discord", AppCategory::Communication, 85),
    ("us.zoom", AppCategory::Communication, 85),
    ("com.microsoft.teams", AppCategory::Communication, 85),
    ("com.truecaller", AppCategory::Communication, 85),
    ("com.facebook.orca", AppCategory::Communication, 90),
    // Social
    ("com.facebook.katana", AppCategory::Social, 92),
    ("com.facebook.lite", AppCategory::Social, 90),
    ("com.instagram.android", AppCategory::Social, 95),
    ("com.instagram.barcelona", AppCategory::Social, 85),
    ("com.twitter.android", AppCategory::Social, 90),
    ("com.reddit.frontpage", AppCategory::Social, 88),
    ("com.linkedin.android", AppCategory::Social, 86),
    ("com.zhiliaoapp.musically", AppCategory::Social, 85),
    ("com.snapchat.android", AppCategory::Social, 85),
    ("com.pinterest", AppCategory::Social, 80),
    // Finance & Trading
    ("net.metaquotes", AppCategory::Finance, 90),
    ("com.tradingview", AppCategory::Finance, 88),
    ("com.binance", AppCategory::Finance, 88),
    ("com.bybit", AppCategory::Finance, 86),
    ("com.google.android.apps.nbu.paisa", AppCategory::Finance, 92),
    ("com.google.android.apps.walletnfcrel", AppCategory::Finance, 90),
    ("com.phonepe", AppCategory::Finance, 90),
    ("net.one97.paytm", AppCategory::Finance, 90),
    ("com.paypal", AppCategory::Finance, 85),
    ("com.transferwise", AppCategory::Finance, 85),
    ("com.frimi", AppCategory::Finance, 88),
    ("com.commercialbank", AppCategory::Finance, 88),
    ("com.sampath", AppCategory::Finance, 88),
    ("com.hnb", AppCategory::Finance, 88),
    ("com.boc", AppCategory::Finance, 88),
    ("com.dialog.genie", AppCategory::Finance, 85),
    // Productivity
    ("com.google.android.apps.docs", AppCategory::Productivity, 88),
    ("com.google.android.calendar", AppCategory::Productivity, 92),
    ("com.samsung.android.calendar", AppCategory::Productivity, 92),
    ("com.samsung.android.app.notes", AppCategory::Productivity, 90),
    ("com.google.android.keep", AppCategory::Productivity, 86),
    ("com.microsoft.office", AppCategory::Productivity, 88),
    ("com.microsoft.skydrive", AppCategory::Productivity, 84),
    ("com.dropbox", AppCategory::Productivity, 82),
    ("notion.id", AppCategory::Productivity, 86),
    ("md.obsidian", AppCategory::Productivity, 86),
    ("com.adobe.reader", AppCategory::Productivity, 84),
    ("com.google.android.apps.bard", AppCategory::Productivity, 92),
    ("com.openai.chatgpt", AppCategory::Productivity, 92),
    ("com.anthropic.claude", AppCategory::Productivity, 90),
    ("com.github.android", AppCategory::Productivity, 85),
    // Media & Entertainment
    ("com.spotify.music", AppCategory::Media, 95),
    ("com.google.android.youtube", AppCategory::Media, 96),
    ("com.google.android.apps.youtube.music", AppCategory::Media, 92),
    ("com.netflix.mediaclient", AppCategory::Media, 90),
    ("com.amazon.avod", AppCategory::Media, 86),
    ("in.startv.hotstar", AppCategory::Media, 86),
    ("org.videolan.vlc", AppCategory::Media, 85),
    ("com.mxtech.videoplayer", AppCategory::Media, 84),
    ("com.shazam", AppCategory::Media, 80),
    ("com.soundcloud", AppCategory::Media, 80),
    // Photography & Camera
    ("com.sec.android.app.camera", AppCategory::Photography, 98),
    ("com.google.android.GoogleCamera", AppCategory::Photography, 98),
    ("com.android.camera", AppCategory::Photography, 96),
    ("com.sec.android.gallery3d", AppCategory::Photography, 94),
    ("com.google.android.apps.photos", AppCategory::Photography, 94),
    ("com.adobe.lrmobile", AppCategory::Photography, 85),
    ("com.niksoftware.snapseed", AppCategory::Photography, 84),
    ("com.canva.editor", AppCategory::Photography, 86),
    ("com.lemon.lvoverseas", AppCategory::Photography, 84),
    // Games
    ("com.github.stenzek.duckstation", AppCategory::Games, 85),
    ("org.lichess", AppCategory::Games, 86),
    ("com.chess", AppCategory::Games, 86),
    ("com.supercell", AppCategory::Games, 85),
    ("com.pubg", AppCategory::Games, 85),
    ("com.activision.callofduty", AppCategory::Games, 85),
    ("com.roblox", AppCategory::Games, 84),
    ("com.google.android.play.games", AppCategory::Games, 82),
    // Navigation & Travel
    ("com.google.android.apps.maps", AppCategory::Navigation, 95),
    ("com.waze", AppCategory::Navigation, 88),
    ("com.ubercab", AppCategory::Navigation, 90),
    ("com.pickme", AppCategory::Navigation, 90),
    ("com.olacabs", AppCategory::Navigation, 88),
    ("com.booking", AppCategory::Navigation, 82),
    ("com.airbnb", AppCategory::Navigation, 82),
    // Shopping & Food
    ("com.amazon.mShop", AppCategory::Shopping, 88),
    ("com.flipkart", AppCategory::Shopping, 88),
    ("com.daraz", AppCategory::Shopping, 88),
    ("com.alibaba.aliexpresshd", AppCategory::Shopping, 84),
    ("in.swiggy", AppCategory::Shopping, 88),
    ("com.application.zomato", AppCategory::Shopping, 88),
    ("com.ubercab.eats", AppCategory::Shopping, 88),
    // News & Reading
    ("com.amazon.kindle", AppCategory::NewsReading, 85),
    ("org.readera", AppCategory::NewsReading, 84),
    ("com.medium.reader", AppCategory::NewsReading, 82),
    ("org.wikipedia", AppCategory::NewsReading, 82),
    ("com.google.android.apps.magazines", AppCategory::NewsReading, 82),
    // Health & Fitness
    ("com.sec.android.app.shealth", AppCategory::HealthFitness, 88),
    ("com.google.android.apps.fitness", AppCategory::HealthFitness, 86),
    ("com.strava", AppCategory::HealthFitness, 85),
    // Tools & Browsers & System
    ("com.android.chrome", AppCategory::ToolsSystem, 96),
    ("com.sec.android.app.sbrowser", AppCategory::ToolsSystem, 95),
    ("org.mozilla.firefox", AppCategory::ToolsSystem, 92),
    ("com.brave.browser", AppCategory::ToolsSystem, 92),
    ("com.microsoft.emmx", AppCategory::ToolsSystem, 92),
    ("com.android.settings", AppCategory::ToolsSystem, 94),
    ("com.android.vending", AppCategory::ToolsSystem, 94),
    ("com.sec.android.app.myfiles", AppCategory::ToolsSystem, 88),
    ("com.google.android.apps.nbu.files", AppCategory::ToolsSystem, 88),
    ("com.sec.android.app.clockpackage", AppCategory::ToolsSystem, 90),
    ("com.google.android.deskclock", AppCategory::ToolsSystem, 90),
    ("com.termux", AppCategory::ToolsSystem, 86),
];

fn classify_by_keywords(pkg_lower: &str, label_lower: &str) -> Option<(AppCategory, i32)> {
    let combined = format!("{} {}", pkg_lower, label_lower);

    let rules: &[(&[&str], AppCategory, i32)] = &[
        (
            &[
                "bank", "pay", "wallet", "upi", "money", "finance", "stock", "broker", "trade",
                "forex", "crypto", "coin", "invest", "credit", "loan", "tax", "budget", "expense",
                "metatrader", "mt4", "mt5",
            ],
            AppCategory::Finance,
            78,
        ),
        (
            &[
                "whatsapp", "telegram", "messenger", "chat", "mail", "gmail", "outlook", "dialer",
                "phone", "sms", "message", "call", "meet", "zoom", "teams", "signal", "viber",
                "contacts",
            ],
            AppCategory::Communication,
            82,
        ),
        (
            &[
                "facebook", "insta", "twitter", "reddit", "social", "tiktok", "snap", "linkedin",
                "threads", "mastodon", "bluesky", "pinterest",
            ],
            AppCategory::Social,
            80,
        ),
        (
            &[
                "camera", "gallery", "photo", "pics", "lightroom", "snapseed", "editor", "collage",
                "filter", "lens", "canva", "studio",
            ],
            AppCategory::Photography,
            76,
        ),
        (
            &[
                "music", "spotify", "youtube", "video", "player", "netflix", "prime", "cinema",
                "movie", "podcast", "radio", "audio", "sound", "stream", "tv", "vlc", "ott",
            ],
            AppCategory::Media,
            78,
        ),
        (
            &[
                "game", "chess", "lichess", "emulator", "arcade", "puzzle", "racing", "soccer",
                "cricket", "football", "playgames", "steam", "xbox", "playstation", "retro",
            ],
            AppCategory::Games,
            75,
        ),
        (
            &[
                "map", "gps", "nav", "uber", "taxi", "ride", "cab", "flight", "train", "rail",
                "bus", "travel", "hotel", "booking", "compass", "transit", "airline",
            ],
            AppCategory::Navigation,
            76,
        ),
        (
            &[
                "shop", "store", "mart", "cart", "mall", "food", "eats", "delivery", "grocery",
                "amazon", "flipkart", "daraz", "swiggy", "zomato", "order", "deal", "buy",
            ],
            AppCategory::Shopping,
            75,
        ),
        (
            &[
                "office", "word", "excel", "sheet", "doc", "slide", "pdf", "note", "calendar",
                "task", "todo", "drive", "cloud", "scan", "work", "notion", "obsidian", "git",
                "code", "ai", "gpt", "claude", "gemini", "translate", "calculator",
            ],
            AppCategory::Productivity,
            76,
        ),
        (
            &[
                "news", "read", "book", "kindle", "epub", "magazine", "paper", "journal", "wiki",
                "dict", "novel", "manga", "comic", "article", "times", "daily",
            ],
            AppCategory::NewsReading,
            72,
        ),
        (
            &[
                "health", "fit", "workout", "run", "step", "walk", "gym", "yoga", "meditat",
                "sleep", "calorie", "diet", "water", "heart", "cycle", "doctor", "med",
            ],
            AppCategory::HealthFitness,
            72,
        ),
        (
            &[
                "browser", "chrome", "firefox", "brave", "edge", "setting", "file", "clock",
                "alarm", "weather", "vpn", "auth", "password", "clean", "backup", "terminal",
                "shell", "recorder", "torch", "flashlight", "launcher",
            ],
            AppCategory::ToolsSystem,
            70,
        ),
    ];

    for (keywords, category, score) in rules {
        for kw in *keywords {
            if combined.contains(kw) {
                return Some((*category, *score));
            }
        }
    }
    None
}

fn classify_by_android_category(android_category: i32) -> Option<(AppCategory, i32)> {
    match android_category {
        0 => Some((AppCategory::Games, 74)),
        1 => Some((AppCategory::Media, 74)),
        2 => Some((AppCategory::Media, 74)),
        3 => Some((AppCategory::Photography, 74)),
        4 => Some((AppCategory::Social, 74)),
        5 => Some((AppCategory::NewsReading, 72)),
        6 => Some((AppCategory::Navigation, 74)),
        7 => Some((AppCategory::Productivity, 74)),
        8 => Some((AppCategory::ToolsSystem, 65)),
        _ => None,
    }
}

pub fn extract_sort_letter(label: &str) -> String {
    let trimmed = label.trim();
    match trimmed.chars().next() {
        Some(ch) if ch.is_ascii_alphabetic() => ch.to_ascii_uppercase().to_string(),
        Some(ch) if ch.is_alphabetic() => ch.to_uppercase().to_string(),
        _ => "#".to_string(),
    }
}

pub fn categorize_single(app: &RawApp) -> (AppCategory, CategorizedApp) {
    let pkg_lower = app.package_name.to_lowercase();
    let label_lower = app.label.to_lowercase();

    let (category, mut priority) = PACKAGE_PREFIX_RULES
        .iter()
        .find(|(prefix, _, _)| pkg_lower.starts_with(prefix))
        .map(|(_, cat, score)| (*cat, *score))
        .or_else(|| classify_by_keywords(&pkg_lower, &label_lower))
        .or_else(|| classify_by_android_category(app.android_category))
        .unwrap_or((AppCategory::ToolsSystem, 50));

    if !app.is_system_app {
        priority += 3;
    }

    let categorized = CategorizedApp {
        package_name: app.package_name.clone(),
        label: app.label.clone(),
        category_id: category.id().to_string(),
        category_name: category.display_name().to_string(),
        accent_hex: category.accent_hex().to_string(),
        sort_letter: extract_sort_letter(&app.label),
        priority_score: priority,
    };

    (category, categorized)
}

pub fn categorize_all(raw_apps: &[RawApp]) -> (Vec<CategorizedApp>, Vec<CategoryGroup>) {
    let mut all_apps = Vec::with_capacity(raw_apps.len());
    let mut buckets: HashMap<AppCategory, Vec<CategorizedApp>> = HashMap::new();

    for raw in raw_apps {
        let (cat, item) = categorize_single(raw);
        all_apps.push(item.clone());
        buckets.entry(cat).or_default().push(item);
    }

    all_apps.sort_by(|a, b| {
        a.label
            .to_lowercase()
            .cmp(&b.label.to_lowercase())
            .then_with(|| a.package_name.cmp(&b.package_name))
    });

    let mut groups: Vec<CategoryGroup> = buckets
        .into_iter()
        .map(|(cat, mut apps)| {
            apps.sort_by(|a, b| a.label.to_lowercase().cmp(&b.label.to_lowercase()));
            CategoryGroup {
                id: cat.id().to_string(),
                name: cat.display_name().to_string(),
                accent_hex: cat.accent_hex().to_string(),
                order: cat.order(),
                apps,
            }
        })
        .collect();

    groups.sort_by_key(|g| g.order);

    (all_apps, groups)
}
