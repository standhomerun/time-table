package com.pranoy.weddingcheck.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.UUID

class ScheduleRemote(
    private val store: ScheduleStore,
    private val auth: AuthSession,
) {
    private val signedUrls = mutableMapOf<String, String>()
    private val storagePaths = mutableMapOf<String, String>()

    fun pull(): Synced? {
        val conn = open("/rest/v1/schedule?id=eq.current&select=payload", "GET")
        val code = conn.responseCode
        val body = read(conn, code)
        if (code !in 200..299) return null
        val rows = JSONArray(body)
        if (rows.length() == 0) return null
        val payload = rows.getJSONObject(0).optJSONObject("payload") ?: return null
        return synced(store.importJson(payload.toString()))
    }

    fun push(schedule: DaySchedule): Synced {
        val synced = synced(schedule)
        val body = JSONObject()
            .put("id", "current")
            .put("payload", JSONObject(store.exportJson(synced.stored)))
            .put("updated_at", Instant.now().toString())
        val conn = open("/rest/v1/schedule", "POST")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Prefer", "resolution=merge-duplicates")
        conn.doOutput = true
        conn.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = conn.responseCode
        read(conn, code)
        if (code !in 200..299) error("일정 저장에 실패했습니다.")
        return synced
    }

    fun deletePhotos(paths: Collection<String>) {
        paths.forEach { path ->
            val storage = storagePath(path) ?: return@forEach
            val conn = open("/storage/v1/object/ceremony-photos/$storage", "DELETE")
            val code = conn.responseCode
            read(conn, code)
            signedUrls.remove(storage)
            storagePaths.entries.removeIf { it.value == storage }
        }
    }

    private fun synced(schedule: DaySchedule): Synced {
        val stored = schedule.copy(
            selected = schedule.selected.map { ceremony ->
                ceremony.copy(photoUris = ceremony.photoUris.map { storedPhoto(it) })
            },
        )
        val shown = stored.copy(
            selected = stored.selected.map { ceremony ->
                ceremony.copy(photoUris = ceremony.photoUris.map { shownPhoto(it) })
            },
        )
        return Synced(stored = stored, shown = shown)
    }

    private fun storedPhoto(path: String): String {
        storagePath(path)?.let { return "storage:$it" }
        val file = File(path)
        if (!file.isFile) return path
        return "storage:${upload(file)}"
    }

    private fun shownPhoto(path: String): String {
        val storage = storagePath(path) ?: return path
        signedUrls[storage]?.let { return it }
        val signed = sign(storage)
        signedUrls[storage] = signed
        storagePaths[signed] = storage
        return signed
    }

    private fun storagePath(path: String): String? {
        if (path.startsWith("storage:")) return path.removePrefix("storage:")
        return storagePaths[path]
    }

    private fun upload(file: File): String {
        val path = "${System.currentTimeMillis().toString(36)}-${UUID.randomUUID().toString().take(8)}.jpg"
        val conn = open("/storage/v1/object/ceremony-photos/$path", "POST")
        conn.setRequestProperty("Content-Type", "image/jpeg")
        conn.doOutput = true
        file.inputStream().use { input -> conn.outputStream.use { output -> input.copyTo(output) } }
        val code = conn.responseCode
        read(conn, code)
        if (code !in 200..299) error("사진 업로드에 실패했습니다.")
        return path
    }

    private fun sign(path: String): String {
        val conn = open("/storage/v1/object/sign/ceremony-photos/$path", "POST")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.outputStream.use { it.write("""{"expiresIn":21600}""".toByteArray()) }
        val code = conn.responseCode
        val body = read(conn, code)
        if (code !in 200..299) error("사진 주소를 만들지 못했습니다.")
        val signed = JSONObject(body).optString("signedURL").ifBlank {
            JSONObject(body).optString("signedUrl")
        }
        return SupabaseConfig.url + "/storage/v1" + signed
    }

    private fun open(path: String, method: String): HttpURLConnection {
        val token = auth.accessToken() ?: error("로그인이 필요합니다.")
        val conn = URL(SupabaseConfig.url + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.setRequestProperty("apikey", SupabaseConfig.key)
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.connectTimeout = 15000
        conn.readTimeout = 20000
        return conn
    }

    private fun read(conn: HttpURLConnection, code: Int): String {
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }
}

data class Synced(
    val stored: DaySchedule,
    val shown: DaySchedule,
)
