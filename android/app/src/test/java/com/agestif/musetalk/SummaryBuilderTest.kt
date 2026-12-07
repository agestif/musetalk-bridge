package com.agestif.musetalk

import com.agestif.musetalk.data.BridgeDoc
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.CommentItem
import com.agestif.musetalk.data.CommentStatus
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.ScheduleSlot
import com.agestif.musetalk.data.SummaryBuilder
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SummaryBuilderTest {

    private fun doc(): BridgeDoc = BridgeDoc(
        seq = 5,
        roomName = "Muse Talk",
        members = listOf(
            Member(name = "Adna", role = "Owner", lastSeen = "2026-12-07T06:59:00Z"),
            Member(name = "Zoppo", role = "Otak", lastSeen = "2026-12-07T06:59:30Z")
        ),
        messages = listOf(
            ChatMessage(id = 1, from = "Adna", text = "pagi", cid = "a1"),
            ChatMessage(id = 2, from = "Zoppo", text = "pagi juga", cid = "z1"),
            ChatMessage(id = 3, from = "Zoppo", text = "laporan", cid = "z2")
        ),
        comments = listOf(
            CommentItem(id = "c1", platform = "youtube", channel = "the6clips", author = "user1", text = "keren bang", status = CommentStatus.baru, draft = "Makasih!"),
            CommentItem(id = "c2", platform = "tiktok", channel = "zona.market7", author = "user2", text = "berapa harganya", status = CommentStatus.terkirim)
        ),
        schedule = listOf(
            ScheduleSlot(id = "s1", day = 0, time = "08:00", title = "Upload klip", channel = "the6clips"),
            ScheduleSlot(id = "s2", day = 1, time = "12:00", title = "Live", channel = "the6clips")
        )
    )

    @Test
    fun `summary lists pending comments only`() {
        // Senin, 7 Des 2026.
        val text = SummaryBuilder.build(doc(), today = LocalDate.of(2026, 12, 7))
        assertTrue(text.contains("Komentar menunggu: 1"))
        assertTrue(text.contains("user1"))
        assertTrue(text.contains("Makasih!"))
        // Yang sudah terkirim tidak masuk hitungan menunggu.
        assertTrue(!text.contains("user2"))
    }

    @Test
    fun `summary lists todays schedule`() {
        val text = SummaryBuilder.build(doc(), today = LocalDate.of(2026, 12, 7))
        assertTrue(text.contains("Jadwal hari ini (Senin): 1"))
        assertTrue(text.contains("08:00 Upload klip"))
        // Slot Selasa tidak muncul di hari Senin.
        assertTrue(!text.contains("12:00 Live"))
    }

    @Test
    fun `summary counts room activity`() {
        val text = SummaryBuilder.build(doc(), today = LocalDate.of(2026, 12, 7))
        assertTrue(text.contains("Aktivitas ruangan: 3 pesan terakhir"))
        assertTrue(text.contains("Zoppo (2)"))
    }

    @Test
    fun `disabled sections are omitted`() {
        val settings = SummaryBuilder.SummarySettings(enabledSections = setOf("schedule"))
        val text = SummaryBuilder.build(doc(), settings, LocalDate.of(2026, 12, 7))
        assertTrue(!text.contains("Komentar menunggu"))
        assertTrue(!text.contains("Aktivitas ruangan"))
        assertTrue(text.contains("Jadwal hari ini"))
    }

    @Test
    fun `empty day shows kosong`() {
        // Rabu, 9 Des 2026: tidak ada jadwal.
        val text = SummaryBuilder.build(doc(), today = LocalDate.of(2026, 12, 9))
        assertTrue(text.contains("Slot kosong."))
    }
}
