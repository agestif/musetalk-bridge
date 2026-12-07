package com.agestif.musetalk.ui.dm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.BridgeDoc
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.Member
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel chat pribadi (DM 1-on-1) dengan satu agen.
 * State adalah fungsi murni dari dokumen (field `dms`) + nama peer.
 * Polling dimiliki RoomViewModel (satu dokumen, polling yang sama sudah
 * membawa DM); ViewModel ini hanya membaca repo.doc. Lihat DM_SPEC.md.
 */
sealed interface DmUiState {
    data object NotConfigured : DmUiState
    data object Loading : DmUiState
    data class Content(
        val peer: Member?,
        val messages: List<ChatMessage>,
        val myName: String,
        val error: String?
    ) : DmUiState
    data class Error(val message: String) : DmUiState
}

class DmViewModel(
    private val repo: BridgeRepository,
    private val peerName: String
) : ViewModel() {

    private val _state = MutableStateFlow<DmUiState>(DmUiState.Loading)
    val state: StateFlow<DmUiState> = _state.asStateFlow()

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending.asStateFlow()

    private var settings: AppSettings? = null
    private var collecting = false

    /** Dipanggil saat settings tersedia / berubah. */
    fun bind(settings: AppSettings) {
        this.settings = settings
        if (!settings.isConfigured) {
            _state.value = DmUiState.NotConfigured
            return
        }
        if (!collecting) {
            collecting = true
            _state.value = DmUiState.Loading
            viewModelScope.launch {
                combine(repo.doc, repo.error) { doc, err -> doc to err }
                    .collect { (doc, err) ->
                        val d: BridgeDoc? = doc
                        if (d == null) {
                            _state.value = DmUiState.Loading
                        } else {
                            val peer = d.members.firstOrNull { it.name == peerName }
                            val messages = (d.dms[peerName] ?: emptyList())
                                .filter { it.kind == "chat" || it.kind.isNullOrBlank() }
                                .sortedBy { it.id }
                            _state.value = DmUiState.Content(peer, messages, settings.myName, err)
                        }
                    }
            }
        }
    }

    /** Kirim pesan DM ke peer. Tidak ada @mention di DM (1-on-1). */
    fun send(text: String) {
        val s = settings ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _sending.value) return
        _sending.value = true
        viewModelScope.launch {
            repo.postDmMessage(s, peerName, trimmed)
            _sending.value = false
        }
    }
}
