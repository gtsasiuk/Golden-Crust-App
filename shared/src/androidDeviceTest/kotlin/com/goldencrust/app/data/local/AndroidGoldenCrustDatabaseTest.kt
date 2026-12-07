package com.goldencrust.app.data.local

import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry

class AndroidGoldenCrustDatabaseTest : GoldenCrustDatabaseTest() {

    override fun createDatabase(): GoldenCrustDatabase {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return getRoomDatabase(Room.inMemoryDatabaseBuilder<GoldenCrustDatabase>(context))
    }
}