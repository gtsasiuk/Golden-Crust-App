package com.goldencrust.app.data.favorites

import androidx.room3.Room
import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.getRoomDatabase

class DesktopFavoriteRepositoryTest : FavoriteRepositoryTest() {

    override fun createDatabase(): GoldenCrustDatabase =
        getRoomDatabase(Room.inMemoryDatabaseBuilder<GoldenCrustDatabase>())
}