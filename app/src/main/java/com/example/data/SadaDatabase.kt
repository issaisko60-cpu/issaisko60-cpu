package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        PostEntity::class,
        CommentEntity::class,
        StoryEntity::class,
        NotificationEntity::class,
        PreferenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SadaDatabase : RoomDatabase() {
    abstract fun dao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: SadaDatabase? = null

        fun getDatabase(context: Context): SadaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SadaDatabase::class.java,
                    "sada_zumunta_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
