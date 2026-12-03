package com.leandro.petpass.presentation.journal

import com.leandro.petpass.domain.model.MomentCategory

sealed interface JournalEvent {
    data class TitleChanged(val value: String) : JournalEvent
    data class DescriptionChanged(val value: String) : JournalEvent
    data class CategoryChanged(val value: MomentCategory) : JournalEvent
    data class DateChanged(val value: String) : JournalEvent
    data class PhotoSelected(val uri: String?) : JournalEvent
    data class Delete(val entryId: String) : JournalEvent
    data object Save : JournalEvent
}
