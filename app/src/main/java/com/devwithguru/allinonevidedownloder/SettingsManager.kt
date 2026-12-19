package com.devwithguru.allinonevidedownloder

import android.content.Context
import android.content.SharedPreferences

enum class ThemeMode {
    LIGHT, DARK, SYSTEM_DEFAULT
}

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_AUTO_PASTE = "auto_paste_clipboard"
        private const val KEY_AUTO_DETECT = "auto_detect_links"
        private const val KEY_NOTIFICATIONS = "notifications"
        private const val KEY_DOWNLOAD_FOLDER = "download_folder"
        
        // Side Menu preferences
        private const val KEY_DOWNLOAD_WITHOUT_LEAVING = "download_without_leaving"
        private const val KEY_AUTO_DOWNLOAD = "auto_download"
        private const val KEY_DOWNLOAD_FORMAT = "download_format"
        private const val KEY_COPYRIGHT_NOTICE_SHOWN = "copyright_notice_shown"
    }

    var themeMode: ThemeMode
        get() {
            val modeStr = prefs.getString(KEY_THEME_MODE, null)
            if (modeStr != null) {
                return try { ThemeMode.valueOf(modeStr) } catch (e: Exception) { ThemeMode.SYSTEM_DEFAULT }
            }
            val oldDark = prefs.getBoolean(KEY_DARK_MODE, false)
            return if (oldDark) ThemeMode.DARK else ThemeMode.SYSTEM_DEFAULT
        }
        set(value) {
            prefs.edit().putString(KEY_THEME_MODE, value.name).apply()
        }

    var autoPasteClipboard: Boolean
        get() = prefs.getBoolean(KEY_AUTO_PASTE, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_PASTE, value).apply()

    var autoDetectLinks: Boolean
        get() = prefs.getBoolean(KEY_AUTO_DETECT, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_DETECT, value).apply()

    var notifications: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()

    var downloadFolder: String
        get() = prefs.getString(KEY_DOWNLOAD_FOLDER, "/storage/emulated/0/Download/SaveMate") ?: "/storage/emulated/0/Download/SaveMate"
        set(value) = prefs.edit().putString(KEY_DOWNLOAD_FOLDER, value).apply()

    var downloadWithoutLeaving: Boolean
        get() = prefs.getBoolean(KEY_DOWNLOAD_WITHOUT_LEAVING, false)
        set(value) = prefs.edit().putBoolean(KEY_DOWNLOAD_WITHOUT_LEAVING, value).apply()

    var autoDownload: Boolean
        get() = prefs.getBoolean(KEY_AUTO_DOWNLOAD, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_DOWNLOAD, value).apply()

    var copyrightNoticeShown: Boolean
        get() = prefs.getBoolean(KEY_COPYRIGHT_NOTICE_SHOWN, false)
        set(value) = prefs.edit().putBoolean(KEY_COPYRIGHT_NOTICE_SHOWN, value).apply()

    var downloadFormat: String
        get() = prefs.getString(KEY_DOWNLOAD_FORMAT, "MP4 (Best)") ?: "MP4 (Best)"
        set(value) = prefs.edit().putString(KEY_DOWNLOAD_FORMAT, value).apply()
}
