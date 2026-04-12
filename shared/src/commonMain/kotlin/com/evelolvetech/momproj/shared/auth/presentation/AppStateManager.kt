package com.evelolvetech.momproj.shared.auth.presentation

import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.domain.usecases.AuthSession
import com.evelolvetech.momproj.shared.auth.domain.usecases.GetAuthSessionUseCase
import com.evelolvetech.momproj.shared.auth.domain.usecases.SaveAuthSessionUseCase
import com.evelolvetech.momproj.shared.cache.domain.usecases.ClearAllAppDataUseCase
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppStateManager(
    private val getAuthSessionUseCase: GetAuthSessionUseCase,
    private val saveAuthSessionUseCase: SaveAuthSessionUseCase,
    private val clearAllAppDataUseCase: ClearAllAppDataUseCase,
    private val httpClientProvider: AuthenticatedHttpClientProvider
) {

    private val _appState = MutableStateFlow<AppState>(AppState.Loading)
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    init {
        httpClientProvider.registerLogoutHook {
            _appState.value = AppState.Unauthenticated
        }
    }

    suspend fun checkAuthenticationState(): AppState {
        try {
            _appState.value = AppState.Loading

            val authSession = getAuthSessionUseCase.execute().getOrNull()

            return if (authSession != null) {
                when (authSession.userType) {
                    UserType.MOM -> {
                        _appState.value = AppState.AuthenticatedMom(authSession)
                        AppState.AuthenticatedMom(authSession)
                    }
                    UserType.DOCTOR -> {
                        _appState.value = AppState.AuthenticatedDoctor(authSession)
                        AppState.AuthenticatedDoctor(authSession)
                    }
                }
            } else {
                _appState.value = AppState.Unauthenticated
                AppState.Unauthenticated
            }
        } catch (e: Exception) {
            _appState.value = AppState.Unauthenticated
            return AppState.Unauthenticated
        }
    }

    suspend fun saveAuthSession(token: String, userType: UserType, userId: String, refreshToken: String = "") {
        try {
            clearAllAppDataUseCase.execute().getOrThrow()
            httpClientProvider.refreshClient()
            saveAuthSessionUseCase.execute(token, userType, userId, refreshToken).getOrThrow()
            val authSession = AuthSession(token, userType, userId)

            when (userType) {
                UserType.MOM -> _appState.value = AppState.AuthenticatedMom(authSession)
                UserType.DOCTOR -> _appState.value = AppState.AuthenticatedDoctor(authSession)
            }
        } catch (e: Exception) {
            _appState.value = AppState.Unauthenticated
        }
    }

    suspend fun logout() {
        try {
            clearAllAppDataUseCase.execute().getOrThrow()
            httpClientProvider.refreshClient()
            _appState.value = AppState.Unauthenticated
        } catch (e: Exception) {
            _appState.value = AppState.Unauthenticated
        }
    }
}

sealed class AppState {
    object Loading : AppState()
    object Unauthenticated : AppState()
    data class AuthenticatedMom(val authSession: AuthSession) : AppState()
    data class AuthenticatedDoctor(val authSession: AuthSession) : AppState()
}
