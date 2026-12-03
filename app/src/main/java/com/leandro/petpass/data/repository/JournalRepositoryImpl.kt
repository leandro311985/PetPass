package com.leandro.petpass.data.repository

import android.util.Log
import com.leandro.petpass.data.local.dao.JournalDao
import com.leandro.petpass.data.local.mapper.toDomain
import com.leandro.petpass.data.local.mapper.toEntity
import com.leandro.petpass.data.local.storage.LocalImageStorage
import com.leandro.petpass.domain.model.JournalEntry
import com.leandro.petpass.domain.repository.JournalRepository
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class JournalRepositoryImpl(
    private val journalDao: JournalDao,
    private val imageStorage: LocalImageStorage
) : JournalRepository {

    override fun observeJournalEntries(petId: String): Flow<List<JournalEntry>> =
        journalDao.observeJournalEntries(petId).map { entities ->
            entities.map { it.toDomain() }
                .map { entry -> entry to entry.date.toEpochMillis() }
                .sortedWith(
                    compareBy<Pair<JournalEntry, Long?>> { it.second == null }
                        .thenByDescending { it.second ?: Long.MIN_VALUE }
                        .thenByDescending { it.first.createdAt }
                )
                .map { it.first }
        }

    override suspend fun saveJournalEntry(entry: JournalEntry, photoUri: String?): Unit =
        withContext(Dispatchers.IO) {
            val finalPhotoPath = if (!photoUri.isNullOrBlank() && photoUri != entry.photoUrl) {
                imageStorage.saveImage(photoUri)
            } else {
                entry.photoUrl
            }

            try {
                journalDao.insertJournalEntry(
                    entry.copy(photoUrl = finalPhotoPath).toEntity()
                )
            } catch (exception: Exception) {
                if (!photoUri.isNullOrBlank() && photoUri != entry.photoUrl && finalPhotoPath != entry.photoUrl) {
                    finalPhotoPath?.let { path ->
                        if (!imageStorage.deleteImage(path)) {
                            Log.w("JournalRepository", "Could not remove an unused journal photo.")
                        }
                    }
                }
                throw exception
            }
        }

    override suspend fun deleteJournalEntry(entryId: String): Unit =
        withContext(Dispatchers.IO) {
            val entry = journalDao.getJournalEntry(entryId)
            journalDao.deleteJournalEntry(entryId)
            entry?.photoUrl?.let { path ->
                if (!imageStorage.deleteImage(path)) {
                    Log.w("JournalRepository", "Could not remove a deleted journal photo.")
                }
            }
        }

    private fun String.toEpochMillis(): Long? {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).apply {
            isLenient = false
        }
        val position = ParsePosition(0)
        val parsed = formatter.parse(this, position) ?: return null
        return parsed.takeIf { position.index == length }?.time
    }
}
