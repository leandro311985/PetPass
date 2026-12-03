package com.leandro.petpass.presentation.journal

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.model.MomentCategory
import com.leandro.petpass.domain.usecase.DeleteJournalEntryUseCase
import com.leandro.petpass.domain.usecase.ObserveJournalEntriesUseCase
import com.leandro.petpass.domain.usecase.SaveJournalEntryUseCase
import com.leandro.petpass.presentation.common.toDateDisplayFormat
import com.leandro.petpass.presentation.common.isValidDateDigits
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JournalViewModel(
    private val petId: String,
    private val observeJournalEntries: ObserveJournalEntriesUseCase,
    private val saveJournalEntry: SaveJournalEntryUseCase,
    private val deleteJournalEntry: DeleteJournalEntryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                observeJournalEntries(petId).collect { entries ->
                    _uiState.update { it.copy(entries = entries) }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("JournalViewModel", "Failed to observe journal entries", exception)
                _uiState.update {
                    it.copy(errorMessage = "Não foi possível carregar os momentos do diário.")
                }
            }
        }
    }

    fun onEvent(event: JournalEvent) {
        when (event) {
            is JournalEvent.TitleChanged -> updateState { copy(title = event.value) }
            is JournalEvent.DescriptionChanged -> updateState { copy(description = event.value) }
            is JournalEvent.CategoryChanged -> updateState { copy(category = event.value) }
            is JournalEvent.DateChanged ->
                updateState { copy(date = event.value.filter(Char::isDigit).take(8)) }
            is JournalEvent.PhotoSelected -> updateState { copy(photoUri = event.uri) }
            is JournalEvent.Delete -> delete(event.entryId)
            JournalEvent.Save -> save()
        }
    }

    private fun updateState(update: JournalUiState.() -> JournalUiState) {
        _uiState.update {
            it.update().copy(
                saveCompleted = false,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    private fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        if (state.title.isBlank() || !state.date.isValidDateDigits()) {
            _uiState.update {
                it.copy(errorMessage = "Informe um título e uma data válida.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    saveCompleted = false,
                    errorMessage = null,
                    successMessage = null
                )
            }
            try {
                saveJournalEntry(
                    entry = JournalEntry(
                        id = UUID.randomUUID().toString(),
                        petId = petId,
                        title = state.title.trim(),
                        description = state.description.trim().ifBlank { null },
                        category = state.category,
                        date = state.date.toDateDisplayFormat(),
                        photoUrl = null
                    ),
                    photoUri = state.photoUri
                )
                _uiState.update {
                    it.copy(
                        title = "",
                        description = "",
                        category = MomentCategory.OTHER,
                        date = java.text.SimpleDateFormat(
                            "ddMMyyyy",
                            java.util.Locale.forLanguageTag("pt-BR")
                        ).format(java.util.Date()),
                        photoUri = null,
                        isSaving = false,
                        saveCompleted = true,
                        successMessage = "Momento inesquecível salvo!"
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                _uiState.update {
                    it.copy(isSaving = false, saveCompleted = false, errorMessage = exception.message)
                }
            } catch (exception: Exception) {
                Log.e("JournalViewModel", "Failed to save journal entry", exception)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveCompleted = false,
                        errorMessage = "Não foi possível salvar o momento. Tente novamente."
                    )
                }
            }
        }
    }

    private fun delete(entryId: String) {
        viewModelScope.launch {
            try {
                deleteJournalEntry(entryId)
                _uiState.update { it.copy(successMessage = "Momento removido.") }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("JournalViewModel", "Failed to delete entry", exception)
                _uiState.update { it.copy(errorMessage = "Não foi possível remover o momento.") }
            }
        }
    }

    class Factory(
        private val petId: String,
        private val observeJournalEntries: ObserveJournalEntriesUseCase,
        private val saveJournalEntry: SaveJournalEntryUseCase,
        private val deleteJournalEntry: DeleteJournalEntryUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(JournalViewModel::class.java)) {
                throw IllegalArgumentException("ViewModel não suportada: ${modelClass.name}")
            }
            return JournalViewModel(
                petId,
                observeJournalEntries,
                saveJournalEntry,
                deleteJournalEntry
            ) as T
        }
    }
}
