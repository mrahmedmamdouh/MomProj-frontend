package com.evelolvetech.momproj.features.doctor.sessions.presentation

import com.evelolvetech.momproj.features.doctor.sessions.domain.models.*
import com.evelolvetech.momproj.features.doctor.sessions.domain.repositories.IDoctorSessionRepository
import com.evelolvetech.momproj.presentation.base.*
import kotlinx.datetime.Clock

data class DoctorSessionsUiState(
    val isLoading: Boolean = false,
    val mySessions: List<DoctorSessionDomainModel> = emptyList(),
    val selectedSession: DoctorSessionDomainModel? = null,
    val sessionBookings: List<DoctorBookingDomainModel> = emptyList(),
    val attendanceMap: Map<String, Boolean> = emptyMap(),
    val showCreateForm: Boolean = false,
    val createTitle: String = "",
    val createDescription: String = "",
    val createSessionType: String = "ONLINE_VIDEO",
    val createMaxCapacity: Int = 7,
    val createDurationMinutes: Int = 60,
    val createMeetingUrl: String = "",
    val createVenueName: String = "",
    val createVenueAddress: String = "",
    val createVenueCity: String = "",
    val createVenueType: String = "CAFE",
    val createVenueNotes: String = "",
    val createScheduledAt: Long = Clock.System.now().toEpochMilliseconds() + 7 * 24 * 60 * 60 * 1000L,
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

sealed class DoctorSessionsEvent : Event() {
    data object LoadMySessions : DoctorSessionsEvent()
    data class SelectSession(val session: DoctorSessionDomainModel) : DoctorSessionsEvent()
    data object ClearSelectedSession : DoctorSessionsEvent()
    data class LoadBookings(val sessionId: String) : DoctorSessionsEvent()
    data class ToggleAttendance(val bookingId: String, val attended: Boolean) : DoctorSessionsEvent()
    data class CompleteSession(val sessionId: String) : DoctorSessionsEvent()
    data class CancelSession(val sessionId: String) : DoctorSessionsEvent()
    data object ShowCreateForm : DoctorSessionsEvent()
    data object HideCreateForm : DoctorSessionsEvent()
    data class UpdateCreateTitle(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateDescription(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateSessionType(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateMaxCapacity(val value: Int) : DoctorSessionsEvent()
    data class UpdateCreateDuration(val value: Int) : DoctorSessionsEvent()
    data class UpdateCreateMeetingUrl(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateVenueName(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateVenueAddress(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateVenueCity(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateVenueType(val value: String) : DoctorSessionsEvent()
    data class UpdateCreateVenueNotes(val value: String) : DoctorSessionsEvent()
    data object SubmitCreateSession : DoctorSessionsEvent()
    data object DismissSnackbar : DoctorSessionsEvent()
}

sealed class DoctorSessionsEffect : Effect() {
    data class SessionCreated(val title: String) : DoctorSessionsEffect()
    data class SessionCompleted(val title: String) : DoctorSessionsEffect()
    data class SessionCancelled(val title: String) : DoctorSessionsEffect()
}

class DoctorSessionsViewModel(
    private val repository: IDoctorSessionRepository
) : BaseViewModel<DoctorSessionsUiState, DoctorSessionsEffect, DoctorSessionsEvent>(
    initialState = DoctorSessionsUiState()
) {

    override fun handleEvent(event: DoctorSessionsEvent) {
        when (event) {
            is DoctorSessionsEvent.LoadMySessions -> loadMySessions()
            is DoctorSessionsEvent.SelectSession -> {
                updateState(currentState.copy(selectedSession = event.session, attendanceMap = emptyMap()))
                loadBookings(event.session.id)
            }
            is DoctorSessionsEvent.ClearSelectedSession -> updateState(currentState.copy(selectedSession = null, sessionBookings = emptyList()))
            is DoctorSessionsEvent.LoadBookings -> loadBookings(event.sessionId)
            is DoctorSessionsEvent.ToggleAttendance -> {
                val updated = currentState.attendanceMap.toMutableMap()
                updated[event.bookingId] = event.attended
                updateState(currentState.copy(attendanceMap = updated))
            }
            is DoctorSessionsEvent.CompleteSession -> completeSession(event.sessionId)
            is DoctorSessionsEvent.CancelSession -> cancelSession(event.sessionId)
            is DoctorSessionsEvent.ShowCreateForm -> updateState(currentState.copy(showCreateForm = true))
            is DoctorSessionsEvent.HideCreateForm -> updateState(currentState.copy(showCreateForm = false))
            is DoctorSessionsEvent.UpdateCreateTitle -> updateState(currentState.copy(createTitle = event.value))
            is DoctorSessionsEvent.UpdateCreateDescription -> updateState(currentState.copy(createDescription = event.value))
            is DoctorSessionsEvent.UpdateCreateSessionType -> updateState(currentState.copy(createSessionType = event.value))
            is DoctorSessionsEvent.UpdateCreateMaxCapacity -> updateState(currentState.copy(createMaxCapacity = event.value.coerceIn(2, 7)))
            is DoctorSessionsEvent.UpdateCreateDuration -> updateState(currentState.copy(createDurationMinutes = event.value))
            is DoctorSessionsEvent.UpdateCreateMeetingUrl -> updateState(currentState.copy(createMeetingUrl = event.value))
            is DoctorSessionsEvent.UpdateCreateVenueName -> updateState(currentState.copy(createVenueName = event.value))
            is DoctorSessionsEvent.UpdateCreateVenueAddress -> updateState(currentState.copy(createVenueAddress = event.value))
            is DoctorSessionsEvent.UpdateCreateVenueCity -> updateState(currentState.copy(createVenueCity = event.value))
            is DoctorSessionsEvent.UpdateCreateVenueType -> updateState(currentState.copy(createVenueType = event.value))
            is DoctorSessionsEvent.UpdateCreateVenueNotes -> updateState(currentState.copy(createVenueNotes = event.value))
            is DoctorSessionsEvent.SubmitCreateSession -> submitCreateSession()
            is DoctorSessionsEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
        }
    }

    private fun loadMySessions() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            repository.getMySessions()
                .onSuccess { sessions -> updateState(currentState.copy(isLoading = false, mySessions = sessions)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun loadBookings(sessionId: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            repository.getSessionBookings(sessionId)
                .onSuccess { bookings ->
                    val defaultAttendance = bookings.filter { it.status == "CONFIRMED" }
                        .associate { it.id to true }
                    updateState(currentState.copy(
                        isLoading = false, sessionBookings = bookings,
                        attendanceMap = defaultAttendance
                    ))
                }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun submitCreateSession() {
        val state = currentState
        if (state.createTitle.isBlank() || state.createDescription.isBlank()) {
            updateState(currentState.copy(snackbarMessage = "Title and description are required"))
            return
        }
        if (state.createSessionType == "ONLINE_VIDEO" && state.createMeetingUrl.isBlank()) {
            updateState(currentState.copy(snackbarMessage = "Meeting URL is required for online sessions"))
            return
        }
        if (state.createSessionType == "PHYSICAL_MEETING" && (state.createVenueName.isBlank() || state.createVenueCity.isBlank())) {
            updateState(currentState.copy(snackbarMessage = "Venue name and city are required for physical sessions"))
            return
        }

        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            repository.createSession(
                title = state.createTitle, description = state.createDescription,
                sessionType = state.createSessionType, maxCapacity = state.createMaxCapacity,
                scheduledAt = state.createScheduledAt, durationMinutes = state.createDurationMinutes,
                meetingUrl = state.createMeetingUrl.ifBlank { null },
                venueName = state.createVenueName.ifBlank { null },
                venueAddress = state.createVenueAddress.ifBlank { null },
                venueCity = state.createVenueCity.ifBlank { null },
                venueType = state.createVenueType,
                venueNotes = state.createVenueNotes.ifBlank { null },
                targetInterests = emptyList(), targetPregnancyStages = emptyList(),
                language = "ar"
            ).onSuccess { session ->
                updateState(currentState.copy(
                    isLoading = false, showCreateForm = false,
                    snackbarMessage = "Session \"${session.title}\" created!",
                    createTitle = "", createDescription = "", createMeetingUrl = "",
                    createVenueName = "", createVenueAddress = "", createVenueCity = ""
                ))
                sendEffect(DoctorSessionsEffect.SessionCreated(session.title))
                loadMySessions()
            }.onFailure { error ->
                updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
            }
        }
    }

    private fun completeSession(sessionId: String) {
        val records = currentState.attendanceMap.map { (bookingId, attended) ->
            AttendanceEntry(bookingId = bookingId, momName = "", attended = attended)
        }
        if (records.isEmpty()) {
            updateState(currentState.copy(snackbarMessage = "No bookings to mark attendance for"))
            return
        }

        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            repository.completeSession(sessionId, records)
                .onSuccess {
                    val title = currentState.selectedSession?.title ?: ""
                    updateState(currentState.copy(
                        isLoading = false, selectedSession = null, sessionBookings = emptyList(),
                        snackbarMessage = "Session completed! Attendance recorded."
                    ))
                    sendEffect(DoctorSessionsEffect.SessionCompleted(title))
                    loadMySessions()
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }

    private fun cancelSession(sessionId: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            repository.cancelSession(sessionId)
                .onSuccess {
                    updateState(currentState.copy(
                        isLoading = false, selectedSession = null,
                        snackbarMessage = "Session cancelled"
                    ))
                    sendEffect(DoctorSessionsEffect.SessionCancelled(""))
                    loadMySessions()
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }
}
