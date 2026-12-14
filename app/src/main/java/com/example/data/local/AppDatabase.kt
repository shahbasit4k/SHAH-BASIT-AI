package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ProjectEntity::class,
        ProjectVersionEntity::class,
        GeneratedFileEntity::class,
        ChatMessageEntity::class,
        SupportTicketEntity::class,
        PlatformConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun projectDao(): ProjectDao
    abstract fun generatedFileDao(): GeneratedFileDao
    abstract fun chatDao(): ChatDao
    abstract fun supportDao(): SupportDao
    abstract fun platformConfigDao(): PlatformConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shah_basit_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
