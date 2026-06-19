package com.mghyf.traveljournal.viewmodel

import com.mghyf.traveljournal.database.JournalEntity
import com.mghyf.traveljournal.model.AppUser
import com.mghyf.traveljournal.model.Destination

data class TravelUiState(
    val user: AppUser? = null,
    val destinations: List<Destination> = emptyList(),
    val journals: List<JournalEntity> = emptyList(),
    val useGrid: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
