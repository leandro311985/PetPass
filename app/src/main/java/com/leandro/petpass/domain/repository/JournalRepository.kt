package com.leandro.petpass.domain.repository

import com.leandro.petpass.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun observeJournalEntries(petId: String): Flow<List<JournalEntry>>
    suspend fun saveJournalEntry(entry: JournalEntry, photoUri: String? = null)
    suspend fun deleteJournalEntry(entryId: String)
}
