package com.nurquran.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        ReadingProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NurDatabase : RoomDatabase() {
    abstract fun nurDao(): NurDao

    companion object {
        fun build(context: Context): NurDatabase {
            val appContext = context.applicationContext
            val builder = Room.databaseBuilder(
                appContext,
                NurDatabase::class.java,
                "nur_quran.db"
            ).fallbackToDestructiveMigration()

            // Asset içinde hazır veritabanı varsa yükle, yoksa çökmeden devam et
            val hasSeedAsset = runCatching {
                appContext.assets.list("database")?.contains("nur_quran_seed.db") == true
            }.getOrDefault(false)

            if (hasSeedAsset) {
                builder.createFromAsset("database/nur_quran_seed.db")
            }

            return builder.build()
        }
    }
}