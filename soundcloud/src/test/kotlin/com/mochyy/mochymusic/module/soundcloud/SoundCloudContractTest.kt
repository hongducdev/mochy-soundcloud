package com.mochyy.mochymusic.module.soundcloud

import com.mochyy.mochymusic.module.AccountState
import com.mochyy.mochymusic.module.SourceModule
import com.mochyy.mochymusic.module.HttpRequest
import com.mochyy.mochymusic.module.HttpResponse
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.ModuleStorage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class SoundCloudContractTest {

    private class EmptyHost : ModuleHost {
        override val storage = object : ModuleStorage {
            private val values = HashMap<String, String>()
            override fun get(key: String): String? = values[key]
            override fun set(key: String, value: String?) {
                if (value == null) values.remove(key) else values[key] = value
            }
        }

        override fun http(request: HttpRequest) = HttpResponse(503, ByteArray(0))
        override fun log(message: String) = Unit
        override val folder: File = File(System.getProperty("java.io.tmpdir"), "sc-contract").apply { mkdirs() }
    }

    private fun attached() = SoundCloudModule().also { it.attach(EmptyHost()) }

    private fun attachedSignedIn(): SoundCloudModule {
        val host = EmptyHost()
        host.storage.set("oauth_token", "contract-test-token-1234567890")
        host.storage.set("user_id", "12345")
        host.storage.set("profile_name", "Contract Tester")
        return SoundCloudModule().also { it.attach(host) }
    }

    @Test
    fun guestIsReadyWithoutAnAccount() {
        val guest = SoundCloudGuestSource()
        guest.attach(EmptyHost())
        assertEquals(null, guest.signIn)
        assertTrue(guest.accountState() is AccountState.SignedIn)
        assertEquals("soundcloud_guest", guest.info.id)
        assertFalse(guest.info.id == attached().info.id)
    }

    @Test
    fun implementsApiFourSourceContract() {
        val module = attached()
        assertEquals(4, (module as SourceModule).info.apiVersion)
        assertTrue("https://soundcloud.com" in module.signIn.origins)
        assertTrue("https://secure.soundcloud.com" in module.signIn.origins)
        assertTrue(module.accountState() is AccountState.SignedOut)
    }

    @Test
    fun moduleLabelsFollowEnglishAndVietnameseLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            val english = attachedSignedIn()
            assertTrue(english.info.description.contains("SoundCloud"))
            assertFalse(english.info.description.contains("Nhạc"))
            assertEquals(listOf("Stream", "Account"), english.flairs)
            assertEquals("Sign in to SoundCloud", english.signIn.title)
            assertEquals("Liked Tracks", runBlocking { english.playlists(1) }.first().name)

            Locale.setDefault(Locale.forLanguageTag("vi"))
            val vietnamese = attachedSignedIn()
            assertTrue(vietnamese.info.description.contains("Nhạc SoundCloud"))
            assertEquals(listOf("Phát", "Tài khoản"), vietnamese.flairs)
            assertEquals("Đăng nhập SoundCloud", vietnamese.signIn.title)
            assertEquals("Bài đã thích", runBlocking { vietnamese.playlists(1) }.first().name)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
