package com.micron.emc.ui.project

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.micron.emc.data.local.AppDatabase
import com.micron.emc.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectViewModel(application: Application) : AndroidViewModel(application) {
    private val projectDao = AppDatabase.getDatabase(application).projectDao()

    val projects = projectDao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun seedMockData() {
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val mockProjects = listOf(
                ProjectEntity("PRJ-001", "EMC Control Phase 2", "Developing Project & Work modules", "ACTIVE", "owner", timestamp, timestamp),
                ProjectEntity("PRJ-002", "MC Control Refactor", "Paused due to priority shift", "PAUSED", "owner", timestamp, timestamp),
                ProjectEntity("PRJ-003", "Database Schema v1", "Initial SQLite setup", "COMPLETED", "owner", timestamp, timestamp)
            )
            projectDao.insertProjects(mockProjects)
        }
    }
}
