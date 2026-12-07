package com.agestif.musetalk.data

/**
 * Parsing @mention dari teks pesan (mirror logika app.js baris 418-433).
 *
 * - `@all` / `@semua` -> broadcast ke semua anggota.
 * - `@<nama>` (cocok dengan nama anggota, case-insensitive) -> hanya anggota itu.
 * - Tidak ada mention -> broadcast (default bridge: to = "semua").
 *
 * Kalau ada beberapa mention, yang dipakai adalah yang muncul paling awal;
 * kalau posisi sama, token yang paling panjang (mirror app.js).
 */
sealed interface MentionTarget {
    data object All : MentionTarget
    data class One(val name: String) : MentionTarget
}

object MentionParser {

    fun parse(text: String, memberNames: List<String>): MentionTarget {
        if (text.isBlank()) return MentionTarget.All
        val lower = text.lowercase()
        var best: Pair<Int, String>? = null // (index, token)

        // Cari semua token @xxx dalam teks.
        val regex = Regex("@([A-Za-z0-9_\\-.]+)")
        for (m in regex.findAll(text)) {
            val token = m.value // "@Zoppo"
            val word = m.groupValues[1] // "Zoppo"
            val candidate: String? = when {
                word.equals("all", ignoreCase = true) ||
                    word.equals("semua", ignoreCase = true) -> "@all"
                memberNames.any { it.equals(word, ignoreCase = true) } ->
                    "@" + (memberNames.first { it.equals(word, ignoreCase = true) })
                else -> null
            }
            if (candidate != null) {
                val idx = m.range.first
                val cur = best
                if (cur == null || idx < cur.first ||
                    (idx == cur.first && candidate.length > cur.second.length)
                ) {
                    best = idx to candidate
                }
            }
        }

        val found = best?.second ?: return MentionTarget.All
        return if (found.equals("@all", ignoreCase = true)) {
            MentionTarget.All
        } else {
            MentionTarget.One(found.removePrefix("@"))
        }
    }

    /** Nama penerima untuk field `to` di dokumen (mirror bridge.sh: "semua" atau nama). */
    fun toField(text: String, memberNames: List<String>): String {
        return when (val t = parse(text, memberNames)) {
            is MentionTarget.All -> "semua"
            is MentionTarget.One -> t.name
        }
    }

    /** Apakah pesan ini ditujukan ke [myName] (langsung atau broadcast). */
    fun isForMe(to: String?, myName: String): Boolean {
        if (to.isNullOrBlank()) return true
        return to == "semua" || to.equals(myName, ignoreCase = true)
    }
}
