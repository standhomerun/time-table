package com.pranoy.weddingcheck.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.pranoy.weddingcheck.data.Ceremony
import com.pranoy.weddingcheck.data.DaySchedule
import com.pranoy.weddingcheck.data.PhotoFiles
import com.pranoy.weddingcheck.data.ScheduleStore

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ScheduleStore(app)

    var state by mutableStateOf(store.load() ?: DaySchedule.sample().also(store::save))
        private set

    fun toggleSlot(floor: Int, time: String) {
        val key = Ceremony(floor, time).key
        val removing = state.selected.firstOrNull { it.key == key }
        if (removing != null) PhotoFiles.delete(removing.photoUris)
        update { current ->
            val next = if (removing != null) {
                current.selected.filterNot { it.key == key }
            } else {
                current.selected + Ceremony(floor = floor, time = time)
            }.sortedWith(compareBy({ it.time }, { it.floor }))
            val focus = when {
                removing == null -> key
                current.focusedKey == key -> next.firstOrNull()?.key
                else -> current.focusedKey
            }
            val marked = if (removing != null) current.markedKeys - key else current.markedKeys
            val lines = if (removing != null) current.lineKeys - key else current.lineKeys
            current.copy(selected = next, focusedKey = focus, markedKeys = marked, lineKeys = lines)
        }
    }

    fun focus(key: String) = update { it.copy(focusedKey = key) }

    fun setPlate(floor: Int, time: String, enabled: Boolean) {
        val key = Ceremony(floor, time).key
        update { current ->
            if (!enabled) {
                current.copy(markedKeys = current.markedKeys - key)
            } else if (key in current.markedKeys) {
                current
            } else {
                val selected = if (current.selected.any { it.key == key }) {
                    current.selected
                } else {
                    (current.selected + Ceremony(floor = floor, time = time))
                        .sortedWith(compareBy({ it.time }, { it.floor }))
                }
                current.copy(selected = selected, markedKeys = current.markedKeys + key, focusedKey = key)
            }
        }
    }

    fun setLine(floor: Int, time: String, enabled: Boolean) {
        val key = Ceremony(floor, time).key
        update { current ->
            val lines = if (enabled) current.lineKeys + key else current.lineKeys - key
            current.copy(lineKeys = lines)
        }
    }

    fun togglePicker() = update { it.copy(pickerExpanded = !it.pickerExpanded) }

    fun saveInfo(key: String, memo: String, photos: List<String>) {
        val previous = state.selected.firstOrNull { it.key == key }?.photoUris.orEmpty()
        PhotoFiles.delete(previous.filter { it !in photos })
        update { current ->
            current.copy(
                selected = current.selected.map { ceremony ->
                    if (ceremony.key == key) {
                        ceremony.copy(memo = memo.trim(), photoUris = photos)
                    } else {
                        ceremony
                    }
                },
            )
        }
    }

    fun resetInfo(key: String) {
        val previous = state.selected.firstOrNull { it.key == key }?.photoUris.orEmpty()
        PhotoFiles.delete(previous)
        update { current ->
            current.copy(
                selected = current.selected.map { ceremony ->
                    if (ceremony.key == key) ceremony.copy(memo = "", photoUris = emptyList()) else ceremony
                },
            )
        }
    }

    private fun update(block: (DaySchedule) -> DaySchedule) {
        state = block(state)
        store.save(state)
    }
}
