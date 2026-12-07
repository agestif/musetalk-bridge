package com.agestif.musetalk.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.AppTheme
import com.agestif.musetalk.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel Pengaturan (setup awal app).
 * Semua yang Adna minta diatur di app (bukan hardcode):
 * peran agen, isi ringkasan pagi, channel, interval cek komentar, tema.
 */
class SettingsViewModel(private val store: SettingsStore) : ViewModel() {

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        viewModelScope.launch {
            store.settings.collect { _settings.value = it }
        }
    }

    fun saveConnection(url: String, anonKey: String, name: String, role: String) {
        viewModelScope.launch {
            store.saveConnection(url, anonKey, name, role)
            _saved.value = true
        }
    }

    fun saveTheme(theme: AppTheme) {
        viewModelScope.launch { store.saveTheme(theme) }
    }

    fun saveCommentInterval(hours: Int) {
        viewModelScope.launch { store.saveCommentInterval(hours) }
    }

    fun saveMorningSummary(enabled: Boolean, sections: Set<String>) {
        viewModelScope.launch { store.saveMorningSummary(enabled, sections) }
    }

    fun saveChannels(channelsCsv: String) {
        // Simpan sebagai JSON array string.
        val list = channelsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val json = "[" + list.joinToString(",") { "\"" + it.replace("\"", "") + "\"" } + "]"
        viewModelScope.launch { store.saveChannelsJson(json) }
    }

    fun saveRoles(rolesText: String) {
        // Format per baris: "Nama=Peran". Simpan sebagai JSON object.
        val map = mutableMapOf<String, String>()
        for (line in rolesText.lines()) {
            val parts = line.split("=", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank()) {
                map[parts[0].trim()] = parts[1].trim()
            }
        }
        val json = "{" + map.entries.joinToString(",") {
            "\"${it.key.replace("\"", "")}\":\"${it.value.replace("\"", "")}\""
        } + "}"
        viewModelScope.launch { store.saveRolesJson(json) }
    }

    fun clearSavedFlag() {
        _saved.value = false
    }
}
