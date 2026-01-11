package com.example.bacanow.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Book::class, User::class], version = 2, exportSchema = false) // VERSI NAIK & TAMBAHKAN USER
public abstract class AppDatabase : RoomDatabase() {

   abstract fun bookDao(): BookDao
   abstract fun userDao(): UserDao // TAMBAHKAN FUNGSI INI

   companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bacanow_database"
                )
                .fallbackToDestructiveMigration() // Hapus & buat ulang DB jika versi berubah
                .build()
                INSTANCE = instance
                instance
            }
        }
   }
}