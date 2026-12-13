package com.micron.emc.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "log_id")
    val logId: Long = 0,
    @ColumnInfo(name = "event_id")
    val eventId: String,
    val action: String,
    @ColumnInfo(name = "target_type")
    val targetType: String,
    @ColumnInfo(name = "target_id")
    val targetId: String,
    @ColumnInfo(name = "before_state")
    val beforeState: String?,
    @ColumnInfo(name = "after_state")
    val afterState: String?,
    val reason: String?,
    @ColumnInfo(name = "user_id")
    val userId: String?,
    @ColumnInfo(name = "evidence_id")
    val evidenceId: String?,
    val timestamp: Long,
    val result: String
)
