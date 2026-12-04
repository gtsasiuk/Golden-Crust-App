package com.goldencrust.app.data.local

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun getRoomDatabase(
    builder: RoomDatabase.Builder<GoldenCrustDatabase>,
): GoldenCrustDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .addMigrations(MIGRATION_3_4)
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()