package com.agestif.musetalk.ui.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.BridgeDoc
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.MentionParser
import com.agestif.musetalk.data.SummaryBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel ruangan (jetpack-compose-pro: UiState sealed + StateFlow + UDF).
 * State adalah fungsi murni dari dokumen + query pencarian.
 */
sealed interface RoomUiState {
    data object NotConfigured : RoomUiState
    data object Loading : RoomUiState
    data class Content(
        val doc: BridgeDoc,
        val myName: String,
        val query: String,
        val error: String?
    ) : RoomUiState
    data class Error(val message: String) : RoomUiState
}

class RoomViewModel(
    private val repo: BridgeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<RoomUiState>(RoomUiState.Loading)
    val state: StateFlow<RoomUiState> = _state.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending.asStateFlow()

    private var settings: AppSettings? = null
    private var polling = false

    /** Dipanggil MainActivity saat settings tersedia / berubah. */
    fun bind(settings: AppSettings) {
        this.settings = settings
        if (!settings.isConfigured) {
            repo.stopPolling()
            polling = false
            _state.value = RoomUiState.NotConfigured
            return
        }
        if (!polling) {
            polling = true
            _state.value = RoomUiState.Loading
            repo.startPolling(settings, viewModelScope)
            viewModelScope.launch {
                combine(repo.doc, repo.error, _query) { doc, err, q ->
                    Triple(doc, err, q)
                }.collect { (doc, err, q) ->
                    val d = doc
                    if (d == null) {
                        _state.value = RoomUiState.Loading
                    } else {
                        _state.value = RoomUiState.Content(d, settings.myName, q, err)
                    }
                }
            }
        }
    }

    fun setQuery(q: String) {
        _query.value = q
    }

    /** Kirim pesan. `to` dihitung dari @mention (MentionParser). */
    fun send(text: String) {
        val s = settings ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _sending.value) return
        val doc = (repo.doc.value) ?: BridgeDoc.empty(s.myName)
        val memberNames = doc.members.map { it.name }
        val to = MentionParser.toField(trimmed, memberNames)
        _sending.value = true
        viewModelScope.launch {
            val result = repo.postMessage(s, trimmed, to)
            result.onFailure {
                // Error tampil lewat repo.error + state Content.error.
            }
            _sending.value = false
        }
    }

    /** Apakah anggota ini online (lastSeen <= 90 detik). */
    fun isOnline(lastSeen: String?): Boolean {
        if (lastSeen.isNullOrBlank()) return false
        return SummaryBuilder.isOnline(
            com.agestif.musetalk.data.Member(name = "", lastSeen = lastSeen)
        )
    }

    override fun onCleared() {
        repo.stopPolling()
        polling = false
        super.onCleared()
    }
}
