package com.sdu.izdesdu.di

import android.content.Context
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sdu.izdesdu.data.local.WeatherSyncDataStore
import com.sdu.izdesdu.data.repository.WeatherSyncRepositoryImpl
import com.sdu.izdesdu.data.work.WeatherNotificationHelper
import com.sdu.izdesdu.data.work.WeatherNotifier
import com.sdu.izdesdu.data.work.WeatherSyncWorker
import com.sdu.izdesdu.data.work.WorkManagerWeatherSyncScheduler
import com.sdu.izdesdu.domain.repository.WeatherRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncSnapshotUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncStateUseCase
import com.sdu.izdesdu.domain.usecase.SetWeatherAutoSyncUseCase
import com.sdu.izdesdu.domain.usecase.TriggerImmediateWeatherSyncUseCase
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

val workModule = module {
    single { WeatherSyncDataStore(androidContext()) }
    single<WeatherSyncRepository> { WeatherSyncRepositoryImpl(get()) }
    single<WeatherNotifier> { WeatherNotificationHelper(androidContext()) }
    single { WorkManager.getInstance(androidContext()) }
    single<WeatherSyncScheduler> { WorkManagerWeatherSyncScheduler(get()) }

    single { ObserveWeatherSyncSnapshotUseCase(get()) }
    single { ObserveWeatherSyncStateUseCase(get()) }
    single { SetWeatherAutoSyncUseCase(get(), get()) }
    single { TriggerImmediateWeatherSyncUseCase(get()) }

    workerOf<
        WeatherSyncWorker,
        Context,
        WorkerParameters,
        WeatherRepository,
        WeatherSyncRepository,
        WeatherNotifier
    >(::WeatherSyncWorker)
}
