package com.example.servd.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StaffEntity::class], version = 1, exportSchema = false)
abstract class ServdDatabase : RoomDatabase() {
    abstract fun staffDao(): StaffDao

    companion object {
        @Volatile private var instance: ServdDatabase? = null

        fun getInstance(context: Context): ServdDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ServdDatabase::class.java,
                    "servd.db"
                ).build().also { instance = it }
            }
    }
}
