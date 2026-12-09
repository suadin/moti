package de.suadin.moti.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Preset::class, LogEntry::class, RealWeight::class],
    version = 1,
    exportSchema = false,
)
abstract class MotiDatabase : RoomDatabase() {
    abstract fun presetDao(): PresetDao
    abstract fun logDao(): LogDao
    abstract fun realWeightDao(): RealWeightDao
}

fun buildDatabase(context: Context): MotiDatabase =
    Room.databaseBuilder(context.applicationContext, MotiDatabase::class.java, "moti.db")
        .fallbackToDestructiveMigration()
        .build()
