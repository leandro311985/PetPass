package com.leandro.petpass.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal_entries",
    foreignKeys = [
        ForeignKey(
            entity = PetEntity::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class JournalEntity(
    @PrimaryKey val id: String,
    val petId: String,
    val title: String,
    val description: String?,
    val category: String,
    val date: String,
    val photoUrl: String?,
    val createdAt: Long
)
