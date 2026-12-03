package com.goldencrust.app.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<GoldenCrustDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("goldencrust.db")
    return Room.databaseBuilder<GoldenCrustDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}