package com.leandro.petpass.util

import android.content.Context
import android.net.Uri
import com.leandro.petpass.data.local.PetPassDatabase
import com.leandro.petpass.data.local.entity.ExamEntity
import com.leandro.petpass.data.local.entity.JournalEntity
import com.leandro.petpass.data.local.entity.PetEntity
import com.leandro.petpass.data.local.entity.VaccineEntity
import com.leandro.petpass.data.local.entity.WeightEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(
    private val context: Context,
    private val database: PetPassDatabase
) {
    suspend fun exportBackup(outputUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pets = database.petDao().observePets().first()
            val vaccines = database.vaccineDao().observeAllVaccines().first()
            val weights = database.weightDao().observeAllWeightRecords().first()
            val exams = database.examDao().observeAllExams().first()

            val journalEntries = mutableListOf<JournalEntity>()
            pets.forEach { pet ->
                val entries = database.journalDao().observeJournalEntries(pet.id).first()
                journalEntries.addAll(entries)
            }

            val rootJson = JSONObject()
            rootJson.put("version", 1)
            rootJson.put("createdAt", System.currentTimeMillis())

            val petsArray = JSONArray()
            pets.forEach { pet ->
                val photoFileName = pet.photoPath?.let { File(it).name }
                petsArray.put(
                    JSONObject().apply {
                        put("id", pet.id)
                        put("name", pet.name)
                        put("species", pet.species)
                        put("breed", pet.breed)
                        put("birthDate", pet.birthDate)
                        put("gender", pet.gender)
                        put("rga", pet.rga)
                        put("microchip", pet.microchip)
                        put("ownerName", pet.ownerName)
                        put("emergencyPhone", pet.emergencyPhone)
                        put("photoFileName", photoFileName)
                        put("bloodType", pet.bloodType)
                        put("medicalNotes", pet.medicalNotes)
                        put("createdAt", pet.createdAt)
                    }
                )
            }
            rootJson.put("pets", petsArray)

            val vaccinesArray = JSONArray()
            vaccines.forEach { v ->
                vaccinesArray.put(
                    JSONObject().apply {
                        put("id", v.id)
                        put("petId", v.petId)
                        put("name", v.name)
                        put("administeredAt", v.administeredAt)
                        put("nextDueDate", v.nextDueDate)
                        put("veterinarian", v.veterinarian)
                        put("notes", v.notes)
                        put("createdAt", v.createdAt)
                    }
                )
            }
            rootJson.put("vaccines", vaccinesArray)

            val weightsArray = JSONArray()
            weights.forEach { w ->
                weightsArray.put(
                    JSONObject().apply {
                        put("id", w.id)
                        put("petId", w.petId)
                        put("weightKg", w.weightKg)
                        put("measuredAt", w.measuredAt)
                        put("veterinarian", w.veterinarian)
                        put("notes", w.notes)
                        put("createdAt", w.createdAt)
                    }
                )
            }
            rootJson.put("weights", weightsArray)

            val examsArray = JSONArray()
            exams.forEach { e ->
                examsArray.put(
                    JSONObject().apply {
                        put("id", e.id)
                        put("petId", e.petId)
                        put("name", e.name)
                        put("performedAt", e.performedAt)
                        put("veterinarian", e.veterinarian)
                        put("result", e.result)
                        put("nextDueDate", e.nextDueDate)
                        put("reminderDismissed", e.reminderDismissed)
                        put("createdAt", e.createdAt)
                    }
                )
            }
            rootJson.put("exams", examsArray)

            val journalArray = JSONArray()
            journalEntries.forEach { j ->
                val photoFileName = j.photoUrl?.let { File(it).name }
                journalArray.put(
                    JSONObject().apply {
                        put("id", j.id)
                        put("petId", j.petId)
                        put("title", j.title)
                        put("description", j.description)
                        put("category", j.category)
                        put("date", j.date)
                        put("photoFileName", photoFileName)
                        put("createdAt", j.createdAt)
                    }
                )
            }
            rootJson.put("journal_entries", journalArray)

            val outputStream = context.contentResolver.openOutputStream(outputUri)
                ?: throw IllegalStateException("Não foi possível abrir o arquivo para escrita.")

            ZipOutputStream(outputStream).use { zipOut ->
                val jsonBytes = rootJson.toString(2).toByteArray(Charsets.UTF_8)
                zipOut.putNextEntry(ZipEntry("backup_data.json"))
                zipOut.write(jsonBytes)
                zipOut.closeEntry()

                val imageDir = File(context.filesDir, "pet-images")
                if (imageDir.exists() && imageDir.isDirectory) {
                    imageDir.listFiles()?.forEach { imageFile ->
                        if (imageFile.isFile) {
                            zipOut.putNextEntry(ZipEntry("photos/" + imageFile.name))
                            FileInputStream(imageFile).use { it.copyTo(zipOut) }
                            zipOut.closeEntry()
                        }
                    }
                }
            }
        }
    }

    suspend fun importBackup(inputUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(inputUri)
                ?: throw IllegalStateException("Não foi possível abrir o arquivo de backup.")

            val imageDir = File(context.filesDir, "pet-images")
            if (!imageDir.exists()) imageDir.mkdirs()

            var jsonContent: String? = null

            ZipInputStream(inputStream).use { zipIn ->
                var entry = zipIn.nextEntry
                while (entry != null) {
                    if (entry.name == "backup_data.json") {
                        jsonContent = zipIn.bufferedReader().readText()
                    } else if (entry.name.startsWith("photos/") && !entry.isDirectory) {
                        val fileName = File(entry.name.removePrefix("photos/")).name
                        if (fileName.isNotBlank()) {
                            val destFile = File(imageDir, fileName)
                            FileOutputStream(destFile).use { out ->
                                zipIn.copyTo(out)
                            }
                        }
                    }
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }

            val validJson = jsonContent ?: throw IllegalArgumentException("Arquivo de backup inválido (JSON não encontrado).")
            val rootJson = JSONObject(validJson)

            val petsArray = rootJson.optJSONArray("pets") ?: JSONArray()
            for (i in 0 until petsArray.length()) {
                val obj = petsArray.getJSONObject(i)
                val photoFileName = if (obj.has("photoFileName") && !obj.isNull("photoFileName")) obj.getString("photoFileName") else null
                val photoPath = photoFileName?.let { File(imageDir, it).absolutePath }

                val pet = PetEntity(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    species = obj.getString("species"),
                    breed = obj.optString("breed", ""),
                    birthDate = obj.getString("birthDate"),
                    gender = obj.getString("gender"),
                    rga = obj.optString("rga", ""),
                    microchip = obj.optString("microchip", ""),
                    ownerName = obj.getString("ownerName"),
                    emergencyPhone = obj.getString("emergencyPhone"),
                    photoPath = photoPath,
                    bloodType = obj.optString("bloodType", ""),
                    medicalNotes = obj.optString("medicalNotes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                database.petDao().upsertPet(pet)
            }

            val vaccinesArray = rootJson.optJSONArray("vaccines") ?: JSONArray()
            for (i in 0 until vaccinesArray.length()) {
                val obj = vaccinesArray.getJSONObject(i)
                val vaccine = VaccineEntity(
                    id = obj.getString("id"),
                    petId = obj.getString("petId"),
                    name = obj.getString("name"),
                    administeredAt = obj.getString("administeredAt"),
                    nextDueDate = if (obj.has("nextDueDate") && !obj.isNull("nextDueDate")) obj.getString("nextDueDate") else null,
                    veterinarian = if (obj.has("veterinarian") && !obj.isNull("veterinarian")) obj.getString("veterinarian") else null,
                    notes = if (obj.has("notes") && !obj.isNull("notes")) obj.getString("notes") else null,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                database.vaccineDao().insertVaccine(vaccine)
            }

            val weightsArray = rootJson.optJSONArray("weights") ?: JSONArray()
            for (i in 0 until weightsArray.length()) {
                val obj = weightsArray.getJSONObject(i)
                val weight = WeightEntity(
                    id = obj.getString("id"),
                    petId = obj.getString("petId"),
                    weightKg = obj.getDouble("weightKg"),
                    measuredAt = obj.getString("measuredAt"),
                    veterinarian = if (obj.has("veterinarian") && !obj.isNull("veterinarian")) obj.getString("veterinarian") else null,
                    notes = if (obj.has("notes") && !obj.isNull("notes")) obj.getString("notes") else null,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                database.weightDao().insertWeightRecord(weight)
            }

            val examsArray = rootJson.optJSONArray("exams") ?: JSONArray()
            for (i in 0 until examsArray.length()) {
                val obj = examsArray.getJSONObject(i)
                val exam = ExamEntity(
                    id = obj.getString("id"),
                    petId = obj.getString("petId"),
                    name = obj.getString("name"),
                    performedAt = obj.getString("performedAt"),
                    veterinarian = if (obj.has("veterinarian") && !obj.isNull("veterinarian")) obj.getString("veterinarian") else null,
                    result = if (obj.has("result") && !obj.isNull("result")) obj.getString("result") else null,
                    nextDueDate = if (obj.has("nextDueDate") && !obj.isNull("nextDueDate")) obj.getString("nextDueDate") else null,
                    reminderDismissed = obj.optBoolean("reminderDismissed", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                database.examDao().insertExam(exam)
            }

            val journalArray = rootJson.optJSONArray("journal_entries") ?: JSONArray()
            for (i in 0 until journalArray.length()) {
                val obj = journalArray.getJSONObject(i)
                val photoFileName = if (obj.has("photoFileName") && !obj.isNull("photoFileName")) obj.getString("photoFileName") else null
                val photoPath = photoFileName?.let { File(imageDir, it).absolutePath }

                val journal = JournalEntity(
                    id = obj.getString("id"),
                    petId = obj.getString("petId"),
                    title = obj.getString("title"),
                    description = if (obj.has("description") && !obj.isNull("description")) obj.getString("description") else null,
                    category = obj.getString("category"),
                    date = obj.getString("date"),
                    photoUrl = photoPath,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                database.journalDao().insertJournalEntry(journal)
            }
        }
    }
}
