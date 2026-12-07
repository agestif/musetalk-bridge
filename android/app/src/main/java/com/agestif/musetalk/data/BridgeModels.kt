package com.agestif.musetalk.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Model data Muse Talk, mirror dari dokumen `museBridge` di Supabase
 * (repo fnatyx/musetalk-bridge, app.js).
 *
 * Dokumen disimpan sebagai SATU baris di tabel public.app_data:
 * key = "museBridge", value = JSON string dari [BridgeDoc].
 *
 * normalizeDoc di app.js memakai spread `{ ...(doc || {}) }`, jadi field
 * tambahan (comments, schedule) DIPERTAHANKAN oleh web dan bridge.sh.
 * Karena itu app ini aman menyimpan comments + schedule di dokumen yang sama.
 *
 * Semua field punya default / nullable, karena server bisa menghilangkan
 * field (android-native-dev 3.6: field respons server harus nullable).
 */

@Serializable
data class Member(
    val name: String = "",
    val role: String? = null,
    val lastSeen: String? = null,
    // Token hanya untuk agen (didaftarkan via SQL). App TIDAK menyimpan
    // atau mengirim token agen; field ini ada supaya parsing tidak gagal
    // kalau dokumen berisi token (bridge.sh menulisnya).
    val token: String? = null
)

@Serializable
data class ChatMessage(
    val id: Long = 0,
    val from: String? = null,
    val to: String? = null, // "semua" atau nama anggota
    val kind: String? = null, // "chat"
    val room: String? = null, // "umum"
    val text: String? = null,
    val ts: String? = null, // ISO-8601 UTC
    val cid: String? = null // client id unik, kunci dedup
)

/** Status moderasi komentar. Alur: baru -> draf -> acc/ubah/lewati -> terkirim. */
@Serializable
enum class CommentStatus { baru, draf, acc, ubah, lewati, terkirim }

@Serializable
data class CommentItem(
    val id: String = "",
    val platform: String? = null, // youtube | tiktok | instagram | facebook
    val channel: String? = null,
    val author: String? = null,
    val text: String? = null,
    val url: String? = null,
    val status: CommentStatus = CommentStatus.baru,
    val draft: String? = null, // draf balasan dari Muse
    val createdAt: String? = null,
    val decidedAt: String? = null,
    val repliedAt: String? = null
)

@Serializable
data class ScheduleSlot(
    val id: String = "",
    val day: Int = 0, // 0=Senin .. 6=Minggu
    val time: String? = null, // "HH:mm"
    val title: String? = null,
    val channel: String? = null,
    // Status slot ala video: "tayang" | "terjadwal" | "siap" | "kosong" | "belum".
    // null = "terjadwal" (slot lama tanpa status tampil sebagai Terjadwal).
    val status: String? = null
)

@Serializable
data class BridgeDoc(
    val seq: Long = 0,
    val roomName: String? = null,
    val members: List<Member> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    // Field bawaan bridge (dipertahankan apa adanya).
    val stok: List<String> = emptyList(),
    val monitor: Map<String, String> = emptyMap(),
    // Field tambahan app (dipertahankan web karena normalizeDoc memakai spread).
    val comments: List<CommentItem> = emptyList(),
    val schedule: List<ScheduleSlot> = emptyList(),
    // Chat pribadi (DM): key = nama agen, value = pesan DM (room = "dm").
    // Lihat DM_SPEC.md. Dokumen lama tanpa field ini tetap bisa parse.
    val dms: Map<String, List<ChatMessage>> = emptyMap()
) {
    companion object {
        const val DOC_KEY = "museBridge"
        const val DEFAULT_ROOM = "Muse Talk"
        fun empty(ownerName: String): BridgeDoc = BridgeDoc(
            seq = 0,
            roomName = DEFAULT_ROOM,
            members = listOf(Member(name = ownerName, role = "Owner")),
            messages = emptyList()
        )
    }
}

/** JSON lenient: abaikan field tak dikenal, pakai default kalau hilang. */
val BridgeJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

/**
 * Normalisasi dokumen (mirror normalizeDoc app.js):
 * pastikan list tidak null, roomName punya default.
 */
fun normalizeDoc(doc: BridgeDoc?): BridgeDoc {
    val d = doc ?: BridgeDoc()
    return d.copy(
        seq = if (d.seq < 0) 0 else d.seq,
        roomName = d.roomName?.trim()?.take(60)?.ifBlank { null } ?: BridgeDoc.DEFAULT_ROOM,
        members = d.members.filter { it.name.isNotBlank() },
        messages = d.messages.filter { it.id >= 0 },
        dms = d.dms
            .filterKeys { it.isNotBlank() }
            .mapValues { (_, list) -> list.filter { it.id >= 0 } }
    )
}

/**
 * Union anggota berdasarkan nama; lastSeen terbaru yang menang
 * (mirror unionMembers app.js).
 */
fun unionMembers(vararg lists: List<Member>): List<Member> {
    val byName = LinkedHashMap<String, Member>()
    for (list in lists) {
        for (m in list) {
            if (m.name.isBlank()) continue
            val prev = byName[m.name]
            if (prev == null) {
                byName[m.name] = m
            } else {
                val prevSeen = prev.lastSeen?.let { parseIso(it) } ?: 0L
                val newSeen = m.lastSeen?.let { parseIso(it) } ?: 0L
                val merged = prev.copy(
                    role = m.role ?: prev.role,
                    lastSeen = if (newSeen > prevSeen) m.lastSeen else prev.lastSeen,
                    token = m.token ?: prev.token
                )
                byName[m.name] = merged
            }
        }
    }
    return byName.values.toList()
}

/**
 * Union pesan berdasarkan cid; pesan tanpa cid dipertahankan apa adanya.
 * Urut berdasarkan id (mirror unionMessages app.js).
 */
fun unionMessages(
    vararg lists: List<ChatMessage>,
    extra: ChatMessage? = null
): List<ChatMessage> {
    val byCid = LinkedHashMap<String, ChatMessage>()
    val withoutCid = mutableListOf<ChatMessage>()
    for (list in lists) {
        for (msg in list) {
            val cid = msg.cid
            if (cid.isNullOrBlank()) {
                if (msg !in withoutCid) withoutCid.add(msg)
            } else {
                byCid.putIfAbsent(cid, msg)
            }
        }
    }
    if (extra != null && !extra.cid.isNullOrBlank() && !byCid.containsKey(extra.cid)) {
        byCid[extra.cid!!] = extra
    }
    return (withoutCid + byCid.values).sortedBy { it.id }
}

/** Union komentar berdasarkan id (yang terbaru menang). */
fun unionComments(vararg lists: List<CommentItem>): List<CommentItem> {
    val byId = LinkedHashMap<String, CommentItem>()
    for (list in lists) {
        for (c in list) {
            if (c.id.isBlank()) continue
            byId[c.id] = c
        }
    }
    return byId.values.sortedBy { it.createdAt ?: "" }
}

/** Union jadwal berdasarkan id (yang terbaru menang). */
fun unionSchedule(vararg lists: List<ScheduleSlot>): List<ScheduleSlot> {
    val byId = LinkedHashMap<String, ScheduleSlot>()
    for (list in lists) {
        for (s in list) {
            if (s.id.isBlank()) continue
            byId[s.id] = s
        }
    }
    return byId.values.sortedWith(compareBy({ it.day }, { it.time ?: "" }))
}

/** Union DM: gabung per agen (key), dedup per cid, urut per id. */
fun unionDms(vararg maps: Map<String, List<ChatMessage>>): Map<String, List<ChatMessage>> {
    val out = LinkedHashMap<String, List<ChatMessage>>()
    for (map in maps) {
        for ((peer, list) in map) {
            if (peer.isBlank()) continue
            out[peer] = unionMessages(out[peer] ?: emptyList(), list)
        }
    }
    return out
}

/** Status slot jadwal (video): normalisasi ke salah satu dari 5 nilai. */
fun slotStatusOf(slot: ScheduleSlot): String {
    val s = slot.status?.trim()?.lowercase() ?: return "terjadwal"
    return when (s) {
        "tayang", "terjadwal", "siap", "kosong", "belum" -> s
        else -> "terjadwal"
    }
}

/** Parse ISO-8601 ke epoch millis; gagal -> 0. Dipakai untuk lastSeen. */
fun parseIso(iso: String): Long {
    return try {
        java.time.Instant.parse(iso).toEpochMilli()
    } catch (_: Exception) {
        try {
            java.time.OffsetDateTime.parse(iso).toInstant().toEpochMilli()
        } catch (_: Exception) {
            0L
        }
    }
}

/** Format ISO-8601 ke "HH:mm" lokal. Gagal -> string asli. */
fun isoToTime(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val zdt = java.time.OffsetDateTime.parse(iso)
            .atZoneSameInstant(java.time.ZoneId.systemDefault())
        "%02d:%02d".format(zdt.hour, zdt.minute)
    } catch (_: Exception) {
        iso.take(16)
    }
}

/** Nama hari Indonesia, 0=Senin .. 6=Minggu. */
val DAY_NAMES_ID = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
