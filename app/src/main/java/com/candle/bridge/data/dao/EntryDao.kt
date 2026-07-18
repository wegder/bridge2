package com.candle.bridge.data.dao

import androidx.room.*
import com.candle.bridge.data.entity.Entry
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {

    /** 按类型获取条目，按更新时间倒序 */
    @Query("SELECT * FROM entries WHERE type = :type ORDER BY updated_at DESC")
    fun getEntriesByType(type: String): Flow<List<Entry>>

    /** 获取所有条目 */
    @Query("SELECT * FROM entries ORDER BY updated_at DESC")
    fun getAllEntries(): Flow<List<Entry>>

    /** 按ID获取单条 */
    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getEntryById(id: Long): Entry?

    /** 插入 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: Entry): Long

    /** 更新 */
    @Update
    suspend fun update(entry: Entry)

    /** 删除 */
    @Delete
    suspend fun delete(entry: Entry)

    /** 按ID删除 */
    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** 获取待同步的条目 */
    @Query("SELECT * FROM entries WHERE sync_status IN ('local', 'pending_sync')")
    suspend fun getUnsyncedEntries(): List<Entry>

    /** 标记为已同步 */
    @Query("UPDATE entries SET sync_status = 'synced' WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    /** 搜索 */
    @Query("SELECT * FROM entries WHERE content LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' ORDER BY updated_at DESC")
    fun search(query: String): Flow<List<Entry>>
}
