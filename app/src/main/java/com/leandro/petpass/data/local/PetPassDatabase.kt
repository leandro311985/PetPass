package com.leandro.petpass.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.leandro.petpass.data.local.dao.PetDao
import com.leandro.petpass.data.local.dao.ExamDao
import com.leandro.petpass.data.local.dao.VaccineDao
import com.leandro.petpass.data.local.dao.WeightDao
import com.leandro.petpass.data.local.dao.JournalDao
import com.leandro.petpass.data.local.entity.ExamEntity
import com.leandro.petpass.data.local.entity.PetEntity
import com.leandro.petpass.data.local.entity.VaccineEntity
import com.leandro.petpass.data.local.entity.WeightEntity
import com.leandro.petpass.data.local.entity.JournalEntity

@Database(
    entities = [PetEntity::class, VaccineEntity::class, WeightEntity::class, ExamEntity::class, JournalEntity::class],
    version = 9,
    exportSchema = false
)
abstract class PetPassDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
    abstract fun examDao(): ExamDao
    abstract fun vaccineDao(): VaccineDao
    abstract fun weightDao(): WeightDao
    abstract fun journalDao(): JournalDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS vaccines (
                        id TEXT NOT NULL PRIMARY KEY,
                        petId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        administeredAt TEXT NOT NULL,
                        nextDueDate TEXT,
                        veterinarian TEXT,
                        notes TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(petId) REFERENCES pets(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_vaccines_petId ON vaccines(petId)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS weights (
                        id TEXT NOT NULL PRIMARY KEY,
                        petId TEXT NOT NULL,
                        weightKg REAL NOT NULL,
                        measuredAt TEXT NOT NULL,
                        veterinarian TEXT,
                        notes TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(petId) REFERENCES pets(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_weights_petId ON weights(petId)")
            }

        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS exams (
                        id TEXT NOT NULL PRIMARY KEY,
                        petId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        performedAt TEXT NOT NULL,
                        veterinarian TEXT,
                        result TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(petId) REFERENCES pets(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_exams_petId ON exams(petId)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pets ADD COLUMN rga TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exams ADD COLUMN nextDueDate TEXT")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE exams ADD COLUMN reminderDismissed INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS journal_entries (
                        id TEXT NOT NULL PRIMARY KEY,
                        petId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT,
                        category TEXT NOT NULL,
                        date TEXT NOT NULL,
                        photoUrl TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(petId) REFERENCES pets(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_petId ON journal_entries(petId)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pets ADD COLUMN bloodType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE pets ADD COLUMN medicalNotes TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
