package com.leandro.petpass.domain.usecase

import com.leandro.petpass.domain.repository.JournalRepository

class DeleteJournalEntryUseCase(private val repository: JournalRepository) {
    suspend operator fun invoke(entryId: String) {
        repository.deleteJournalEntry(entryId)
    }
}
