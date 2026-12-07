package com.goldencrust.app.data.favorites

import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.getRoomDatabase

class AndroidFavoriteRepositoryTest : FavoriteRepositoryTest() {

    override fun createDatabase(): GoldenCrustDatabase {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return getRoomDatabase(Room.inMemoryDatabaseBuilder<GoldenCrustDatabase>(context))
    }
}