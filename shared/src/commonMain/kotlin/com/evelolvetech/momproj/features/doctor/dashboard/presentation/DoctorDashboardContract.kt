package com.evelolvetech.momproj.features.doctor.dashboard.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState
import com.evelolvetech.momproj.presentation.components.BottomBarItemType
import com.evelolvetech.momproj.presentation.components.BottomBarState
import com.evelolvetech.momproj.shared.design.text.DeferredText
import shared.localization.LocalizedString

enum class DoctorDashboardTab {
    HOME,
    SESSIONS,
    MORE
}

data class DoctorDashboardUiState(
    val isLoading: Boolean = false,
    val doctorName: String = "",
    val email: String = "",
    val profileImageUrl: String? = null,
    val isAuthorized: Boolean = false,
    val isAuthorizationChecked: Boolean = false,
    val greetingMessage: DeferredText = DeferredText.resource(LocalizedString.HOME_GOOD_MORNING.key),
    val userInitials: String = "",
    val selectedTab: DoctorDashboardTab = DoctorDashboardTab.HOME,
    val bottomBarState: BottomBarState = BottomBarState(
        items = listOf(BottomBarItemType.HOME, BottomBarItemType.MORE),
        selected = BottomBarItemType.HOME
    ),
    val error: String? = null
) : UiState()

sealed class DoctorDashboardEvent : Event() {
    data object LoadProfile : DoctorDashboardEvent()
    data object CheckAuthorizationFromCache : DoctorDashboardEvent()
    data object RefreshAuthorizationFromBackend : DoctorDashboardEvent()
    data class TabSelected(val tab: DoctorDashboardTab) : DoctorDashboardEvent()
    data class BottomBarItemSelected(val item: BottomBarItemType) : DoctorDashboardEvent()
    data object NavigateToProfile : DoctorDashboardEvent()
    data object NavigateToMore : DoctorDashboardEvent()
    data object NavigateToSessions : DoctorDashboardEvent()
    data object Logout : DoctorDashboardEvent()
}

sealed class DoctorDashboardEffect : Effect() {
    data object NavigateToLogin : DoctorDashboardEffect()
    data object NavigateToProfile : DoctorDashboardEffect()
    data object NavigateToMore : DoctorDashboardEffect()
    data object NavigateToSessions : DoctorDashboardEffect()
}