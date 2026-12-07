package com.agestif.musetalk.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Repository Supabase (REST) untuk dokumen museBridge.
 * Mirror protokol app.js / bridge.sh:
 *  - GET  {url}/rest/v1/app_data?key=eq.museBridge&select=value
 *  - POST {url}/rest/v1/app_data  (Prefer: resolution=merge-duplicates)
 *  - Header: apikey + Authorization Bearer <anon key>
 *  - Tulis = baca -> union merge (cid) -> POST -> baca ulang -> verifikasi.
 *    Ulangi sampai 5x kalau tertimpa (mirror writeWithRetry app.js).
 *  - Polling tiap [POLL_MS] saat ruangan terbuka; lastSeen ditulis
 *    paling sering tiap 30 detik (mirror lastSeenWriteAt app.js).
 *
 * Semua I/O di Dispatchers.IO. Error dikembalikan sebagai Result,
 * tidak dilempar mentah ke UI (kotlin-pro: Result + runCatching).
 */
class BridgeRepository(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build(),
    private val json: Json = BridgeJson,
    private val scope: CoroutineScope? = null
) {
    companion object {
        const val POLL_MS = 5_000L
        const val LAST_SEEN_MIN_MS = 30_000L
        const val MAX_ATTEMPTS = 5
    }

    private val _doc = MutableStateFlow<BridgeDoc?>(null)
    val doc: StateFlow<BridgeDoc?> = _doc.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var pollJob: Job? = null
    private var lastSeenWriteAt = 0L

    // ---- REST primitives ----

    private fun headers(settings: AppSettings): Map<String, String> = mapOf(
        "apikey" to settings.anonKey,
        "Authorization" to "Bearer ${settings.anonKey}",
        "Content-Type" to "application/json"
    )

    /** GET dokumen. null = baris belum ada (belum pernah dibuka web/app). */
    suspend fun fetchDoc(settings: AppSettings): Result<BridgeDoc?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${settings.supabaseUrl}/rest/v1/app_data?key=eq.${BridgeDoc.DOC_KEY}&select=value")
                    .apply { headers(settings).forEach { (k, v) -> addHeader(k, v) } }
                    .get()
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Supabase ${resp.code}: ${resp.body?.string()?.take(200)}")
                    }
                    val body = resp.body?.string() ?: "[]"
                    // Respons: [{"value": "<json string dokumen>"}]
                    val rows = json.decodeFromString<List<Row>>(body)
                    val value = rows.firstOrNull()?.value ?: return@runCatching null
                    normalizeDoc(json.decodeFromString<BridgeDoc>(value))
                }
            }
        }

    /** POST dokumen utuh (upsert by key). */
    private suspend fun postDoc(settings: AppSettings, doc: BridgeDoc): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = json.encodeToString(
                    listOf(Row(BridgeDoc.DOC_KEY, json.encodeToString(doc)))
                )
                val req = Request.Builder()
                    .url("${settings.supabaseUrl}/rest/v1/app_data")
                    .apply { headers(settings).forEach { (k, v) -> addHeader(k, v) } }
                    .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Supabase ${resp.code}: ${resp.body?.string()?.take(200)}")
                    }
                }
            }
        }

    @kotlinx.serialization.Serializable
    private data class Row(val key: String, val value: String)

    // ---- Generic write-with-retry (mirror writeWithRetry app.js) ----

    /**
     * Tulis dengan retry: baca -> [apply] perubahan -> union merge -> POST ->
     * baca ulang -> [verify]. Ulangi sampai 5x.
     */
    suspend fun writeWithRetry(
        settings: AppSettings,
        apply: (BridgeDoc) -> BridgeDoc,
        verify: (BridgeDoc) -> Boolean
    ): Result<BridgeDoc> {
        var last: BridgeDoc? = null
        repeat(MAX_ATTEMPTS) {
            val fetched = fetchDoc(settings).getOrElse { return Result.failure(it) }
            val fresh = normalizeDoc(fetched ?: BridgeDoc.empty(settings.myName))
            // Re-fetch tepat sebelum POST (mirror app.js).
            val latest = normalizeDoc(fetchDoc(settings).getOrNull() ?: fresh)
            var doc = latest.copy(
                members = unionMembers(latest.members, fresh.members),
                messages = unionMessages(latest.messages, fresh.messages),
                comments = unionComments(latest.comments, fresh.comments),
                schedule = unionSchedule(latest.schedule, fresh.schedule),
                dms = unionDms(latest.dms, fresh.dms)
            )
            doc = apply(doc)
            doc = doc.copy(
                seq = maxOf(
                    doc.seq,
                    doc.messages.maxOfOrNull { it.id } ?: 0L,
                    // DM ikut dihitung: id DM dan id ruangan harus unik global,
                    // kalau tidak pesan ruangan berikutnya bisa memakai id yang
                    // sudah dipakai DM (seq tidak naik saat kirim DM).
                    doc.dms.values.flatten().maxOfOrNull { it.id } ?: 0L
                )
            )
            postDoc(settings, doc).getOrElse { return Result.failure(it) }
            val verified = normalizeDoc(fetchDoc(settings).getOrNull())
            last = verified
            if (verify(verified)) {
                _doc.value = verified
                return Result.success(verified)
            }
        }
        last?.let { _doc.value = it }
        return Result.failure(IllegalStateException("Tulisan tertimpa beberapa kali dan belum terverifikasi. Coba lagi."))
    }

    // ---- High-level operations ----

    /** Daftarkan / perbarui anggota sendiri (nama + peran + lastSeen). */
    suspend fun ensureMember(settings: AppSettings): Result<BridgeDoc> {
        val now = Instant.now().toString()
        return writeWithRetry(
            settings,
            apply = { doc ->
                val me = Member(name = settings.myName, role = settings.myRole, lastSeen = now)
                doc.copy(members = unionMembers(doc.members, listOf(me)))
            },
            verify = { doc -> doc.members.any { it.name == settings.myName } }
        )
    }

    /** Kirim pesan chat. [to] = "semua" atau nama anggota (dari MentionParser). */
    suspend fun postMessage(settings: AppSettings, text: String, to: String): Result<BridgeDoc> {
        val cid = "${settings.myName}-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        val now = Instant.now().toString()
        return writeWithRetry(
            settings,
            apply = { doc ->
                val maxId = doc.messages.maxOfOrNull { it.id } ?: 0L
                val msg = ChatMessage(
                    id = maxOf(doc.seq, maxId) + 1,
                    from = settings.myName,
                    to = to,
                    kind = "chat",
                    room = "umum",
                    text = text,
                    ts = now,
                    cid = cid
                )
                val me = Member(name = settings.myName, role = settings.myRole, lastSeen = now)
                doc.copy(
                    members = unionMembers(doc.members, listOf(me)),
                    messages = unionMessages(doc.messages, extra = msg)
                )
            },
            verify = { doc -> doc.messages.any { it.cid == cid } }
        )
    }

    /** Kirim pesan pribadi (DM) ke satu agen. Lihat DM_SPEC.md. */
    suspend fun postDmMessage(settings: AppSettings, peerName: String, text: String): Result<BridgeDoc> {
        val cid = "${settings.myName}-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        val now = Instant.now().toString()
        return writeWithRetry(
            settings,
            apply = { doc ->
                val maxRoomId = doc.messages.maxOfOrNull { it.id } ?: 0L
                val maxDmId = doc.dms.values.flatten().maxOfOrNull { it.id } ?: 0L
                val msg = ChatMessage(
                    id = maxOf(doc.seq, maxRoomId, maxDmId) + 1,
                    from = settings.myName,
                    to = peerName,
                    kind = "chat",
                    room = "dm",
                    text = text,
                    ts = now,
                    cid = cid
                )
                val me = Member(name = settings.myName, role = settings.myRole, lastSeen = now)
                val merged = unionDms(doc.dms, mapOf(peerName to listOf(msg)))
                doc.copy(
                    members = unionMembers(doc.members, listOf(me)),
                    dms = merged
                )
            },
            verify = { doc -> doc.dms[peerName].orEmpty().any { it.cid == cid } }
        )
    }

    /** Simpan daftar komentar utuh (union by id, yang terbaru menang). */
    suspend fun saveComments(settings: AppSettings, comments: List<CommentItem>): Result<BridgeDoc> {
        return writeWithRetry(
            settings,
            apply = { doc -> doc.copy(comments = unionComments(doc.comments, comments)) },
            verify = { doc -> comments.all { c -> doc.comments.any { it.id == c.id } } }
        )
    }

    /** Simpan daftar jadwal utuh (union by id). */
    suspend fun saveSchedule(settings: AppSettings, slots: List<ScheduleSlot>): Result<BridgeDoc> {
        return writeWithRetry(
            settings,
            apply = { doc -> doc.copy(schedule = unionSchedule(doc.schedule, slots)) },
            verify = { doc -> slots.all { s -> doc.schedule.any { it.id == s.id } } }
        )
    }

    // ---- Polling ----

    /** Mulai polling ruangan. Panggil saat Room dibuka; [onDoc] dipanggil tiap update. */
    fun startPolling(settings: AppSettings, ownerScope: CoroutineScope) {
        stopPolling()
        val jobScope = scope ?: ownerScope
        pollJob = jobScope.launch {
            while (true) {
                val result = fetchDoc(settings)
                result.onSuccess { fetched ->
                    val doc = normalizeDoc(fetched ?: BridgeDoc.empty(settings.myName))
                    _doc.value = doc
                    // Tulis lastSeen paling sering 30 detik.
                    val nowMs = System.currentTimeMillis()
                    if (nowMs - lastSeenWriteAt >= LAST_SEEN_MIN_MS) {
                        lastSeenWriteAt = nowMs
                        launch {
                            ensureMember(settings)
                        }
                    }
                }.onFailure {
                    _error.value = it.message ?: "Gagal mengambil ruangan"
                }
                delay(POLL_MS)
            }
        }
    }

    fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
    }
}
