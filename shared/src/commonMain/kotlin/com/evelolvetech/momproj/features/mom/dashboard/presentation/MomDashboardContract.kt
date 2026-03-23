package com.evelolvetech.momproj.features.mom.dashboard.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState
import com.evelolvetech.momproj.presentation.components.BottomBarItemType
import com.evelolvetech.momproj.presentation.components.BottomBarState
import com.evelolvetech.momproj.shared.design.text.DeferredText
import shared.localization.LocalizedString

enum class MomDashboardTab {
    HOME,
    SESSIONS,
    STORE,
    CART,
    MORE
}

data class MomDashboardUiState(
    val isLoading: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val profileImageUrl: String? = null,
    val isAuthorized: Boolean = false,
    val isAuthorizationChecked: Boolean = false,
    val greetingMessage: DeferredText = DeferredText.resource(LocalizedString.HOME_GOOD_MORNING.key),
    val userInitials: String = "",
    val selectedTab: MomDashboardTab = MomDashboardTab.HOME,
    val bottomBarState: BottomBarState = BottomBarState(
        items = listOf(BottomBarItemType.HOME, BottomBarItemType.MORE),
        selected = BottomBarItemType.HOME
    ),
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

sealed class MomDashboardEvent : Event() {
    data object LoadProfile : MomDashboardEvent()
    data object CheckAuthorizationFromCache : MomDashboardEvent()
    data object RefreshAuthorizationFromBackend : MomDashboardEvent()
    data class TabSelected(val tab: MomDashboardTab) : MomDashboardEvent()
    data class BottomBarItemSelected(val item: BottomBarItemType) : MomDashboardEvent()
    data object NavigateToProfile : MomDashboardEvent()
    data object NavigateToMore : MomDashboardEvent()
    data object NavigateToStore : MomDashboardEvent()
    data object NavigateToCart : MomDashboardEvent()
    data object NavigateToSessions : MomDashboardEvent()
    data object Logout : MomDashboardEvent()
}

sealed class MomDashboardEffect : Effect() {
    data object NavigateToLogin : MomDashboardEffect()
    data object NavigateToProfile : MomDashboardEffect()
    data object NavigateToStore : MomDashboardEffect()
    data object NavigateToCart : MomDashboardEffect()
    data object NavigateToMore : MomDashboardEffect()
    data object NavigateToSessions : MomDashboardEffect()
}