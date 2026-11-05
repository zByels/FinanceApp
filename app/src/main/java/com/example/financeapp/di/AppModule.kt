package com.example.financeapp.di

import com.example.financeapp.BuildConfig
import com.example.financeapp.data.datastore.UserPreferencesRepository
import com.example.financeapp.data.remote.api.FinanceApi
import com.example.financeapp.data.repository.FinanceRepository
import com.example.financeapp.ui.screens.auth.AuthViewModel
import com.example.financeapp.ui.screens.catalog.FinanceViewModel
import com.example.financeapp.ui.screens.settings.SettingsViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    single {
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
    }
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single<FinanceApi> { get<Retrofit>().create(FinanceApi::class.java) }
    single { FinanceRepository(get()) }
    single { UserPreferencesRepository(get()) }

    viewModel { AuthViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { (userId: Long) -> FinanceViewModel(get(), userId) }
}
