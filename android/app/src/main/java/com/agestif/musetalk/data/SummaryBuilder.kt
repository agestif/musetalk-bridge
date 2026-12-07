package com.agestif.musetalk.data

import java.time.LocalDate

/**
 * Pembangun teks ringkasan pagi jam 07.00 (pure, bisa di-unit-test).
 *
 * Isi ringkasan diatur di setting app (bukan hardcode): user memilih
 * section mana yang masuk (komentar / jadwal / aktivitas).
 * Default: semua section aktif.
 */
object SummaryBuilder {

    /** Section yang bisa dipilih user di Pengaturan. */
    enum class Section(val key: String, val label: String) {
        COMMENTS("comments", "Komentar baru"),
        SCHEDULE("schedule", "Jadwal hari ini"),
        ACTIVITY("activity", "Aktivitas ruangan")
    }

    data class SummarySettings(
        val enabledSections: Set<String> = setOf("comments", "schedule", "activity"),
        val maxCommentsListed: Int = 5,
        val maxMessagesCounted: Int = 50
    )

    /**
     * Susun ringkasan pagi dari dokumen.
     * [today] default hari ini (dipakai untuk jadwal + batas aktivitas semalam).
     */
    fun build(
        doc: BridgeDoc,
        settings: SummarySettings = SummarySettings(),
        today: LocalDate = LocalDate.now()
    ): String {
        val sb = StringBuilder()
        sb.append("Ringkasan pagi Muse Talk — ${today.dayOfMonth} ${MONTH_NAMES_ID[today.monthValue - 1]} ${today.year}\n")

        if ("comments" in settings.enabledSections) {
            val pending = doc.comments.filter {
                it.status == CommentStatus.baru || it.status == CommentStatus.draf
            }
            sb.append("\nKomentar menunggu: ${pending.size}")
            for (c in pending.take(settings.maxCommentsListed)) {
                val who = c.author ?: "?"
                val plat = c.platform ?: "?"
                val txt = (c.text ?: "").take(80).replace("\n", " ")
                sb.append("\n- [$plat/${c.channel ?: "?"}] $who: $txt")
                if (!c.draft.isNullOrBlank()) {
                    sb.append("\n  Draf: ${c.draft.take(80)}")
                }
            }
            if (pending.size > settings.maxCommentsListed) {
                sb.append("\n- ...dan ${pending.size - settings.maxCommentsListed} lagi di inbox Komentar")
            }
        }

        if ("schedule" in settings.enabledSections) {
            // day: 0=Senin..6=Minggu ; LocalDate.dayOfWeek: MONDAY=1..SUNDAY=7
            val dayIndex = (today.dayOfWeek.value - 1) % 7
            val todaySlots = doc.schedule.filter { it.day == dayIndex }
                .sortedBy { it.time ?: "" }
            sb.append("\n\nJadwal hari ini (${DAY_NAMES_ID[dayIndex]}): ${todaySlots.size}")
            if (todaySlots.isEmpty()) {
                sb.append("\n- Tidak ada jadwal. Slot kosong.")
            } else {
                for (s in todaySlots) {
                    sb.append("\n- ${s.time ?: "?"} ${s.title ?: "(tanpa judul)"}${if (!s.channel.isNullOrBlank()) " [${s.channel}]" else ""}")
                }
            }
        }

        if ("activity" in settings.enabledSections) {
            val recent = doc.messages.takeLast(settings.maxMessagesCounted)
            val senders = recent.mapNotNull { it.from }.groupingBy { it }.eachCount()
            sb.append("\n\nAktivitas ruangan: ${recent.size} pesan terakhir")
            if (senders.isNotEmpty()) {
                val top = senders.entries.sortedByDescending { it.value }.take(3)
                sb.append("\n- " + top.joinToString(", ") { "${it.key} (${it.value})" })
            }
            val online = doc.members.count { isOnline(it) }
            sb.append("\n- Anggota online: $online/${doc.members.size}")
        }

        return sb.toString().trim()
    }

    /** Online = lastSeen dalam 90 detik terakhir (polling 5 dtk + toleransi). */
    fun isOnline(member: Member, nowMs: Long = System.currentTimeMillis()): Boolean {
        val seen = member.lastSeen?.let { parseIso(it) } ?: return false
        return nowMs - seen <= 90_000L
    }

    private val MONTH_NAMES_ID = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
}
