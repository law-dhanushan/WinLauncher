package com.metrorust.launcher.bridge

object RustBridge {
    init {
        System.loadLibrary("launcher_core")
    }

    @JvmStatic
    external fun processApps(appsJson: String, columns: Int): String

    @JvmStatic
    external fun searchApps(appsJson: String, query: String): String

    @JvmStatic
    external fun packTiles(tilesJson: String, columns: Int): String
}
