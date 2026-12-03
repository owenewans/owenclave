package io.nekohasekai.sagernet.ktx

import java.io.IOException
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URI
import java.net.URISyntaxException
import java.net.URL
import java.time.LocalDate
import java.util.Base64
import java.util.TreeMap
import javax.net.ssl.HttpsURLConnection

internal object HappSubscriptionRequest {
    private const val USER_AGENT_PREFIX = "Happ/4.13.0"
    const val PRESET = "$USER_AGENT_PREFIX (simulate)"

    fun isPreset(userAgent: String) = userAgent == PRESET

    data class Device(val id: String, val os: String, val version: String, val model: String)

    data class Response(val body: String, val userinfo: String, val hwidNotSupported: Boolean)

    private val deviceHeaders = setOf("X-HWID", "X-Device-OS", "X-Ver-OS", "X-Device-model")

    fun headers(
        today: LocalDate,
        isTv: Boolean,
        language: String,
        device: Device?,
        customHeaders: String,
    ): Map<String, String> {
        val platform = if (isTv) "AndroidTV" else "Android"
        val digit = if (today.dayOfMonth % 2 == 0) 6 else 5
        return TreeMap<String, String>(String.CASE_INSENSITIVE_ORDER).apply {
            put("User-Agent", "$USER_AGENT_PREFIX/$platform/17957588301671773${digit}47")
            put("X-Device-Locale", language)
            if (device != null) {
                put("X-HWID", device.id)
                put("X-Device-OS", device.os.ifEmpty { platform })
                put("X-Ver-OS", device.version)
                put("X-Device-model", device.model)
            }
            for (header in customHeaders.replace("\r\n", "\n").lineSequence()) {
                if (header.isEmpty()) continue
                require(':' in header) { "invalid http header" }
                val name = header.substringBefore(':').trim()
                val value = header.substringAfter(':').trimStart()
                if (name.equals("Host", ignoreCase = true)) continue
                if (device == null && deviceHeaders.any { it.equals(name, ignoreCase = true) }) continue
                if (name.equals("User-Agent", ignoreCase = true) && value.isBlank()) continue
                put(name, value)
            }
        }
    }

    fun httpsUrl(link: String): URL {
        val uri = try {
            URI(link).parseServerAuthority()
        } catch (_: URISyntaxException) {
            null
        }
        require(uri != null && uri.scheme.equals("https", ignoreCase = true) && uri.host != null) {
            "Happ subscriptions require a valid HTTPS URL"
        }
        return uri.toURL()
    }

    fun fetch(url: URL, headers: Map<String, String>, proxy: Proxy): Response {
        require(url.protocol == "https" && url.host.isNotEmpty())
        val connection = url.openConnection(proxy) as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.requestMethod = "GET"
            connection.connectTimeout = 20_000
            connection.readTimeout = 20_000
            connection.useCaches = false
            url.toURI().userInfo?.let { userInfo ->
                val credentials = if (':' in userInfo) userInfo else "$userInfo:"
                val basicAuth = Base64.getEncoder().encodeToString(credentials.toByteArray())
                connection.setRequestProperty("Authorization", "Basic $basicAuth")
            }
            headers.forEach(connection::setRequestProperty)
            val status = connection.responseCode
            if (status != HttpURLConnection.HTTP_OK) {
                // don't include the redirect URL or response body in the error
                throw IOException("Happ subscription returned HTTP $status")
            }
            return Response(
                connection.inputStream.bufferedReader().use { it.readText() },
                connection.getHeaderField("Subscription-Userinfo").orEmpty(),
                connection.getHeaderField("X-HWID-Not-Supported").equals("true", ignoreCase = true),
            )
        } finally {
            connection.disconnect()
        }
    }
}
