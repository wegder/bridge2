package com.candle.bridge.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 类型: "moment" | "note" | "letter" | "project_log" */
    @ColumnInfo(name = "type")
    val type: String,

    /** 标题 (动态可无标题) */
    @ColumnInfo(name = "title")
    val title: String? = null,

    /** 正文 */
    @ColumnInfo(name = "content")
    val content: String,

    /** 未寄信的收信人 */
    @ColumnInfo(name = "recipient")
    val recipient: String? = null,

    /** 项目日志的项目名称 */
    @ColumnInfo(name = "project_name")
    val projectName: String? = null,

    /** 创建时间戳 (ms) */
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    /** 更新时间戳 (ms) */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    /** 同步状态: "local" | "pending_sync" | "synced" */
    @ColumnInfo(name = "sync_status")
    val syncStatus: String = "local"
)
