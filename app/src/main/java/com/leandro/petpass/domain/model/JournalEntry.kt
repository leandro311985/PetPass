package com.leandro.petpass.domain.model

enum class MomentCategory(val label: String, val emoji: String) {
    FIRST_DAY("Primeiro Dia em Casa", "🏠"),
    BIRTHDAY("Aniversário", "🎂"),
    SURGERY("Cirurgia / Saúde", "🏥"),
    GROOMING("Banho & Tosa", "✂️"),
    TRIP("Passeio / Viagem", "🚗"),
    OTHER("Momento Especial", "✨");

    companion object {
        fun fromName(name: String): MomentCategory {
            return entries.firstOrNull { it.name == name } ?: OTHER
        }
    }
}

data class JournalEntry(
    val id: String,
    val petId: String,
    val title: String,
    val description: String?,
    val category: MomentCategory,
    val date: String,
    val photoUrl: String?,
    val createdAt: Long = System.currentTimeMillis()
)
