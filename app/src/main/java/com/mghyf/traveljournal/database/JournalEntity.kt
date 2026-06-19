package com.mghyf.traveljournal.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal",
    indices = [Index(value = ["remoteId"], unique = true)]
)
data class JournalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val remoteId: String? = null,
    val userEmail: String,
    val title: String,
    val note: String,
    val destination: String,
    val localImageUri: String? = null,
    val isSynced: Boolean = false,
    val updatedAt: Long
)
