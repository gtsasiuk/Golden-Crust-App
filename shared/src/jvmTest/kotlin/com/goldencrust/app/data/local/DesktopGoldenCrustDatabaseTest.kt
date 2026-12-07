package com.goldencrust.app.data.local

import androidx.room3.Room

class DesktopGoldenCrustDatabaseTest : GoldenCrustDatabaseTest() {
    override fun createDatabase(): GoldenCrustDatabase =
        getRoomDatabase(Room.inMemoryDatabaseBuilder<GoldenCrustDatabase>())
}