package com.candle.bridge.network

import com.candle.bridge.data.repository.EntryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 同步服务（预留）
 *
 * 当云端 Worker + D1 + MCP 工具就绪后：
 * - 替换 syncApi 为真实实现
 * - 在 Application 中初始化
 * - 可用 WorkManager 定期调度
 */
class SyncService(
    private val repository: EntryRepository,
    private val syncApi: SyncApi = NoOpSyncApi()
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * 将本地未同步的记录推送到云端
     */
    fun pushToCloud() {
        scope.launch {
            val unsynced = repository.getUnsyncedEntries()
            if (unsynced.isEmpty()) return@launch

            syncApi.uploadEntries(unsynced)
                .onSuccess {
                    unsynced.forEach { entry ->
                        repository.markAsSynced(entry.id)
                    }
                }
        }
    }

    /**
     * 从云端拉取并合并到本地
     */
    fun pullFromCloud(type: String? = null) {
        scope.launch {
            syncApi.fetchEntries(type)
                .onSuccess { cloudEntries ->
                    cloudEntries.forEach { entry ->
                        repository.insert(
                            entry.copy(syncStatus = "synced")
                        )
                    }
                }
        }
    }
}
