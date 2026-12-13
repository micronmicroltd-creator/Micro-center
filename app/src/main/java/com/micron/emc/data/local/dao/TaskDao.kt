package com.micron.emc.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.micron.emc.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY created_at DESC")
    fun observeTasks(): Flow<List<TaskEntity>>
}
