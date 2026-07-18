package com.candle.bridge.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.candle.bridge.data.dao.EntryDao
import com.candle.bridge.data.entity.Entry
import kotlinx.coroutines.flow.Flow

class EntryRepository(private val entryDao: EntryDao) {

    fun getEntriesByType(type: String): Flow<List<Entry>> =
        entryDao.getEntriesByType(type)

    fun getAllEntries(): Flow<List<Entry>> =
        entryDao.getAllEntries()

    suspend fun getEntryById(id: Long): Entry? =
        entryDao.getEntryById(id)

    suspend fun insert(entry: Entry): Long =
        entryDao.insert(entry)

    suspend fun update(entry: Entry) =
        entryDao.update(entry)

    suspend fun delete(entry: Entry) =
        entryDao.delete(entry)

    suspend fun deleteById(id: Long) =
        entryDao.deleteById(id)

    suspend fun getUnsyncedEntries(): List<Entry> =
        entryDao.getUnsyncedEntries()

    suspend fun markAsSynced(id: Long) =
        entryDao.markAsSynced(id)

    fun search(query: String): Flow<List<Entry>> =
        entryDao.search(query)
}
