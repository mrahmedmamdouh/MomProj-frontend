package com.evelolvetech.momproj.features.mom.streaming

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.streaming.presentation.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.renderer.SurfaceViewRenderer
import io.livekit.android.room.Room
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.room.participant.Participant
import io.livekit.android.room.participant.RemoteParticipant
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveSessionScreen(
    sessionId: String,
    isDoctor: Boolean,
    onNavigateBack: () -> Unit = {},
    onNavigateToAttendance: (String) -> Unit = {},
    viewModel: StreamingViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var room by remember { mutableStateOf<Room?>(null) }
    var remoteVideoTracks by remember { mutableStateOf<List<Pair<String, VideoTrack>>>(emptyList()) }
    var localVideoTrack by remember { mutableStateOf<VideoTrack?>(null) }

    LaunchedEffect(sessionId) {
        viewModel.handleEvent(StreamingEvent.InitSession(sessionId, isDoctor))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StreamingEffect.ConnectToRoom -> {
                    scope.launch {
                        try {
                            val lkRoom = LiveKit.create(context.applicationContext)
                            lkRoom.connect(effect.serverUrl, effect.token)
                            room = lkRoom

                            lkRoom.localParticipant.setCameraEnabled(true)
                            lkRoom.localParticipant.setMicrophoneEnabled(true)

                            val localVideo = lkRoom.localParticipant
                                .getTrackPublication(Track.Source.CAMERA)
                                ?.track as? VideoTrack
                            localVideoTrack = localVideo

                            viewModel.handleEvent(StreamingEvent.ConnectionStateChanged(StreamingConnectionState.CONNECTED))
                            viewModel.handleEvent(StreamingEvent.UpdateParticipantCount(
                                lkRoom.remoteParticipants.size + 1
                            ))

                            lkRoom.events.collect { event ->
                                when (event) {
                                    is RoomEvent.TrackSubscribed -> {
                                        val videoTrack = event.track as? VideoTrack
                                        if (videoTrack != null) {
                                            remoteVideoTracks = remoteVideoTracks + Pair(
                                                event.participant.identity?.value ?: "unknown",
                                                videoTrack
                                            )
                                        }
                                        viewModel.handleEvent(StreamingEvent.UpdateParticipantCount(
                                            lkRoom.remoteParticipants.size + 1
                                        ))
                                    }
                                    is RoomEvent.TrackUnsubscribed -> {
                                        remoteVideoTracks = remoteVideoTracks.filter {
                                            it.second != event.track
                                        }
                                        viewModel.handleEvent(StreamingEvent.UpdateParticipantCount(
                                            lkRoom.remoteParticipants.size + 1
                                        ))
                                    }
                                    is RoomEvent.ParticipantDisconnected -> {
                                        remoteVideoTracks = remoteVideoTracks.filter {
                                            it.first != event.participant.identity?.value
                                        }
                                        viewModel.handleEvent(StreamingEvent.UpdateParticipantCount(
                                            lkRoom.remoteParticipants.size + 1
                                        ))
                                    }
                                    is RoomEvent.Disconnected -> {
                                        viewModel.handleEvent(StreamingEvent.ConnectionStateChanged(
                                            StreamingConnectionState.DISCONNECTED
                                        ))
                                    }
                                    is RoomEvent.Reconnecting -> {
                                        viewModel.handleEvent(StreamingEvent.ConnectionStateChanged(
                                            StreamingConnectionState.RECONNECTING
                                        ))
                                    }
                                    is RoomEvent.Reconnected -> {
                                        viewModel.handleEvent(StreamingEvent.ConnectionStateChanged(
                                            StreamingConnectionState.CONNECTED
                                        ))
                                    }
                                    else -> {}
                                }
                            }
                        } catch (e: Exception) {
                            viewModel.handleEvent(StreamingEvent.ConnectionStateChanged(StreamingConnectionState.ERROR))
                        }
                    }
                }
                is StreamingEffect.DisconnectFromRoom -> {
                    room?.disconnect()
                    room?.release()
                    room = null
                    localVideoTrack = null
                    remoteVideoTracks = emptyList()
                }
                is StreamingEffect.SessionEnded -> {
                    room?.disconnect()
                    room?.release()
                    room = null
                    if (isDoctor) onNavigateToAttendance(sessionId) else onNavigateBack()
                }
                is StreamingEffect.ShowError -> {}
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            room?.disconnect()
            room?.release()
        }
    }

    LaunchedEffect(uiState.isMicEnabled) {
        room?.localParticipant?.setMicrophoneEnabled(uiState.isMicEnabled)
    }
    LaunchedEffect(uiState.isCameraEnabled) {
        room?.localParticipant?.setCameraEnabled(uiState.isCameraEnabled)
    }

    when (uiState.connectionState) {
        StreamingConnectionState.IDLE, StreamingConnectionState.LOADING_TOKEN ->
            PreCallScreen(uiState, viewModel, isDoctor, onNavigateBack)
        StreamingConnectionState.CONNECTING ->
            ConnectingScreen(uiState)
        StreamingConnectionState.CONNECTED, StreamingConnectionState.RECONNECTING ->
            InCallScreen(uiState, viewModel, isDoctor, localVideoTrack, remoteVideoTracks)
        StreamingConnectionState.DISCONNECTED ->
            PostCallScreen(uiState, isDoctor, onNavigateBack, onNavigateToAttendance)
        StreamingConnectionState.ERROR ->
            ErrorScreen(uiState, viewModel, onNavigateBack)
    }
}

@Composable
private fun PreCallScreen(
    uiState: StreamingUiState,
    viewModel: StreamingViewModel,
    isDoctor: Boolean,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(MomProjIcons.video, contentDescription = null, modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            uiState.sessionTitle.ifBlank { "Live Group Session" },
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            if (isDoctor) "You're the host. Start when you're ready."
            else "Waiting for the doctor to start the session.",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        uiState.roomInfo?.let { info ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Host: Dr. ${info.hostDoctorName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Max participants: ${info.maxParticipants}", style = MaterialTheme.typography.bodySmall)
                    if (info.isLive) {
                        Text("Session is LIVE", style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconButton(
                onClick = { viewModel.handleEvent(StreamingEvent.ToggleMic) },
                modifier = Modifier.size(56.dp).clip(CircleShape)
                    .background(if (uiState.isMicEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
            ) {
                Icon(
                    if (uiState.isMicEnabled) MomProjIcons.mic else MomProjIcons.micOff,
                    contentDescription = "Toggle microphone"
                )
            }
            IconButton(
                onClick = { viewModel.handleEvent(StreamingEvent.ToggleCamera) },
                modifier = Modifier.size(56.dp).clip(CircleShape)
                    .background(if (uiState.isCameraEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
            ) {
                Icon(
                    if (uiState.isCameraEnabled) MomProjIcons.videocam else MomProjIcons.videocamOff,
                    contentDescription = "Toggle camera"
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.handleEvent(StreamingEvent.Connect) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = uiState.connectionState != StreamingConnectionState.LOADING_TOKEN
        ) {
            if (uiState.connectionState == StreamingConnectionState.LOADING_TOKEN) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(if (isDoctor) "Start Live Session" else "Join Session", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onNavigateBack) { Text("Go Back") }
    }
}

@Composable
private fun ConnectingScreen(uiState: StreamingUiState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Connecting to ${uiState.sessionTitle}...", style = MaterialTheme.typography.titleMedium)
            Text("Setting up video and audio", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InCallScreen(
    uiState: StreamingUiState,
    viewModel: StreamingViewModel,
    isDoctor: Boolean,
    localVideoTrack: VideoTrack?,
    remoteVideoTracks: List<Pair<String, VideoTrack>>
) {
    val allTracks = buildList {
        localVideoTrack?.let { add(Pair("You", it)) }
        addAll(remoteVideoTracks)
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.7f))
                .padding(horizontal = 16.dp, vertical = 8.dp).statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.connectionState == StreamingConnectionState.RECONNECTING) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Yellow, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reconnecting...", color = Color.Yellow, style = MaterialTheme.typography.bodySmall)
            } else {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Green))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Live", color = Color.Green, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("${uiState.participantCount} participant${if (uiState.participantCount != 1) "s" else ""}",
                color = Color.White, style = MaterialTheme.typography.bodySmall)
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (allTracks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(MomProjIcons.people, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White)
                        Text("Waiting for others to join...", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                val columns = when {
                    allTracks.size <= 1 -> 1
                    allTracks.size <= 4 -> 2
                    else -> 3
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(allTracks) { (name, track) ->
                        Box(
                            modifier = Modifier.aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.DarkGray)
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    SurfaceViewRenderer(ctx).apply {
                                        track.addRenderer(this)
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                                onRelease = { renderer ->
                                    track.removeRenderer(renderer)
                                    renderer.release()
                                }
                            )
                            Text(
                                name,
                                modifier = Modifier.align(Alignment.BottomStart)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                color = Color.White, style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.8f))
                .padding(horizontal = 24.dp, vertical = 16.dp).navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.handleEvent(StreamingEvent.ToggleMic) },
                modifier = Modifier.size(52.dp).clip(CircleShape)
                    .background(if (uiState.isMicEnabled) Color.DarkGray else Color.Red)
            ) {
                Icon(
                    if (uiState.isMicEnabled) MomProjIcons.mic else MomProjIcons.micOff,
                    contentDescription = "Toggle microphone", tint = Color.White
                )
            }

            IconButton(
                onClick = { viewModel.handleEvent(StreamingEvent.ToggleCamera) },
                modifier = Modifier.size(52.dp).clip(CircleShape)
                    .background(if (uiState.isCameraEnabled) Color.DarkGray else Color.Red)
            ) {
                Icon(
                    if (uiState.isCameraEnabled) MomProjIcons.videocam else MomProjIcons.videocamOff,
                    contentDescription = "Toggle camera", tint = Color.White
                )
            }

            IconButton(
                onClick = {
                    if (isDoctor) viewModel.handleEvent(StreamingEvent.EndSessionAsDoctor)
                    else viewModel.handleEvent(StreamingEvent.Disconnect)
                },
                modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.Red)
            ) {
                Icon(MomProjIcons.callEnd, contentDescription = "End call", tint = Color.White)
            }
        }
    }
}

@Composable
private fun PostCallScreen(
    uiState: StreamingUiState,
    isDoctor: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToAttendance: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(MomProjIcons.checkCircle, contentDescription = null, modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Session Ended", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            if (isDoctor) "Great session! Now mark attendance and complete."
            else "Thank you for attending! Your session count will update once the doctor marks attendance.",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (isDoctor) {
            Button(
                onClick = { onNavigateToAttendance(uiState.sessionId) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Mark Attendance & Complete") }
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Sessions")
        }
    }
}

@Composable
private fun ErrorScreen(
    uiState: StreamingUiState,
    viewModel: StreamingViewModel,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(MomProjIcons.error, contentDescription = null, modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Connection Failed", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(uiState.error ?: "Could not connect to the live session",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { viewModel.handleEvent(StreamingEvent.DismissError) }) { Text("Try Again") }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onNavigateBack) { Text("Go Back") }
    }
}
