package com.example.studentrecords.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Student::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_records.db"
                ).addCallback(SampleDataCallback)
                    .build().also { INSTANCE = it }
            }
    }
    object SampleDataCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            db.execSQL("INSERT INTO Student (name, yearLevel, course) VALUES ('Juan Dela Cruz', 1, 'BSIT')")
            db.execSQL("INSERT INTO Student (name, yearLevel, course) VALUES ('Maria Santos', 2, 'BSCS')")
            db.execSQL("INSERT INTO Student (name, yearLevel, course) VALUES ('Jose Reyes', 3, 'BSIT')")
            db.execSQL("INSERT INTO Student (name, yearLevel, course) VALUES ('Ana Garcia', 4, 'BSCS')")
            db.execSQL("INSERT INTO Student (name, yearLevel, course) VALUES ('Pedro Lopez', 5, 'BSIS')")
        }
    }
}