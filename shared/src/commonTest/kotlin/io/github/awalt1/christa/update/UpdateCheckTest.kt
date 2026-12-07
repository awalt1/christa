package io.github.awalt1.christa.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateCheckTest {
    @Test
    fun versions() {
        assertEquals(listOf(1, 2, 3), UpdateCheck.parseVersion("v1.2.3"))
        assertEquals(listOf(0, 1, 0), UpdateCheck.parseVersion("0.1.0 (Desktop)"))
        assertNull(UpdateCheck.parseVersion("latest"))
        assertTrue(UpdateCheck.isNewer(listOf(0, 2), listOf(0, 1, 9)))
        assertTrue(UpdateCheck.isNewer(listOf(0, 1, 10), listOf(0, 1, 9)))
        assertFalse(UpdateCheck.isNewer(listOf(0, 1), listOf(0, 1, 0)))
        assertFalse(UpdateCheck.isNewer(listOf(0, 1, 0), listOf(0, 2, 0)))
    }

    @Test
    fun parseRelease() {
        val json = """
            {"url":"https:\/\/api.github.com\/x","tag_name":"v0.2.0","name":"Version 0.2 🎉",
             "draft":false,"prerelease":false,"body":"Neu:\r\n- \"Kacheln\"","assets":[
              {"name":"source.zip","size":10,"browser_download_url":"https://example.org/source.zip"},
              {"name":"christa-0.2.0.apk","size":12345678,"browser_download_url":"https://github.com/awalt1/christa/releases/download/v0.2.0/christa-0.2.0.apk"}
             ],"reactions":{"total_count":0,"+1":0},"score":1.5e2}
        """.trimIndent()
        val r = UpdateCheck.parseLatest(json)!!
        assertEquals("v0.2.0", r.tag)
        assertEquals(listOf(0, 2, 0), r.version)
        assertEquals("christa-0.2.0.apk", r.apkName)
        assertEquals(12345678L, r.apkSize)
    }

    @Test
    fun releaseWithoutApkOrBroken() {
        assertNull(UpdateCheck.parseLatest("""{"tag_name":"v1.0.0","assets":[]}"""))
        assertFailsWith<UpdateException> { UpdateCheck.parseLatest("""{"message":"API rate limit exceeded"}""") }
        assertFailsWith<UpdateException> { UpdateCheck.parseLatest("<html>") }
    }
}
