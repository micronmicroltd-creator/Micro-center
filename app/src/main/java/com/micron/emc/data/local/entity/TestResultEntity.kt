package com.micron.emc.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey
    @ColumnInfo(name = "test_id")
    val testId: String,
    @ColumnInfo(name = "test_name")
    val testName: String,
    @ColumnInfo(name = "target_type")
    val targetType: String,
    @ColumnInfo(name = "target_id")
    val targetId: String,
    val status: String,
    val details: String?,
    @ColumnInfo(name = "executed_at")
    val executedAt: Long
)
