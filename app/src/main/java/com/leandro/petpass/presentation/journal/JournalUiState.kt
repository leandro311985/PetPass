package com.leandro.petpass.presentation.journal

import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.model.MomentCategory
import com.leandro.petpass.presentation.common.isValidDateDigits
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val title: String = "",
    val description: String = "",
    val category: MomentCategory = MomentCategory.OTHER,
    val date: String = SimpleDateFormat("ddMMyyyy", Locale.forLanguageTag("pt-BR")).format(Date()),
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val saveCompleted: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val canSave: Boolean
        get() = title.isNotBlank() && date.isValidDateDigits() && !isSaving
}
