package com.agestif.musetalk.ui.comments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.CommentItem
import com.agestif.musetalk.data.CommentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * ViewModel moderasi komentar (generic: platform apa pun tinggal colok
 * sumber baru, karena CommentItem tidak hardcode platform).
 * Alur: baru -> draf (Muse) -> acc/ubah/lewati (Adna di app) -> terkirim (Muse kirim via browser).
 * App ini hanya mengubah status + draf; pengiriman balasan dilakukan
 * agen lewat browser (keputusan Adna: tanpa API).
 */
class CommentsViewModel(private val repo: BridgeRepository) : ViewModel() {

    private val _comments = MutableStateFlow<List<CommentItem>>(emptyList())
    val comments: StateFlow<List<CommentItem>> = _comments.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private var settings: AppSettings? = null

    fun bind(settings: AppSettings) {
        this.settings = settings
        if (!settings.isConfigured) return
        viewModelScope.launch {
            repo.doc.collect { doc ->
                if (doc != null) _comments.value = doc.comments
            }
        }
    }

    /** Adna menyetujui draf apa adanya. */
    fun approve(commentId: String) = decide(commentId, CommentStatus.acc, null)

    /** Adna mengubah draf lalu menyetujui versi ubahannya. */
    fun approveEdited(commentId: String, newDraft: String) =
        decide(commentId, CommentStatus.ubah, newDraft)

    /** Adna melewati komentar ini (tidak dibalas). */
    fun skip(commentId: String) = decide(commentId, CommentStatus.lewati, null)

    private fun decide(commentId: String, status: CommentStatus, draft: String?) {
        val s = settings ?: return
        if (_saving.value) return
        val now = Instant.now().toString()
        val updated = _comments.value.map { c ->
            if (c.id == commentId) {
                c.copy(status = status, draft = draft ?: c.draft, decidedAt = now)
            } else c
        }
        _comments.value = updated
        _saving.value = true
        viewModelScope.launch {
            repo.saveComments(s, updated)
            _saving.value = false
        }
    }
}
