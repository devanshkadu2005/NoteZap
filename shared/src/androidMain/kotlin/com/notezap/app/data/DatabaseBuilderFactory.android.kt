package com.notezap.app.data

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

actual class DatabaseBuilderFactory(private val context: Context) {
    actual fun create(): RoomDatabase.Builder<AppDatabase> {
        val dbFile = context.applicationContext.getDatabasePath("notezap.db")
        return Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, dbFile.absolutePath)
    }
}
