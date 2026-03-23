package com.evelolvetech.momproj.features.mom.sessions.presentation

import com.evelolvetech.momproj.features.mom.sessions.domain.usecases.*
import com.evelolvetech.momproj.presentation.base.BaseViewModel

class SessionsViewModel(
    private val getUpcomingSessionsUseCase: GetUpcomingSessionsUseCase,
    private val searchSessionsUseCase: SearchSessionsUseCase,
    private val bookSessionUseCase: BookSessionUseCase,
    private val cancelBookingUseCase: CancelBookingUseCase,
    private val getMyBookingsUseCase: GetMyBookingsUseCase,
    private val getSessionSummaryUseCase: GetSessionSummaryUseCase,
    private val submitSessionFeedbackUseCase: SubmitSessionFeedbackUseCase
) : BaseViewModel<SessionsUiState, SessionsEffect, SessionsEvent>(
    initialState = SessionsUiState()
) {

    override fun handleEvent(event: SessionsEvent) {
        when (event) {
            is SessionsEvent.LoadSessions -> loadSessions()
            is SessionsEvent.LoadMyBookings -> loadMyBookings()
            is SessionsEvent.LoadSummary -> loadSummary()
            is SessionsEvent.SearchSessions -> searchSessions(event.query)
            is SessionsEvent.SelectSession -> updateState(currentState.copy(selectedSession = event.session))
            is SessionsEvent.BookSession -> bookSession(event.sessionId)
            is SessionsEvent.CancelBooking -> cancelBooking(event.bookingId)
            is SessionsEvent.SubmitFeedback -> submitFeedback(event.bookingId, event.rating, event.comment)
            is SessionsEvent.TabSelected -> {
                updateState(currentState.copy(selectedTab = event.tab))
                when (event.tab) {
                    SessionTab.BROWSE -> loadSessions()
                    SessionTab.MY_BOOKINGS -> loadMyBookings()
                    SessionTab.SUMMARY -> loadSummary()
                }
            }
            is SessionsEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
            is SessionsEvent.ClearSelectedSession -> updateState(currentState.copy(selectedSession = null))
        }
    }

    private fun loadSessions() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            getUpcomingSessionsUseCase.execute()
                .onSuccess { sessions ->
                    updateState(currentState.copy(isLoading = false, sessions = sessions))
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun searchSessions(query: String) {
        updateState(currentState.copy(isLoading = true, searchQuery = query))
        launchCoroutine {
            searchSessionsUseCase.execute(query)
                .onSuccess { sessions ->
                    updateState(currentState.copy(isLoading = false, sessions = sessions))
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun bookSession(sessionId: String) {
        updateState(currentState.copy(bookingInProgress = true))
        launchCoroutine {
            bookSessionUseCase.execute(sessionId)
                .onSuccess { booking ->
                    updateState(currentState.copy(
                        bookingInProgress = false,
                        snackbarMessage = "Session booked successfully!",
                        selectedSession = null
                    ))
                    sendEffect(SessionsEffect.ShowBookingSuccess(sessionId))
                    loadSessions()
                    loadSummary()
                }
                .onFailure { error ->
                    updateState(currentState.copy(
                        bookingInProgress = false,
                        snackbarMessage = error.message ?: "Booking failed"
                    ))
                }
        }
    }

    private fun cancelBooking(bookingId: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            cancelBookingUseCase.execute(bookingId)
                .onSuccess {
                    updateState(currentState.copy(
                        isLoading = false,
                        snackbarMessage = "Booking cancelled"
                    ))
                    sendEffect(SessionsEffect.ShowCancelSuccess("Booking cancelled"))
                    loadMyBookings()
                    loadSummary()
                }
                .onFailure { error ->
                    updateState(currentState.copy(
                        isLoading = false,
                        snackbarMessage = error.message ?: "Cancel failed"
                    ))
                }
        }
    }

    private fun loadMyBookings() {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            getMyBookingsUseCase.execute()
                .onSuccess { bookings ->
                    updateState(currentState.copy(isLoading = false, myBookings = bookings))
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun loadSummary() {
        launchCoroutine {
            getSessionSummaryUseCase.execute()
                .onSuccess { summary ->
                    updateState(currentState.copy(summary = summary))
                }
                .onFailure { }
        }
    }

    private fun submitFeedback(bookingId: String, rating: Int, comment: String) {
        launchCoroutine {
            submitSessionFeedbackUseCase.execute(bookingId, rating, comment)
                .onSuccess {
                    updateState(currentState.copy(snackbarMessage = "Thank you for your feedback!"))
                    sendEffect(SessionsEffect.ShowFeedbackSuccess("Feedback submitted"))
                    loadMyBookings()
                }
                .onFailure { error ->
                    updateState(currentState.copy(snackbarMessage = error.message ?: "Feedback failed"))
                }
        }
    }
}
