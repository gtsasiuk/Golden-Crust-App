package com.goldencrust.app.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module

actual val platformModule = module {
    single { KSafe(get<Context>()) }
}