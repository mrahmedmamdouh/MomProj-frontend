package com.evelolvetech.momproj.features.mom.sessions.presentation

import com.evelolvetech.momproj.features.mom.sessions.domain.models.GroupSessionDomainModel
import com.evelolvetech.momproj.features.mom.sessions.domain.models.SessionBookingDomainModel
import com.evelolvetech.momproj.features.mom.sessions.domain.models.SessionSummaryDomainModel
import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class SessionsUiState(
    val isLoading: Boolean = false,
    val sessions: List<GroupSessionDomainModel> = emptyList(),
    val myBookings: List<SessionBookingDomainModel> = emptyList(),
    val summary: SessionSummaryDomainModel? = null,
    val selectedSession: GroupSessionDomainModel? = null,
    val searchQuery: String = "",
    val selectedTab: SessionTab = SessionTab.BROWSE,
    val error: String? = null,
    val snackbarMessage: String? = null,
    val bookingInProgress: Boolean = false
) : UiState()

enum class SessionTab {
    BROWSE,
    MY_BOOKINGS,
    SUMMARY
}

sealed class SessionsEvent : Event() {
    data object LoadSessions : SessionsEvent()
    data object LoadMyBookings : SessionsEvent()
    data object LoadSummary : SessionsEvent()
    data class SearchSessions(val query: String) : SessionsEvent()
    data class SelectSession(val session: GroupSessionDomainModel) : SessionsEvent()
    data class BookSession(val sessionId: String) : SessionsEvent()
    data class CancelBooking(val bookingId: String) : SessionsEvent()
    data class SubmitFeedback(val bookingId: String, val rating: Int, val comment: String) : SessionsEvent()
    data class TabSelected(val tab: SessionTab) : SessionsEvent()
    data object DismissSnackbar : SessionsEvent()
    data object ClearSelectedSession : SessionsEvent()
}

sealed class SessionsEffect : Effect() {
    data class ShowBookingSuccess(val sessionTitle: String) : SessionsEffect()
    data class ShowCancelSuccess(val message: String) : SessionsEffect()
    data class ShowFeedbackSuccess(val message: String) : SessionsEffect()
    data object NavigateBack : SessionsEffect()
}
