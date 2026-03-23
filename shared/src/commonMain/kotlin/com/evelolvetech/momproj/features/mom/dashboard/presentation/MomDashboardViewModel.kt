package com.evelolvetech.momproj.features.mom.dashboard.presentation

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.CheckMomAuthorizationUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.GetCachedMomAuthorizationUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.GetMomProfileUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.SaveMomAuthorizationUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import com.evelolvetech.momproj.shared.utils.GreetingUtils
import com.evelolvetech.momproj.presentation.common.ErrorMessages
import shared.error.domain.ErrorCode
import com.evelolvetech.momproj.presentation.components.BottomBarItemType
import com.evelolvetech.momproj.presentation.components.BottomBarState

class MomDashboardViewModel(
    private val getMomProfileUseCase: GetMomProfileUseCase,
    private val checkMomAuthorizationUseCase: CheckMomAuthorizationUseCase,
    private val getCachedMomAuthorizationUseCase: GetCachedMomAuthorizationUseCase,
    private val saveMomAuthorizationUseCase: SaveMomAuthorizationUseCase,
    private val appStateManager: AppStateManager
) : BaseViewModel<MomDashboardUiState, MomDashboardEffect, MomDashboardEvent>(
    initialState = MomDashboardUiState()
) {

    override fun handleEvent(event: MomDashboardEvent) {
        when (event) {
            is MomDashboardEvent.LoadProfile -> loadMomProfile()
            is MomDashboardEvent.CheckAuthorizationFromCache -> checkAuthorizationFromCache()
            is MomDashboardEvent.RefreshAuthorizationFromBackend -> refreshAuthorizationFromBackend()
            is MomDashboardEvent.TabSelected -> {
                val nextSelected = when (event.tab) {
                    MomDashboardTab.HOME -> BottomBarItemType.HOME
                    MomDashboardTab.SESSIONS -> BottomBarItemType.SESSIONS
                    MomDashboardTab.STORE -> BottomBarItemType.STORE
                    MomDashboardTab.CART -> BottomBarItemType.CART
                    MomDashboardTab.MORE -> BottomBarItemType.MORE
                }
                val items = buildItems(currentState.isAuthorized)
                val safeSelected = if (!items.contains(nextSelected)) BottomBarItemType.HOME else nextSelected
                updateState(currentState.copy(
                    selectedTab = event.tab,
                    bottomBarState = BottomBarState(items = items, selected = safeSelected)
                ))
            }
            is MomDashboardEvent.BottomBarItemSelected -> {
                val mappedTab = when (event.item) {
                    BottomBarItemType.HOME -> MomDashboardTab.HOME
                    BottomBarItemType.SESSIONS -> MomDashboardTab.SESSIONS
                    BottomBarItemType.STORE -> MomDashboardTab.STORE
                    BottomBarItemType.CART -> MomDashboardTab.CART
                    BottomBarItemType.MORE -> MomDashboardTab.MORE
                }
                handleEvent(MomDashboardEvent.TabSelected(mappedTab))
            }
            is MomDashboardEvent.NavigateToProfile -> sendEffect(MomDashboardEffect.NavigateToProfile)
            is MomDashboardEvent.NavigateToMore -> sendEffect(MomDashboardEffect.NavigateToMore)
            is MomDashboardEvent.NavigateToStore -> sendEffect(MomDashboardEffect.NavigateToStore)
            is MomDashboardEvent.NavigateToCart -> sendEffect(MomDashboardEffect.NavigateToCart)
            is MomDashboardEvent.NavigateToSessions -> sendEffect(MomDashboardEffect.NavigateToSessions)
            is MomDashboardEvent.Logout -> logout()
        }
    }

    private fun buildItems(isAuthorized: Boolean): List<BottomBarItemType> {
        return if (isAuthorized) listOf(
            BottomBarItemType.HOME,
            BottomBarItemType.SESSIONS,
            BottomBarItemType.STORE,
            BottomBarItemType.CART,
            BottomBarItemType.MORE
        ) else listOf(
            BottomBarItemType.HOME,
            BottomBarItemType.SESSIONS,
            BottomBarItemType.MORE
        )
    }

    private fun loadMomProfile() {
        updateState(currentState.copy(isLoading = true, error = null))
        
        launchCoroutine {
            try {
                val profileResult = getMomProfileUseCase.execute()
                
                profileResult.fold(
                    onSuccess = { mom ->
                        val greetingMessage = GreetingUtils.generateGreetingMessage()
                        val userInitials = GreetingUtils.extractUserInitials(mom?.fullName ?: "Mom")
                        val profileImageUrl = mom?.photoUrl?.let { "${BuildConfig.IMAGE_BASE_URL}/$it" }
                        
                        val items = buildItems(currentState.isAuthorized)
                        updateState(currentState.copy(
                            isLoading = false,
                            fullName = mom?.fullName ?: "Mom",
                            email = mom?.email ?: "user@example.com",
                            greetingMessage = greetingMessage,
                            userInitials = userInitials,
                            profileImageUrl = profileImageUrl,
                            bottomBarState = currentState.bottomBarState.copy(items = items)
                        ))

                        handleEvent(MomDashboardEvent.CheckAuthorizationFromCache)
                    },
                    onFailure = { error ->
                        updateState(currentState.copy(isLoading = false))
                        handleApiError(
                            error = error,
                            operationName = "loadProfile",
                            onRetry = { loadMomProfile() }
                        )
                    }
                )
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "loadProfile",
                    onRetry = { loadMomProfile() }
                )
            }
        }
    }

    private fun checkAuthorizationFromCache() {
        launchCoroutine {
            try {
                val cachedAuthResult = getCachedMomAuthorizationUseCase.execute()
                
                cachedAuthResult.fold(
                    onSuccess = { cachedAuth ->
                        if (cachedAuth == true) {
                            val items = buildItems(cachedAuth)
                            val selected = if (!items.contains(currentState.bottomBarState.selected)) BottomBarItemType.HOME else currentState.bottomBarState.selected
                            updateState(currentState.copy(
                                isAuthorized = cachedAuth,
                                isAuthorizationChecked = true,
                                bottomBarState = BottomBarState(items = items, selected = selected)
                            ))
                        } else {
                            refreshAuthorizationFromBackend()
                        }
                    },
                    onFailure = {
                        refreshAuthorizationFromBackend()
                    }
                )
            } catch (e: Exception) {
                refreshAuthorizationFromBackend()
            }
        }
    }

    private fun refreshAuthorizationFromBackend() {
        launchCoroutine {
            try {
                val authResult = checkMomAuthorizationUseCase.execute()
                
                authResult.fold(
                    onSuccess = { authResponse ->
                        saveMomAuthorizationUseCase.execute(authResponse.isAuthorized)
                        val items = buildItems(authResponse.isAuthorized)
                        val selected = if (!items.contains(currentState.bottomBarState.selected)) BottomBarItemType.HOME else currentState.bottomBarState.selected
                        updateState(currentState.copy(
                            isAuthorized = authResponse.isAuthorized,
                            isAuthorizationChecked = true,
                            bottomBarState = BottomBarState(items = items, selected = selected)
                        ))
                    },
                    onFailure = { error ->
                        updateState(currentState.copy(isAuthorizationChecked = true))
                        handleApiError(
                            error = error,
                            operationName = "checkMomAuthorization",
                            onRetry = { refreshAuthorizationFromBackend() }
                        )
                    }
                )
            } catch (e: Exception) {
                updateState(currentState.copy(isAuthorizationChecked = true))
                handleApiError(
                    error = e,
                    operationName = "checkMomAuthorization",
                    onRetry = { refreshAuthorizationFromBackend() }
                )
            }
        }
    }

    private fun logout() {
        launchCoroutine {
            appStateManager.logout()
            sendEffect(MomDashboardEffect.NavigateToLogin)
        }
    }
}