package com.leandro.petpass.domain.usecase

import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.repository.JournalRepository

class SaveJournalEntryUseCase(private val repository: JournalRepository) {
    suspend operator fun invoke(entry: JournalEntry, photoUri: String? = null) {
        require(entry.title.isNotBlank()) { "Título do momento é obrigatório" }
        require(entry.date.isNotBlank()) { "Data do momento é obrigatória" }
        repository.saveJournalEntry(entry, photoUri)
    }
}
