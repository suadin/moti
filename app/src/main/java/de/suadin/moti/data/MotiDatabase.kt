package de.suadin.moti.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Preset::class, LogEntry::class, RealWeight::class],
    version = 2,
    exportSchema = false,
)
abstract class MotiDatabase : RoomDatabase() {
    abstract fun presetDao(): PresetDao
    abstract fun logDao(): LogDao
    abstract fun realWeightDao(): RealWeightDao
}

/** Ergänzt Icons, Trinkmengen und den Typ Flüssigkeit. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE presets ADD COLUMN icon TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE presets ADD COLUMN volumeMl INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE log_entries ADD COLUMN volumeMl INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE log_entries ADD COLUMN icon TEXT NOT NULL DEFAULT ''")
    }
}

fun buildDatabase(context: Context): MotiDatabase =
    Room.databaseBuilder(context.applicationContext, MotiDatabase::class.java, "moti.db")
        .addMigrations(MIGRATION_1_2)
        .fallbackToDestructiveMigration()
        .build()
