package com.pranoy.weddingcheck.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object PhotoFiles {
    fun import(context: Context, uri: Uri): String {
        val dir = File(context.filesDir, "ceremony-photos").apply { mkdirs() }
        val dest = File(dir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri).use { input ->
            checkNotNull(input) { "사진을 열 수 없습니다." }
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        return dest.absolutePath
    }

    fun imageModel(path: String): Any {
        return if (path.startsWith("https://") || path.startsWith("http://")) path else File(path)
    }

    fun delete(paths: Collection<String>) {
        paths.forEach { path ->
            runCatching { File(path).delete() }
        }
    }
}
