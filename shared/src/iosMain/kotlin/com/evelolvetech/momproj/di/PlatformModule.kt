package com.evelolvetech.momproj.di

import com.evelolvetech.momproj.shared.auth.data.datasources.IAuthTokenDataSource
import com.evelolvetech.momproj.shared.auth.data.datasources.IosSecureAuthTokenDataSource
import com.evelolvetech.momproj.shared.network.HttpLogger
import com.evelolvetech.momproj.shared.preferences.data.IosLanguagePreferences
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

val iosPlatformModule = module {

    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
        }
    }

    single<NSUserDefaults> {
        NSUserDefaults.standardUserDefaults
    }

    single<IAuthTokenDataSource> {
        IosSecureAuthTokenDataSource()
    }

    single<ILanguagePreferences> {
        IosLanguagePreferences()
    }

    single<HttpClient> {
        HttpClient(Darwin) {
            install(ContentNegotiation) {
                json(get<Json>())
            }
            install(Logging) {
                logger = HttpLogger()
                level = LogLevel.ALL
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 120_000
                connectTimeoutMillis = 60_000
                socketTimeoutMillis = 120_000
            }
        }
    }
}
