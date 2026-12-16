package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        ContactEntity::class,
        StatusEntity::class,
        CallRecordEntity::class,
        ModerationReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MakeChatDatabase : RoomDatabase() {
    abstract fun makeChatDao(): MakeChatDao

    suspend fun wipeAllData() {
        val dao = makeChatDao()
        dao.deleteAllMessages()
        dao.deleteAllChats()
        dao.deleteAllContacts()
        dao.deleteAllStatuses()
        dao.deleteAllCalls()
        dao.deleteAllReports()
    }

    companion object {
        @Volatile
        private var INSTANCE: MakeChatDatabase? = null

        fun getInstance(context: Context): MakeChatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MakeChatDatabase::class.java,
                    "makechat_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
