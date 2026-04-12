package com.evelolvetech.momproj.di

import android.content.Context
import com.evelolvetech.momproj.shared.auth.data.datasources.AndroidSecureAuthTokenDataSource
import com.evelolvetech.momproj.shared.auth.data.datasources.IAuthTokenDataSource
import com.evelolvetech.momproj.shared.network.HttpLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

fun androidPlatformModule(context: Context) = module {
    single {
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    single<IAuthTokenDataSource> {
        AndroidSecureAuthTokenDataSource(context)
    }

    single<com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences> {
        com.evelolvetech.momproj.shared.preferences.data.AndroidLanguagePreferences(get())
    }

    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = false
        }
    }

    single<HttpClient> {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(get<Json>())
            }
            install(Logging) {
                logger = HttpLogger()
                level = LogLevel.ALL
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 120000
                connectTimeoutMillis = 60000
                socketTimeoutMillis = 120000
            }
        }
    }
}
