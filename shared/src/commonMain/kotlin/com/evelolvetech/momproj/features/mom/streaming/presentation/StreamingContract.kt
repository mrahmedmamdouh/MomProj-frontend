package com.evelolvetech.momproj.features.mom.streaming.presentation

import com.evelolvetech.momproj.features.mom.streaming.data.datasources.remote.IRemoteStreamingDataSource
import com.evelolvetech.momproj.features.mom.streaming.data.models.RoomInfoResponseModel
import com.evelolvetech.momproj.features.mom.streaming.data.models.RoomTokenResponseModel
import com.evelolvetech.momproj.presentation.base.*

enum class StreamingConnectionState {
    IDLE,
    LOADING_TOKEN,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    DISCONNECTED,
    ERROR
}

data class StreamingUiState(
    val sessionId: String = "",
    val sessionTitle: String = "",
    val connectionState: StreamingConnectionState = StreamingConnectionState.IDLE,
    val roomToken: RoomTokenResponseModel? = null,
    val roomInfo: RoomInfoResponseModel? = null,
    val isHost: Boolean = false,
    val isMicEnabled: Boolean = true,
    val isCameraEnabled: Boolean = true,
    val participantCount: Int = 0,
    val elapsedSeconds: Long = 0,
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

sealed class StreamingEvent : Event() {
    data class InitSession(val sessionId: String, val isDoctor: Boolean) : StreamingEvent()
    data object Connect : StreamingEvent()
    data object Disconnect : StreamingEvent()
    data object ToggleMic : StreamingEvent()
    data object ToggleCamera : StreamingEvent()
    data object EndSessionAsDoctor : StreamingEvent()
    data class UpdateParticipantCount(val count: Int) : StreamingEvent()
    data class UpdateElapsedTime(val seconds: Long) : StreamingEvent()
    data class ConnectionStateChanged(val state: StreamingConnectionState) : StreamingEvent()
    data object DismissSnackbar : StreamingEvent()
    data object DismissError : StreamingEvent()
}

sealed class StreamingEffect : Effect() {
    data class ConnectToRoom(val token: String, val serverUrl: String, val roomName: String) : StreamingEffect()
    data object DisconnectFromRoom : StreamingEffect()
    data object SessionEnded : StreamingEffect()
    data class ShowError(val message: String) : StreamingEffect()
}

class StreamingViewModel(
    private val streamingDataSource: IRemoteStreamingDataSource
) : BaseViewModel<StreamingUiState, StreamingEffect, StreamingEvent>(
    initialState = StreamingUiState()
) {

    private var isDoctor = false

    override fun handleEvent(event: StreamingEvent) {
        when (event) {
            is StreamingEvent.InitSession -> initSession(event.sessionId, event.isDoctor)
            is StreamingEvent.Connect -> connect()
            is StreamingEvent.Disconnect -> disconnect()
            is StreamingEvent.ToggleMic -> updateState(currentState.copy(isMicEnabled = !currentState.isMicEnabled))
            is StreamingEvent.ToggleCamera -> updateState(currentState.copy(isCameraEnabled = !currentState.isCameraEnabled))
            is StreamingEvent.EndSessionAsDoctor -> endSessionAsDoctor()
            is StreamingEvent.UpdateParticipantCount -> updateState(currentState.copy(participantCount = event.count))
            is StreamingEvent.UpdateElapsedTime -> updateState(currentState.copy(elapsedSeconds = event.seconds))
            is StreamingEvent.ConnectionStateChanged -> updateState(currentState.copy(connectionState = event.state))
            is StreamingEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
            is StreamingEvent.DismissError -> updateState(currentState.copy(error = null, connectionState = StreamingConnectionState.IDLE))
        }
    }

    private fun initSession(sessionId: String, isDoctor: Boolean) {
        this.isDoctor = isDoctor
        updateState(currentState.copy(
            sessionId = sessionId,
            isHost = isDoctor,
            connectionState = StreamingConnectionState.IDLE
        ))

        launchCoroutine {
            streamingDataSource.getRoomInfo(sessionId)
                .onSuccess { info ->
                    updateState(currentState.copy(
                        roomInfo = info,
                        sessionTitle = info.sessionTitle
                    ))
                }
                .onFailure { }
        }
    }

    private fun connect() {
        updateState(currentState.copy(connectionState = StreamingConnectionState.LOADING_TOKEN, error = null))

        launchCoroutine {
            val result = if (isDoctor) {
                streamingDataSource.doctorStartSession(currentState.sessionId)
            } else {
                streamingDataSource.momJoinSession(currentState.sessionId)
            }

            result.onSuccess { token ->
                updateState(currentState.copy(
                    roomToken = token,
                    connectionState = StreamingConnectionState.CONNECTING,
                    isHost = token.isHost
                ))
                sendEffect(StreamingEffect.ConnectToRoom(
                    token = token.token,
                    serverUrl = token.serverUrl,
                    roomName = token.roomName
                ))
            }.onFailure { error ->
                updateState(currentState.copy(
                    connectionState = StreamingConnectionState.ERROR,
                    error = error.message ?: "Failed to get streaming token"
                ))
                sendEffect(StreamingEffect.ShowError(error.message ?: "Connection failed"))
            }
        }
    }

    private fun disconnect() {
        updateState(currentState.copy(connectionState = StreamingConnectionState.DISCONNECTED))
        sendEffect(StreamingEffect.DisconnectFromRoom)
    }

    private fun endSessionAsDoctor() {
        if (!isDoctor) return

        launchCoroutine {
            streamingDataSource.doctorEndSession(currentState.sessionId)
                .onSuccess {
                    updateState(currentState.copy(
                        connectionState = StreamingConnectionState.DISCONNECTED,
                        snackbarMessage = "Session ended. Mark attendance to complete."
                    ))
                    sendEffect(StreamingEffect.DisconnectFromRoom)
                    sendEffect(StreamingEffect.SessionEnded)
                }
                .onFailure { error ->
                    updateState(currentState.copy(snackbarMessage = error.message))
                }
        }
    }
}
