package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        BookmarkEntity::class,
        HistoryEntity::class,
        ExtensionEntity::class,
        AdRuleEntity::class,
        ProxyProfileEntity::class,
        DictEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VelaDatabase : RoomDatabase() {
    abstract fun velaDao(): VelaDao

    companion object {
        @Volatile
        private var INSTANCE: VelaDatabase? = null

        fun getInstance(context: Context): VelaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VelaDatabase::class.java,
                    "vela_browser.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(db: VelaDatabase) = withContext(Dispatchers.IO) {
            val dao = db.velaDao()
            if (dao.countBookmarks() == 0) {
                dao.insertBookmarks(SeedData.starterBookmarks)
            }
            if (dao.countExtensions() == 0) {
                dao.insertExtensions(SeedData.starterExtensions)
            }
            if (dao.countAdRules() == 0) {
                dao.insertAdRules(SeedData.starterAdRules)
            }
            if (dao.countDictEntries() == 0) {
                dao.insertDictEntries(SeedData.starterDictEntries)
            }
        }
    }
}
