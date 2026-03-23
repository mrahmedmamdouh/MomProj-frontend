package com.evelolvetech.momproj.features.doctor.dashboard.presentation

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.CheckDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.GetCachedDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.SaveDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.GetDoctorProfileUseCase
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError
import com.evelolvetech.momproj.shared.utils.GreetingUtils
import com.evelolvetech.momproj.shared.utils.LoggingHelper
import kotlinx.datetime.Clock
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import com.evelolvetech.momproj.presentation.common.ErrorMessages
import shared.error.domain.ErrorCode
import com.evelolvetech.momproj.presentation.components.BottomBarItemType
import com.evelolvetech.momproj.presentation.components.BottomBarState

class DoctorDashboardViewModel(
    private val getDoctorProfileUseCase: GetDoctorProfileUseCase,
    private val checkDoctorAuthorizationUseCase: CheckDoctorAuthorizationUseCase,
    private val getCachedAuthorizationUseCase: GetCachedDoctorAuthorizationUseCase,
    private val saveAuthorizationUseCase: SaveDoctorAuthorizationUseCase,
    private val appStateManager: AppStateManager
) : BaseViewModel<DoctorDashboardUiState, DoctorDashboardEffect, DoctorDashboardEvent>(
    initialState = DoctorDashboardUiState()
) {

    companion object {
        private const val TAG = "DoctorDashboardViewModel"
    }

    override fun handleEvent(event: DoctorDashboardEvent) {
        when (event) {
            is DoctorDashboardEvent.LoadProfile -> loadProfile()
            is DoctorDashboardEvent.CheckAuthorizationFromCache -> checkAuthorizationFromCache()
            is DoctorDashboardEvent.RefreshAuthorizationFromBackend -> refreshAuthorizationFromBackend()
            is DoctorDashboardEvent.TabSelected -> {
                val selected = when (event.tab) {
                    DoctorDashboardTab.HOME -> BottomBarItemType.HOME
                    DoctorDashboardTab.SESSIONS -> BottomBarItemType.SESSIONS
                    DoctorDashboardTab.MORE -> BottomBarItemType.MORE
                }
                val items = if (currentState.isAuthorized) {
                    listOf(BottomBarItemType.HOME, BottomBarItemType.SESSIONS, BottomBarItemType.MORE)
                } else {
                    listOf(BottomBarItemType.HOME, BottomBarItemType.MORE)
                }
                val safeSelected = if (!items.contains(selected)) BottomBarItemType.HOME else selected
                updateState(currentState.copy(
                    selectedTab = event.tab,
                    bottomBarState = BottomBarState(items = items, selected = safeSelected)
                ))
            }
            is DoctorDashboardEvent.BottomBarItemSelected -> {
                val mappedTab = when (event.item) {
                    BottomBarItemType.HOME -> DoctorDashboardTab.HOME
                    BottomBarItemType.SESSIONS -> DoctorDashboardTab.SESSIONS
                    BottomBarItemType.MORE -> DoctorDashboardTab.MORE
                    BottomBarItemType.STORE, BottomBarItemType.CART -> DoctorDashboardTab.HOME
                }
                handleEvent(DoctorDashboardEvent.TabSelected(mappedTab))
            }
            is DoctorDashboardEvent.NavigateToProfile -> sendEffect(DoctorDashboardEffect.NavigateToProfile)
            is DoctorDashboardEvent.NavigateToMore -> sendEffect(DoctorDashboardEffect.NavigateToMore)
            is DoctorDashboardEvent.NavigateToSessions -> sendEffect(DoctorDashboardEffect.NavigateToSessions)
            is DoctorDashboardEvent.Logout -> logout()
        }
    }
    
    init {
        handleEvent(DoctorDashboardEvent.CheckAuthorizationFromCache)
    }

    private fun loadProfile() {
        updateState(currentState.copy(isLoading = true, error = null))
        
        launchCoroutine {
            try {
                val profileResult = getDoctorProfileUseCase.execute()
                
                profileResult.fold(
                    onSuccess = { doctor ->
                        val greetingMessage = GreetingUtils.generateGreetingMessage()
                        val userInitials = GreetingUtils.extractUserInitials(doctor?.name ?: "Doctor")
                        val profileImageUrl = doctor?.photoUrl?.let { "${BuildConfig.IMAGE_BASE_URL}/$it" }
                        
                        updateState(currentState.copy(
                            isLoading = false,
                            greetingMessage = greetingMessage,
                            doctorName = doctor?.name ?: "Doctor",
                            email = doctor?.email ?: "doctor@example.com",
                            userInitials = userInitials,
                            profileImageUrl = profileImageUrl
                        ))
                    },
                    onFailure = { error ->
                        val unauthorized = when (error) {
                            is ClientRequestException -> error.response.status == HttpStatusCode.Forbidden || error.response.status == HttpStatusCode.Unauthorized
                            is ServerResponseException -> error.response.status == HttpStatusCode.Forbidden || error.response.status == HttpStatusCode.Unauthorized
                            else -> false
                        }

                        if (unauthorized) {
                            saveAuthorizationUseCase.execute(false)
                            updateState(currentState.copy(
                                isLoading = false,
                                isAuthorized = false,
                                isAuthorizationChecked = true,
                                error = null
                            ))
                        } else {
                            updateState(currentState.copy(isLoading = false))
                            handleApiError(
                                error = error,
                                operationName = "loadProfile",
                                onRetry = { loadProfile() }
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "loadProfile",
                    onRetry = { loadProfile() }
                )
            }
        }
    }

    private fun checkAuthorizationFromCache() {
        launchCoroutine {
            try {
                val authResult = getCachedAuthorizationUseCase.execute()
                authResult.fold(
                    onSuccess = { isAuthorized ->
                        if (isAuthorized == true) {
                            updateState(currentState.copy(
                                isAuthorized = true,
                                isAuthorizationChecked = true
                            ))
                            handleEvent(DoctorDashboardEvent.LoadProfile)
                        } else {
                            refreshAuthorizationFromBackend()
                        }
                    },
                    onFailure = { error ->
                        refreshAuthorizationFromBackend()
                    }
                )
            } catch (e: Exception) {
                LoggingHelper.logException(TAG, "checkAuthorizationFromCache", e)
                refreshAuthorizationFromBackend()
            }
        }
    }

    private fun refreshAuthorizationFromBackend() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            try {
                val authResult = checkDoctorAuthorizationUseCase.execute()
                
                authResult.fold(
                    onSuccess = { domainModel ->
                        saveAuthorizationUseCase.execute(domainModel.isAuthorized)
                        
                        updateState(currentState.copy(
                            isLoading = false,
                            isAuthorized = domainModel.isAuthorized,
                            isAuthorizationChecked = true
                        ))
                        
                        if (domainModel.isAuthorized) {
                            handleEvent(DoctorDashboardEvent.LoadProfile)
                        }
                    },
                    onFailure = { error ->
                        updateState(currentState.copy(
                            isLoading = false,
                            isAuthorized = false,
                            isAuthorizationChecked = true
                        ))
                        handleApiError(
                            error = error,
                            operationName = "checkDoctorAuthorization",
                            onRetry = { refreshAuthorizationFromBackend() }
                        )
                    }
                )
                
            } catch (e: Exception) {
                updateState(currentState.copy(
                    isLoading = false,
                    isAuthorized = false,
                    isAuthorizationChecked = true
                ))
                handleApiError(
                    error = e,
                    operationName = "checkDoctorAuthorization",
                    onRetry = { refreshAuthorizationFromBackend() }
                )
            }
        }
    }

    private fun logout() {
        launchCoroutine {
            appStateManager.logout()
            sendEffect(DoctorDashboardEffect.NavigateToLogin)
        }
    }
}