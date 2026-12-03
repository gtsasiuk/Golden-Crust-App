package com.goldencrust.app.di

import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.getDatabaseBuilder
import com.goldencrust.app.data.local.getRoomDatabase
import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module
import java.io.File

actual val platformModule = module {
    single {
        val context = get<Context>()
        KSafe(
            context = context,
            fileName = "session",
            baseDir = File(context.noBackupFilesDir, "ksafe"),
        )
    }
    single<GoldenCrustDatabase> { getRoomDatabase(getDatabaseBuilder(get())) }
}