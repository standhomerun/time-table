package com.pranoy.weddingcheck.data

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AuthSession(context: Context) {
    private val prefs = context.getSharedPreferences("owner_auth", Context.MODE_PRIVATE)

    fun hasSession(): Boolean = prefs.getString(REFRESH, null) != null

    fun accessToken(): String? = synchronized(prefs) {
        val refreshToken = prefs.getString(REFRESH, null) ?: return null
        val access = prefs.getString(ACCESS, null)
        val expiresAt = prefs.getLong(EXPIRES, 0L)
        val now = System.currentTimeMillis() / 1000
        if (!access.isNullOrBlank() && now < expiresAt - 60) return access
        refresh(refreshToken)
    }

    fun sendCode(): String? {
        val body = JSONObject().put("email", SupabaseConfig.ownerEmail).put("create_user", true)
        val result = post("/auth/v1/otp", body)
        if (result.code in 200..299) return null
        return message(result.body, "인증 메일을 보내지 못했습니다.")
    }

    fun verify(code: String): String? {
        val token = code.trim()
        if (token.length < 6) return "메일에 있는 숫자 코드를 입력해 주세요."
        val body = JSONObject()
            .put("email", SupabaseConfig.ownerEmail)
            .put("token", token)
            .put("type", "email")
        val result = post("/auth/v1/verify", body)
        if (result.code in 200..299 && save(result.body)) return null
        return message(result.body, "인증 코드가 맞지 않습니다.")
    }

    private fun refresh(refreshToken: String): String? {
        val body = JSONObject().put("refresh_token", refreshToken)
        val result = post("/auth/v1/token?grant_type=refresh_token", body)
        if (result.code !in 200..299 || !save(result.body)) {
            clear()
            return null
        }
        return prefs.getString(ACCESS, null)
    }

    private fun save(raw: String): Boolean {
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return false
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        if (access.isBlank() || refresh.isBlank()) return false
        val expiresAt = json.optLong("expires_at").takeIf { it > 0 }
            ?: (System.currentTimeMillis() / 1000 + json.optLong("expires_in", 3600))
        prefs.edit()
            .putString(ACCESS, access)
            .putString(REFRESH, refresh)
            .putLong(EXPIRES, expiresAt)
            .commit()
        return true
    }

    private fun clear() {
        prefs.edit().clear().commit()
    }

    private fun post(path: String, body: JSONObject): HttpResult {
        val conn = URL(SupabaseConfig.url + path).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("apikey", SupabaseConfig.key)
        conn.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.key}")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.connectTimeout = 15000
        conn.readTimeout = 20000
        conn.doOutput = true
        return try {
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            HttpResult(code, text)
        } catch (_: Exception) {
            HttpResult(0, "")
        } finally {
            conn.disconnect()
        }
    }

    private fun message(raw: String, fallback: String): String {
        val json = runCatching { JSONObject(raw) }.getOrNull()
        val msg = json?.optString("msg").orEmpty().ifBlank {
            json?.optString("error_description").orEmpty()
        }
        if (msg.contains("rate", ignoreCase = true)) return "잠시 뒤에 다시 요청해 주세요."
        return fallback
    }

    private data class HttpResult(val code: Int, val body: String)

    private companion object {
        const val ACCESS = "access"
        const val REFRESH = "refresh"
        const val EXPIRES = "expires"
    }
}
