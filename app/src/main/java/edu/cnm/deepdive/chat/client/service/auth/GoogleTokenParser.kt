package edu.cnm.deepdive.chat.client.service.auth

import android.util.Base64
import jakarta.inject.Inject
import org.json.JSONObject
import java.net.URI
import java.net.URISyntaxException
import java.net.URL

class GoogleTokenParser @Inject constructor() : TokenParser {
    override fun extractSubject(token: String): String {
        return extract(token).getString("sub")
    }
    override fun isExpired(token: String): Boolean {
        return try {
            val expiration = extract(token).getLong("exp")
            expiration < System.currentTimeMillis() / 1000 + 300
        } catch (e: Exception) {
            true
        }
    }
    override fun extractName(token: String): String {
        return extract(token).getString("name")
    }

    override fun extractAvatarUrl(token: String): URL? {
        val picture = extract(token).opt("picture") as? String ?: return null
        val uri = try {
            URI(picture)
        } catch (_: URISyntaxException) {
            return null
        }
        val scheme = uri.scheme
        return if (uri.host != null && (scheme.equals("https", true) || scheme.equals("http", true))) {
            uri.toURL()
        } else {
            null
        }
    }

    private fun extract(token: String): JSONObject {
        val payload = token.split(".")[1]
        val decodedPayload = String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP))
        return JSONObject(decodedPayload)
    }

}
