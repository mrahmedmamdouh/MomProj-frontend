package com.evelolvetech.momproj.presentation.contracts

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class HomeUiState(
    val userName: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val quickActions: List<QuickAction> = emptyList(),
    val recentActivities: List<String> = emptyList()
) : UiState()

sealed class HomeEffect : Effect() {
    data object NavigateToRegistration : HomeEffect()
    data object NavigateToProfile : HomeEffect()
    data object NavigateToSettings : HomeEffect()
    data object NavigateToLogin : HomeEffect()
    data class ShowToast(val message: String) : HomeEffect()
}

sealed class HomeEvent : Event() {
    data object LoadData : HomeEvent()
    data object RefreshData : HomeEvent()
    data object NavigateToRegistration : HomeEvent()
    data object NavigateToProfile : HomeEvent()
    data object NavigateToSettings : HomeEvent()
    data object Logout : HomeEvent()
    data class QuickActionClicked(val action: QuickAction) : HomeEvent()
    data object ClearError : HomeEvent()
}

data class QuickAction(
    val id: String,
    val title: String,
    val icon: String,
    val action: String
)
