package com.micron.emc.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.micron.emc.data.local.dao.ProjectDao
import com.micron.emc.data.local.dao.TaskDao
import com.micron.emc.data.local.entity.AuditLogEntity
import com.micron.emc.data.local.entity.EvidenceEntity
import com.micron.emc.data.local.entity.ProjectEntity
import com.micron.emc.data.local.entity.TaskEntity
import com.micron.emc.data.local.entity.TestResultEntity

@Database(
    entities = [
        TaskEntity::class,
        EvidenceEntity::class,
        TestResultEntity::class,
        ProjectEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "emc_control_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
