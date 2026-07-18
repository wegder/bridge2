package com.candle.bridge.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.candle.bridge.BridgeApplication
import com.candle.bridge.data.entity.Entry
import com.candle.bridge.data.repository.EntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: EntryRepository
) : ViewModel() {

    private val _currentFilter = MutableStateFlow(EntryType.MOMENT)
    val currentFilter: StateFlow<EntryType> = _currentFilter

    fun setFilter(type: EntryType) {
        _currentFilter.value = type
    }

    fun getEntriesByType(type: String): Flow<List<Entry>> =
        repository.getEntriesByType(type)

    fun getAllEntries(): Flow<List<Entry>> =
        repository.getAllEntries()

    suspend fun getEntryById(id: Long): Entry? =
        repository.getEntryById(id)

    fun insert(entry: Entry, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insert(entry)
            onComplete(id)
        }
    }

    fun update(entry: Entry) {
        viewModelScope.launch {
            repository.update(entry.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun delete(entry: Entry) {
        viewModelScope.launch {
            repository.delete(entry)
        }
    }

    fun deleteById(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun search(query: String): Flow<List<Entry>> =
        repository.search(query)

    // ---------- 工厂 ----------

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = BridgeApplication.instance
                val repository = EntryRepository(app.database.entryDao())
                return MainViewModel(repository) as T
            }
        }
    }
}

enum class EntryType(val key: String, val label: String) {
    MOMENT("moment", "动态"),
    NOTE("note", "札记"),
    LETTER("letter", "未寄信"),
    PROJECT_LOG("project_log", "项目日志");

    companion object {
        fun fromKey(key: String): EntryType =
            entries.first { it.key == key }
    }
}
