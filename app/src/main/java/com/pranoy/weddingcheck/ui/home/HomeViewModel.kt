package com.pranoy.weddingcheck.ui.home

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.pranoy.weddingcheck.data.AuthSession
import com.pranoy.weddingcheck.data.Ceremony
import com.pranoy.weddingcheck.data.DaySchedule
import com.pranoy.weddingcheck.data.PhotoFiles
import com.pranoy.weddingcheck.data.ScheduleRemote
import com.pranoy.weddingcheck.data.ScheduleStore
import java.util.concurrent.Executors

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ScheduleStore(app)
    private val auth = AuthSession(app)
    private val remote = ScheduleRemote(store, auth)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var generation = 0

    var state by mutableStateOf(store.load() ?: DaySchedule.sample())
        private set
    var refreshing by mutableStateOf(false)
        private set

    init {
        executor.execute {
            val pulled = runCatching { remote.pull() }.getOrNull()
            if (pulled != null) {
                store.save(pulled.stored)
                main.post { if (generation == 0) state = pulled.shown }
            }
        }
    }

    fun refresh() {
        if (refreshing) return
        refreshing = true
        val ticket = ++generation
        executor.execute {
            val pulled = runCatching { remote.pull() }.getOrNull()
            main.post {
                if (ticket == generation && pulled != null) {
                    store.save(pulled.stored)
                    state = pulled.shown
                }
                refreshing = false
            }
        }
    }

    fun toggleSlot(floor: Int, time: String) {
        val key = Ceremony(floor, time).key
        val removing = state.selected.firstOrNull { it.key == key }
        if (removing != null) discardPhotos(removing.photoUris)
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

    fun resetAll() {
        val photos = state.selected.flatMap { it.photoUris }
        discardPhotos(photos)
        update { current ->
            DaySchedule(
                selected = emptyList(),
                focusedKey = null,
                pickerExpanded = current.pickerExpanded,
            )
        }
    }

    fun saveInfo(key: String, memo: String, photos: List<String>) {
        val previous = state.selected.firstOrNull { it.key == key }?.photoUris.orEmpty()
        discardPhotos(previous.filter { it !in photos })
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

    private fun discardPhotos(paths: Collection<String>) {
        PhotoFiles.delete(paths.filter { !it.startsWith("http") && !it.startsWith("storage:") })
        val remotePaths = paths.toList()
        executor.execute { runCatching { remote.deletePhotos(remotePaths) } }
    }

    private fun update(block: (DaySchedule) -> DaySchedule) {
        state = block(state)
        store.save(state)
        val ticket = ++generation
        val snapshot = state
        executor.execute {
            val synced = runCatching { remote.push(snapshot) }.getOrNull() ?: return@execute
            store.save(synced.stored)
            main.post { if (ticket == generation) state = synced.shown }
        }
    }

    override fun onCleared() {
        executor.shutdown()
    }
}
