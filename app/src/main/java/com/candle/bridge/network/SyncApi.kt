package com.candle.bridge.network

import com.candle.bridge.data.entity.Entry

/**
 * 云端同步接口（预留）
 *
 * 后续对接 Cloudflare Worker + D1 时：
 * - 实现此接口的 Retrofit/OkHttp 版本
 * - 在 Repository 中注入
 * - 配合 WorkManager 定期同步
 */
interface SyncApi {

    /** 上传单条记录 */
    suspend fun uploadEntry(entry: Entry): Result<Long>

    /** 批量上传 */
    suspend fun uploadEntries(entries: List<Entry>): Result<Int>

    /** 从云端拉取记录 */
    suspend fun fetchEntries(type: String? = null): Result<List<Entry>>

    /** 删除云端记录 */
    suspend fun deleteEntry(id: Long): Result<Unit>
}

/**
 * 默认空实现 —— 在云端未就绪前使用
 */
class NoOpSyncApi : SyncApi {
    override suspend fun uploadEntry(entry: Entry): Result<Long> =
        Result.success(entry.id)

    override suspend fun uploadEntries(entries: List<Entry>): Result<Int> =
        Result.success(entries.size)

    override suspend fun fetchEntries(type: String?): Result<List<Entry>> =
        Result.success(emptyList())

    override suspend fun deleteEntry(id: Long): Result<Unit> =
        Result.success(Unit)
}
