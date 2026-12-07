package com.agestif.musetalk

import com.agestif.musetalk.data.BridgeDoc
import com.agestif.musetalk.data.BridgeJson
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.CommentItem
import com.agestif.musetalk.data.CommentStatus
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.normalizeDoc
import com.agestif.musetalk.data.unionComments
import com.agestif.musetalk.data.unionMembers
import com.agestif.musetalk.data.unionMessages
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeDocTest {

    @Test
    fun `parse doc from bridge JSON shape`() {
        val raw = """{"seq":3,"roomName":"Muse Talk","members":[{"name":"Adna","role":"Owner","lastSeen":"2026-12-07T14:00:00Z"},{"name":"Zoppo","role":"Otak","lastSeen":"2026-12-07T14:00:10Z","token":"rahasia"}],"messages":[{"id":1,"from":"Adna","to":"semua","kind":"chat","room":"umum","text":"halo","ts":"2026-12-07T14:00:00Z","cid":"Adna-1"},{"id":2,"from":"Zoppo","to":"Adna","kind":"chat","room":"umum","text":"@Adna siap","ts":"2026-12-07T14:00:05Z","cid":"Zoppo-1"}],"stok":[],"monitor":{}}"""
        val doc = BridgeJson.decodeFromString<BridgeDoc>(raw)
        assertEquals(3L, doc.seq)
        assertEquals("Muse Talk", doc.roomName)
        assertEquals(2, doc.members.size)
        assertEquals(2, doc.messages.size)
        assertEquals("semua", doc.messages[0].to)
        assertEquals("Adna", doc.messages[1].to)
    }

    @Test
    fun `normalize keeps extra fields comments and schedule`() {
        val raw = """{"seq":1,"members":[],"messages":[],"comments":[{"id":"c1","platform":"youtube","channel":"the6clips","author":"u1","text":"keren","status":"baru"}],"schedule":[{"id":"s1","day":0,"time":"08:00","title":"Upload"}]}"""
        val doc = normalizeDoc(BridgeJson.decodeFromString<BridgeDoc>(raw))
        assertEquals(1, doc.comments.size)
        assertEquals("youtube", doc.comments[0].platform)
        assertEquals(1, doc.schedule.size)
        assertEquals("Upload", doc.schedule[0].title)
    }

    @Test
    fun `normalize defaults roomName when missing`() {
        val doc = normalizeDoc(BridgeDoc(seq = 0, members = emptyList(), messages = emptyList()))
        assertEquals(BridgeDoc.DEFAULT_ROOM, doc.roomName)
    }

    @Test
    fun `unionMessages dedups by cid and sorts by id`() {
        val a = listOf(
            ChatMessage(id = 1, from = "Adna", text = "a", cid = "c1"),
            ChatMessage(id = 2, from = "Zoppo", text = "b", cid = "c2")
        )
        val b = listOf(
            ChatMessage(id = 2, from = "Zoppo", text = "b", cid = "c2"),
            ChatMessage(id = 3, from = "Adna", text = "c", cid = "c3")
        )
        val merged = unionMessages(a, b)
        assertEquals(3, merged.size)
        assertEquals(listOf(1L, 2L, 3L), merged.map { it.id })
    }

    @Test
    fun `unionMessages keeps message without cid`() {
        val a = listOf(ChatMessage(id = 1, from = "Adna", text = "x", cid = null))
        val merged = unionMessages(a)
        assertEquals(1, merged.size)
    }

    @Test
    fun `unionMembers keeps newest lastSeen`() {
        val old = listOf(Member(name = "Zoppo", role = "Otak", lastSeen = "2026-12-07T14:00:00Z"))
        val new = listOf(Member(name = "Zoppo", role = "Otak", lastSeen = "2026-12-07T14:05:00Z"))
        val merged = unionMembers(old, new)
        assertEquals(1, merged.size)
        assertEquals("2026-12-07T14:05:00Z", merged[0].lastSeen)
        // Urutan dibalik: yang lama tidak boleh menimpa yang baru.
        val merged2 = unionMembers(new, old)
        assertEquals("2026-12-07T14:05:00Z", merged2[0].lastSeen)
    }

    @Test
    fun `unionComments newest by id wins`() {
        val a = listOf(CommentItem(id = "c1", text = "hi", status = CommentStatus.baru))
        val b = listOf(CommentItem(id = "c1", text = "hi", status = CommentStatus.acc))
        val merged = unionComments(a, b)
        assertEquals(1, merged.size)
        assertEquals(CommentStatus.acc, merged[0].status)
    }

    @Test
    fun `doc round-trips through JSON`() {
        val doc = BridgeDoc(
            seq = 2,
            roomName = "Muse Talk",
            members = listOf(Member(name = "Adna", role = "Owner")),
            messages = listOf(ChatMessage(id = 1, from = "Adna", to = "semua", kind = "chat", room = "umum", text = "halo", cid = "x1"))
        )
        val text = BridgeJson.encodeToString(doc)
        val back = BridgeJson.decodeFromString<BridgeDoc>(text)
        assertEquals(doc.seq, back.seq)
        assertEquals(doc.messages[0].text, back.messages[0].text)
        assertTrue(back.comments.isEmpty())
    }
}
