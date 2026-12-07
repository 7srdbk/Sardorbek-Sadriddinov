package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [VerificationEntity::class], version = 1, exportSchema = false)
abstract class FactCheckDatabase : RoomDatabase() {
    abstract fun verificationDao(): VerificationDao

    companion object {
        @Volatile
        private var INSTANCE: FactCheckDatabase? = null

        fun getInstance(context: Context): FactCheckDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FactCheckDatabase::class.java,
                    "fact_check_history.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
