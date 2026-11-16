package com.pranoy.weddingcheck.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ScheduleStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): DaySchedule? {
        val raw = prefs.getString(KEY, null) ?: return null
        return runCatching { decode(raw) }.getOrNull()
    }

    fun save(schedule: DaySchedule) {
        prefs.edit().putString(KEY, encode(schedule)).apply()
    }

    fun exportJson(schedule: DaySchedule): String = encode(schedule)

    fun importJson(raw: String): DaySchedule = decode(raw)

    private fun encode(schedule: DaySchedule): String {
        val selected = JSONArray()
        schedule.selected.forEach { ceremony ->
            val photos = JSONArray()
            ceremony.photoUris.forEach { photos.put(it) }
            selected.put(
                JSONObject()
                    .put("floor", ceremony.floor)
                    .put("time", ceremony.time)
                    .put("memo", ceremony.memo)
                    .put("photos", photos),
            )
        }
        val marked = JSONArray()
        schedule.markedKeys.forEach { marked.put(it) }
        val lines = JSONArray()
        schedule.lineKeys.forEach { lines.put(it) }
        return JSONObject()
            .put("pickerExpanded", schedule.pickerExpanded)
            .put("focusedKey", schedule.focusedKey ?: "")
            .put("selected", selected)
            .put("marked", marked)
            .put("lines", lines)
            .toString()
    }

    private fun decode(raw: String): DaySchedule {
        val root = JSONObject(raw)
        val selectedJson = root.getJSONArray("selected")
        val selected = buildList {
            for (index in 0 until selectedJson.length()) {
                val item = selectedJson.getJSONObject(index)
                val photosJson = item.optJSONArray("photos") ?: JSONArray()
                add(
                    Ceremony(
                        floor = item.getInt("floor"),
                        time = item.getString("time"),
                        memo = item.optString("memo"),
                        photoUris = List(photosJson.length()) { photosJson.getString(it) },
                    ),
                )
            }
        }.sortedWith(compareBy({ it.time }, { it.floor }))
        val requested = root.optString("focusedKey")
        val focused = requested.takeIf { key -> selected.any { it.key == key } }
            ?: selected.firstOrNull()?.key
        val markedJson = root.optJSONArray("marked") ?: JSONArray()
        val marked = buildSet {
            for (index in 0 until markedJson.length()) {
                add(markedJson.getString(index))
            }
        }
        val linesJson = root.optJSONArray("lines") ?: JSONArray()
        val lines = buildSet {
            for (index in 0 until linesJson.length()) {
                add(linesJson.getString(index))
            }
        }
        return DaySchedule(
            selected = selected,
            focusedKey = focused,
            pickerExpanded = root.optBoolean("pickerExpanded", true),
            markedKeys = marked,
            lineKeys = lines,
        )
    }

    private companion object {
        const val PREFS = "day_schedule"
        const val KEY = "schedule"
    }
}
