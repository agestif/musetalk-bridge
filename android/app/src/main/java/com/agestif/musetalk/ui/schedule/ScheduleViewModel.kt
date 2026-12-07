package com.agestif.musetalk.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.ScheduleSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel dashboard jadwal seminggu (Senin-Minggu).
 * Slot disimpan di dokumen museBridge (field `schedule`), jadi web dan
 * agen melihat jadwal yang sama.
 */
class ScheduleViewModel(private val repo: BridgeRepository) : ViewModel() {

    private val _slots = MutableStateFlow<List<ScheduleSlot>>(emptyList())
    val slots: StateFlow<List<ScheduleSlot>> = _slots.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private var settings: AppSettings? = null

    fun bind(settings: AppSettings) {
        this.settings = settings
        if (!settings.isConfigured) return
        viewModelScope.launch {
            repo.doc.collect { doc ->
                if (doc != null) _slots.value = doc.schedule
            }
        }
    }

    fun addSlot(day: Int, time: String, title: String, channel: String, status: String = "terjadwal") {
        val s = settings ?: return
        if (title.isBlank() || time.isBlank()) return
        val slot = ScheduleSlot(
            id = UUID.randomUUID().toString(),
            day = day.coerceIn(0, 6),
            time = time.trim(),
            title = title.trim(),
            channel = channel.trim().ifBlank { null },
            status = status.trim().lowercase().ifBlank { "terjadwal" }
        )
        save(_slots.value + slot)
    }

    fun deleteSlot(id: String) {
        save(_slots.value.filter { it.id != id })
    }

    private fun save(slots: List<ScheduleSlot>) {
        val s = settings ?: return
        if (_saving.value) return
        _slots.value = slots
        _saving.value = true
        viewModelScope.launch {
            repo.saveSchedule(s, slots)
            _saving.value = false
        }
    }
}
