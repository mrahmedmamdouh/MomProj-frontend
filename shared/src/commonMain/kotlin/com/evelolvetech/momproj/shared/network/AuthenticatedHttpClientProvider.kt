package com.evelolvetech.momproj.shared.network

import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.shared.utils.LoggingHelper
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpCallValidator
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class AuthenticatedHttpClientProvider(
    private val baseHttpClient: HttpClient,
    private val authRepository: IAuthRepository,
    private val languagePreferences: ILanguagePreferences
) {
    private var cachedAuthenticatedClient: HttpClient? = null
    private val mutex = Mutex()
    private var logoutHook: (suspend () -> Unit)? = null
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun getAuthenticatedClient(): HttpClient {
        return mutex.withLock {
            cachedAuthenticatedClient ?: createAuthenticatedClient().also {
                cachedAuthenticatedClient = it
            }
        }
    }

    suspend fun refreshClient() {
        mutex.withLock {
            cachedAuthenticatedClient?.close()
            cachedAuthenticatedClient = null
        }
    }

    fun registerLogoutHook(hook: suspend () -> Unit) {
        logoutHook = hook
    }

    private fun createAuthenticatedClient(): HttpClient {
        return baseHttpClient.config {
            install(Auth) {
                bearer {
                    loadTokens {
                        val currentToken = authRepository.getAuthToken().getOrNull()
                        val refreshToken = authRepository.getRefreshToken().getOrNull()
                        if (!currentToken.isNullOrBlank()) {
                            BearerTokens(accessToken = currentToken, refreshToken = refreshToken)
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        try {
                            val refreshResult = authRepository.refreshAuthToken()
                            if (refreshResult.isSuccess) {
                                val newToken: BearerTokens? = refreshResult.getOrNull()
                                if (newToken != null) {
                                    refreshClient()
                                    newToken
                                } else {
                                    triggerLogout()
                                    null
                                }
                            } else {
                                triggerLogout()
                                null
                            }
                        } catch (_: Exception) {
                            triggerLogout()
                            null
                        }
                    }
                }
            }
            install(plugin = DefaultRequest) {
                headers.append(
                    name = ACCEPT_LANGUAGE,
                    value = languagePreferences.getLanguageSync().code
                )
            }
            install(HttpCallValidator) {
                validateResponse { response ->
                    if (response.status == HttpStatusCode.Unauthorized) {
                        GlobalScope.launch {
                            triggerLogout()
                        }
                    }
                }

                handleResponseExceptionWithRequest { exception, request ->
                    when (exception) {
                        is ClientRequestException -> {
                            if (exception.response.status == HttpStatusCode.Unauthorized) {
                                GlobalScope.launch {
                                    triggerLogout()
                                }
                            } else {
                                val parsedError = parseErrorResponse(exception)
                                if (parsedError != null) {
                                    throw parsedError
                                }
                            }
                        }

                        is ServerResponseException -> {
                            val parsedError = parseErrorResponse(exception)
                            if (parsedError != null) {
                                throw parsedError
                            } else {
                                val errorMessage = "Server error: ${exception.response.status}"
                                throw ServerResponseException(exception.response, errorMessage)
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun triggerLogout() {
        try {
            authRepository.logout()
            val hook = logoutHook
            hook?.invoke()
        } catch (e: Exception) {
            LoggingHelper.logException("AuthenticatedHttpClientProvider", "triggerLogout", e)
        }
    }

    private suspend fun parseErrorResponse(exception: Exception): ErrorCodeException? {
        return try {
            val response = when (exception) {
                is ClientRequestException -> exception.response
                is ServerResponseException -> exception.response
                else -> return null
            }
            
            val errorBody = response.body<String>()
            val baseResponse = json.decodeFromString<BaseResponse<Any>>(errorBody)
            
            if (!baseResponse.success && baseResponse.errorCode != null) {
                ErrorCodeException(
                    errorCodeString = baseResponse.errorCode,
                    message = baseResponse.message
                )
            } else {
                null
            }
        } catch (e: Exception) {
            LoggingHelper.logError("AuthenticatedHttpClientProvider", "Failed to parse error response: ${e.message}")
            null
        }
    }

    companion object {
        private const val ACCEPT_LANGUAGE = "Accept-Language"
    }
}
