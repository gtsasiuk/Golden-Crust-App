package com.goldencrust.app.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<GoldenCrustDatabase> {
    val dir = File(System.getProperty("user.home"), ".goldencrust").apply { mkdirs() }
    val dbFile = File(dir, "goldencrust.db")
    return Room.databaseBuilder<GoldenCrustDatabase>(name = dbFile.absolutePath)
}