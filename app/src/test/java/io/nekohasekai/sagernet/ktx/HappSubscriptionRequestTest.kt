package io.nekohasekai.sagernet.ktx

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.Proxy
import java.net.URL
import java.net.URLStreamHandler
import java.security.cert.Certificate
import java.time.LocalDate
import javax.net.ssl.HttpsURLConnection

class HappSubscriptionRequestTest {
    private val odd = LocalDate.of(2026, 12, 3)
    private val even = odd.plusDays(1)
    private val device = HappSubscriptionRequest.Device("0123456789abcdef", "", "15", "Pixel 8")

    @Test
    fun `literal Happ user agents do not opt in to sending the Android ID`() {
        assertFalse(HappSubscriptionRequest.isPreset("Happ/3.13.0"))
        assertTrue(HappSubscriptionRequest.isPreset(HappSubscriptionRequest.PRESET))
        assertFalse(HappSubscriptionRequest.isPreset("Happ/4.13.0"))
        assertFalse(HappSubscriptionRequest.isPreset("Happ/4.13.0/Android/custom"))
    }

    @Test
    fun `phone request without HWID sends only Happ UA and locale`() {
        assertEquals(
            mapOf(
                "User-Agent" to "Happ/4.13.0/Android/17957588301671773547",
                "X-Device-Locale" to "ru",
            ),
            HappSubscriptionRequest.headers(odd, false, "ru", null, "x-hwid: unused\r\nX-Ver-OS: unused"),
        )
    }

    @Test
    fun `TV request with HWID uses the even suffix and device fields`() {
        assertEquals(
            mapOf(
                "User-Agent" to "Happ/4.13.0/AndroidTV/17957588301671773647",
                "X-Device-Locale" to "en",
                "X-HWID" to device.id,
                "X-Device-OS" to "AndroidTV",
                "X-Ver-OS" to "15",
                "X-Device-model" to "Pixel 8",
            ),
            HappSubscriptionRequest.headers(even, true, "en", device, ""),
        )
    }

    @Test
    fun `explicit header overrides are case insensitive and cannot replace the host`() {
        val headers = HappSubscriptionRequest.headers(
            odd, false, "en", device.copy(os = "CustomOS"),
            "user-agent: Custom/1\nUSER-AGENT: \nX-Extra: extra\nx-device-model: custom model\nHost: other.invalid",
        )
        assertEquals("Custom/1", headers["User-Agent"])
        assertEquals("CustomOS", headers["X-Device-OS"])
        assertEquals("custom model", headers["X-Device-model"])
        assertEquals("extra", headers["X-Extra"])
        assertNull(headers["Host"])
    }

    @Test
    fun `only valid HTTPS origins are accepted`() {
        assertEquals("sub.invalid", HappSubscriptionRequest.httpsUrl("https://sub.invalid/path").host)
        listOf("http://sub.invalid", "content://sub.invalid", "https:///path", "not a URL").forEach { url ->
            assertThrows(IllegalArgumentException::class.java) { HappSubscriptionRequest.httpsUrl(url) }
        }
    }

    @Test
    fun `redirect response is terminal even with a device ID`() {
        val connection = testConnection(status = 302, responseHeaders = mapOf("Location" to "https://other.invalid"))
        val headers = HappSubscriptionRequest.headers(odd, false, "ru", device, "")
        val error = assertThrows(IOException::class.java) {
            HappSubscriptionRequest.fetch(connection.url, headers, Proxy.NO_PROXY)
        }
        assertEquals("Happ subscription returned HTTP 302", error.message)
        assertEquals(device.id, connection.getRequestProperty("X-HWID"))
        assertFalse(connection.instanceFollowRedirects)
        assertFalse(connection.readBody)
        assertTrue(connection.disconnected)
    }

    @Test
    fun `successful response preserves body and subscription metadata`() {
        val connection = testConnection(
            status = 200,
            body = "[{\"remarks\":\"synthetic\",\"outbounds\":[]}]",
            responseHeaders = mapOf("Subscription-Userinfo" to "download=1", "X-HWID-Not-Supported" to "true"),
        )
        val response = HappSubscriptionRequest.fetch(connection.url, emptyMap(), Proxy.NO_PROXY)
        assertEquals(connection.body, response.body)
        assertEquals("download=1", response.userinfo)
        assertTrue(response.hwidNotSupported)
        assertEquals("GET", connection.requestMethod)
        assertFalse(connection.doOutput)
        assertTrue(connection.disconnected)
    }

    private fun testConnection(
        status: Int,
        body: String = "",
        responseHeaders: Map<String, String> = emptyMap(),
    ): TestConnection {
        lateinit var connection: TestConnection
        val url = URL(null, "https://sub.invalid/path", object : URLStreamHandler() {
            override fun openConnection(url: URL): TestConnection = connection
            override fun openConnection(url: URL, proxy: Proxy): TestConnection = connection
        })
        connection = TestConnection(url, status, body, responseHeaders)
        return connection
    }

    private class TestConnection(
        url: URL,
        private val status: Int,
        val body: String,
        private val responseHeaders: Map<String, String>,
    ) : HttpsURLConnection(url) {
        var disconnected = false
        var readBody = false
        override fun connect() = Unit
        override fun disconnect() { disconnected = true }
        override fun usingProxy() = false
        override fun getCipherSuite() = error("no network")
        override fun getLocalCertificates(): Array<Certificate>? = null
        override fun getServerCertificates(): Array<Certificate>? = null
        override fun getResponseCode() = status
        override fun getHeaderField(name: String): String? = responseHeaders[name]
        override fun getInputStream() = body.byteInputStream().also { readBody = true }
    }
}
