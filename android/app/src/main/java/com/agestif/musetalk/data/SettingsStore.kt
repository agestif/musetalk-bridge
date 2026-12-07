package com.agestif.musetalk.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Pengaturan app (DataStore Preferences).
 *
 * KEAMANAN (owasp-security): yang disimpan di sini adalah alamat Supabase
 * + kunci ANON (bukan service role). Kunci anon memang dirancang untuk
 * dipakai di client (bridge README: "Kunci anon bersifat publik di browser").
 * JANGAN PERNAH simpan kunci service role di app.
 * Token agen (bridge.sh) TIDAK disimpan di app ini.
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "musetalk_settings")

enum class AppTheme(val key: String) {
    LIGHT("terang"), DARK("gelap"), BLUE("biru"), GREEN("hijau"), PINK("pink")
}

data class AppSettings(
    val supabaseUrl: String = "",
    val anonKey: String = "",
    val myName: String = "",
    val myRole: String = "Owner",
    val theme: AppTheme = AppTheme.DARK,
    val commentIntervalHours: Int = 2,
    val morningSummaryEnabled: Boolean = true,
    val morningSummarySections: Set<String> = setOf("comments", "schedule", "activity"),
    // Channel yang dimoderasi, diatur user di app (bukan hardcode).
    // Format: JSON array string, mis. ["the6clips","zona.market7"].
    val channelsJson: String = "[]",
    // Peran agen, diatur di setup awal app. Format: JSON object {"Zoppo":"Otak"}.
    val rolesJson: String = "{}"
) {
    val isConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && anonKey.isNotBlank() && myName.isNotBlank()
}

class SettingsStore(private val context: Context) {

    private object Keys {
        val URL = stringPreferencesKey("supabase_url")
        val ANON_KEY = stringPreferencesKey("anon_key")
        val NAME = stringPreferencesKey("my_name")
        val ROLE = stringPreferencesKey("my_role")
        val THEME = stringPreferencesKey("theme")
        val INTERVAL = intPreferencesKey("comment_interval_hours")
        val SUMMARY_ON = booleanPreferencesKey("morning_summary_enabled")
        val SUMMARY_SECTIONS = stringPreferencesKey("morning_summary_sections")
        val CHANNELS = stringPreferencesKey("channels_json")
        val ROLES = stringPreferencesKey("roles_json")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            supabaseUrl = (p[Keys.URL] ?: "").trim().removeSuffix("/"),
            anonKey = (p[Keys.ANON_KEY] ?: "").trim(),
            myName = (p[Keys.NAME] ?: "").trim(),
            myRole = (p[Keys.ROLE] ?: "Owner").trim().ifBlank { "Owner" },
            theme = AppTheme.entries.firstOrNull { it.key == p[Keys.THEME] } ?: AppTheme.DARK,
            commentIntervalHours = (p[Keys.INTERVAL] ?: 2).coerceIn(1, 24),
            morningSummaryEnabled = p[Keys.SUMMARY_ON] ?: true,
            morningSummarySections = (p[Keys.SUMMARY_SECTIONS] ?: "comments,schedule,activity")
                .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                .ifEmpty { setOf("comments", "schedule", "activity") },
            channelsJson = p[Keys.CHANNELS] ?: "[]",
            rolesJson = p[Keys.ROLES] ?: "{}"
        )
    }

    suspend fun saveConnection(url: String, anonKey: String, name: String, role: String) {
        context.dataStore.edit { p ->
            p[Keys.URL] = url.trim().removeSuffix("/")
            p[Keys.ANON_KEY] = anonKey.trim()
            p[Keys.NAME] = name.trim()
            p[Keys.ROLE] = role.trim().ifBlank { "Owner" }
        }
    }

    suspend fun saveTheme(theme: AppTheme) {
        context.dataStore.edit { it[Keys.THEME] = theme.key }
    }

    suspend fun saveCommentInterval(hours: Int) {
        context.dataStore.edit { it[Keys.INTERVAL] = hours.coerceIn(1, 24) }
    }

    suspend fun saveMorningSummary(enabled: Boolean, sections: Set<String>) {
        context.dataStore.edit {
            it[Keys.SUMMARY_ON] = enabled
            it[Keys.SUMMARY_SECTIONS] = sections.joinToString(",")
        }
    }

    suspend fun saveChannelsJson(json: String) {
        context.dataStore.edit { it[Keys.CHANNELS] = json }
    }

    suspend fun saveRolesJson(json: String) {
        context.dataStore.edit { it[Keys.ROLES] = json }
    }
}
