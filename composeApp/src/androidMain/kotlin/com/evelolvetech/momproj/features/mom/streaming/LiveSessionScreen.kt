package com.evelolvetech.momproj.features.mom.streaming

import android.Manifest
import android.content.pm.PackageManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.streaming.presentation.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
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

    var permissionsGranted by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        permissionsGranted = permissions.values.all { it }
    }

    LaunchedEffect(sessionId) {
        viewModel.handleEvent(StreamingEvent.InitSession(sessionId, isDoctor))
    }

    LaunchedEffect(Unit) {
        val camera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        val mic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        if (camera == PackageManager.PERMISSION_GRANTED && mic == PackageManager.PERMISSION_GRANTED) {
            permissionsGranted = true
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StreamingEffect.SessionEnded -> {
                    if (isDoctor) onNavigateToAttendance(sessionId) else onNavigateBack()
                }
                is StreamingEffect.DisconnectFromRoom -> {}
                is StreamingEffect.ConnectToRoom -> {}
                is StreamingEffect.ShowError -> {}
            }
        }
    }

    when (uiState.connectionState) {
        StreamingConnectionState.IDLE, StreamingConnectionState.LOADING_TOKEN ->
            PreCallScreen(uiState, viewModel, isDoctor, onNavigateBack, permissionsGranted)
        StreamingConnectionState.CONNECTING ->
            ConnectingScreen(uiState)
        StreamingConnectionState.CONNECTED, StreamingConnectionState.RECONNECTING ->
            InCallWebView(uiState, viewModel, isDoctor)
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
    onNavigateBack: () -> Unit,
    permissionsGranted: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(MomProjIcons.videocall, contentDescription = null, modifier = Modifier.size(80.dp),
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Session is LIVE", style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (!permissionsGranted) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text("Camera and microphone permissions are required for live sessions.",
                    modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.handleEvent(StreamingEvent.Connect) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = permissionsGranted && uiState.connectionState != StreamingConnectionState.LOADING_TOKEN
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
private fun InCallWebView(
    uiState: StreamingUiState,
    viewModel: StreamingViewModel,
    isDoctor: Boolean
) {
    val token = uiState.roomToken
    val serverUrl = token?.serverUrl?.replace("ws://", "https://")?.replace("wss://", "https://") ?: ""
    val roomName = token?.roomName ?: ""
    val accessToken = token?.token ?: ""

    // LiveKit Meet URL with token
    val meetUrl = "https://meet.livekit.io/custom?liveKitUrl=${serverUrl}&token=${accessToken}"

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 10.dp).statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Green))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Live", color = Color.Green, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Text(uiState.sessionTitle, color = Color.White, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }

        // WebView with LiveKit Meet
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.domStorageEnabled = true
                        webViewClient = WebViewClient()
                        webChromeClient = object : WebChromeClient() {
                            override fun onPermissionRequest(request: PermissionRequest) {
                                request.grant(request.resources)
                            }
                        }
                        loadUrl(meetUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom control bar
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.9f))
                .padding(horizontal = 24.dp, vertical = 16.dp).navigationBarsPadding(),
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = {
                    if (isDoctor) viewModel.handleEvent(StreamingEvent.EndSessionAsDoctor)
                    else viewModel.handleEvent(StreamingEvent.Disconnect)
                },
                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.Red)
            ) {
                Icon(MomProjIcons.call, contentDescription = "End call", tint = Color.White)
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
