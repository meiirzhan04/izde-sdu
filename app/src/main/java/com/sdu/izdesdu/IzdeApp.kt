package com.sdu.izdesdu

import android.app.Application
import androidx.work.Configuration
import com.sdu.izdesdu.di.appModule
import com.sdu.izdesdu.di.networkModule
import com.sdu.izdesdu.di.settingsModule
import com.sdu.izdesdu.di.weatherModule
import com.sdu.izdesdu.di.workModule
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class IzdeApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(KoinWorkerFactory())
            .build()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@IzdeApp)
            workManagerFactory()
            modules(appModule, networkModule, weatherModule, settingsModule, workModule)
        }
    }
}
