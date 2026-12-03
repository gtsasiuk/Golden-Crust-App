package com.goldencrust.app.di

import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.getDatabaseBuilder
import com.goldencrust.app.data.local.getRoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module

actual val platformModule = module {
    single { KSafe() }
    single<GoldenCrustDatabase> { getRoomDatabase(getDatabaseBuilder()) }
}