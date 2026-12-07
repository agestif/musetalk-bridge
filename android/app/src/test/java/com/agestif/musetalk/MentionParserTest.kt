package com.agestif.musetalk

import com.agestif.musetalk.data.MentionParser
import com.agestif.musetalk.data.MentionTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MentionParserTest {

    private val members = listOf("Zoppo", "Bodhi", "Plenger", "Adna")

    @Test
    fun `no mention defaults to All`() {
        assertEquals(MentionTarget.All, MentionParser.parse("halo semua", members))
        assertEquals("semua", MentionParser.toField("halo semua", members))
    }

    @Test
    fun `at-all broadcasts`() {
        assertEquals(MentionTarget.All, MentionParser.parse("@all absen dulu", members))
        assertEquals(MentionTarget.All, MentionParser.parse("@semua absen dulu", members))
    }

    @Test
    fun `at-one-member targets that member`() {
        val t = MentionParser.parse("@Zoppo tolong riset ini", members)
        assertEquals(MentionTarget.One("Zoppo"), t)
        assertEquals("Zoppo", MentionParser.toField("@Zoppo tolong riset ini", members))
    }

    @Test
    fun `mention is case-insensitive`() {
        assertEquals(MentionTarget.One("Bodhi"), MentionParser.parse("@bodhi cek ini", members))
        assertEquals(MentionTarget.One("Plenger"), MentionParser.parse("tolong @PLENGER review", members))
    }

    @Test
    fun `unknown mention is ignored`() {
        assertEquals(MentionTarget.All, MentionParser.parse("@siapa tolong bantu", members))
    }

    @Test
    fun `earliest mention wins`() {
        // @Bodhi muncul lebih dulu dari @Zoppo.
        assertEquals(MentionTarget.One("Bodhi"), MentionParser.parse("@Bodhi dan @Zoppo kerjakan", members))
    }

    @Test
    fun `isForMe matches broadcast and own name`() {
        assertTrue(MentionParser.isForMe("semua", "Zoppo"))
        assertTrue(MentionParser.isForMe("Zoppo", "Zoppo"))
        assertTrue(MentionParser.isForMe("zoppo", "Zoppo"))
        assertTrue(!MentionParser.isForMe("Bodhi", "Zoppo"))
    }
}
