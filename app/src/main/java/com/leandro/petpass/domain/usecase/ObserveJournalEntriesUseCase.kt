package com.leandro.petpass.domain.usecase

import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow

class ObserveJournalEntriesUseCase(private val repository: JournalRepository) {
    operator fun invoke(petId: String): Flow<List<JournalEntry>> =
        repository.observeJournalEntries(petId)
}
