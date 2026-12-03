package com.leandro.petpass.data.local.mapper

import com.leandro.petpass.data.local.entity.JournalEntity
import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.model.MomentCategory

fun JournalEntity.toDomain(): JournalEntry {
    return JournalEntry(
        id = id,
        petId = petId,
        title = title,
        description = description,
        category = MomentCategory.fromName(category),
        date = date,
        photoUrl = photoUrl,
        createdAt = createdAt
    )
}

fun JournalEntry.toEntity(): JournalEntity {
    return JournalEntity(
        id = id,
        petId = petId,
        title = title,
        description = description,
        category = category.name,
        date = date,
        photoUrl = photoUrl,
        createdAt = createdAt
    )
}
