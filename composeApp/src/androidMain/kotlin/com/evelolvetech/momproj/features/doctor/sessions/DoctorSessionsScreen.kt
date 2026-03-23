package com.evelolvetech.momproj.features.doctor.sessions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.doctor.sessions.presentation.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorSessionsScreen(
    onNavigateToLiveSession: (sessionId: String) -> Unit = {},
    viewModel: DoctorSessionsViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.handleEvent(DoctorSessionsEvent.LoadMySessions) }

    if (uiState.showCreateForm) {
        CreateSessionForm(uiState, viewModel)
        return
    }

    if (uiState.selectedSession != null) {
        SessionDetailView(uiState, viewModel, onNavigateToLiveSession)
        return
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.handleEvent(DoctorSessionsEvent.ShowCreateForm) }
            ) {
                Icon(MomProjIcons.add, contentDescription = "Create")
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Session")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).systemBarsPadding()) {
            TopAppBar(title = { Text("My Sessions") })

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (uiState.mySessions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(MomProjIcons.time, contentDescription = null, modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No sessions yet", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Tap + to create your first group session",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(uiState.mySessions) { session ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.handleEvent(DoctorSessionsEvent.SelectSession(session)) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(session.title, style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    val statusColor = when (session.status) {
                                        "OPEN_FOR_BOOKING" -> MaterialTheme.colorScheme.primary
                                        "FULL" -> MaterialTheme.colorScheme.tertiary
                                        "COMPLETED" -> MaterialTheme.colorScheme.secondary
                                        "CANCELLED" -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    AssistChip(onClick = { }, label = {
                                        Text(session.status.replace("_", " "),
                                            color = statusColor, style = MaterialTheme.typography.labelSmall)
                                    })
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    Icon(
                                        if (session.sessionType == "ONLINE_VIDEO") MomProjIcons.video else MomProjIcons.location,
                                        contentDescription = null, modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (session.sessionType == "ONLINE_VIDEO") "Live Call" else {
                                        val typeLabel = when (session.venueType) {
                                            "RESTAURANT" -> "Restaurant"
                                            "PARK" -> "Park"
                                            "CAFE" -> "Café"
                                            "COMMUNITY_CENTER" -> "Community Center"
                                            "SUPPORT_CLUB" -> "Support Club"
                                            "HOTEL_LOUNGE" -> "Hotel Lounge"
                                            else -> "Meetup"
                                        }
                                        "$typeLabel — ${session.venueCity ?: "TBD"}"
                                    },
                                        style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text("${session.currentBookings}/${session.maxCapacity} booked",
                                        style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text("${session.durationMinutes} min", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionDetailView(uiState: DoctorSessionsUiState, viewModel: DoctorSessionsViewModel, onNavigateToLiveSession: (String) -> Unit) {
    val session = uiState.selectedSession ?: return

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(
            title = { Text(session.title) },
            navigationIcon = {
                IconButton(onClick = { viewModel.handleEvent(DoctorSessionsEvent.ClearSelectedSession) }) {
                    Icon(MomProjIcons.arrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(session.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (session.sessionType == "ONLINE_VIDEO") {
                            Text("Live Session — join via video call", style = MaterialTheme.typography.bodySmall)
                            session.meetingUrl?.let {
                                Text("Link: $it", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            val venueTypeLabel = when (session.venueType) {
                                "RESTAURANT" -> "Restaurant"
                                "PARK" -> "Park"
                                "CAFE" -> "Café"
                                "COMMUNITY_CENTER" -> "Community Center"
                                "SUPPORT_CLUB" -> "Support Club"
                                "HOTEL_LOUNGE" -> "Hotel Lounge"
                                else -> "Meetup"
                            }
                            Text("$venueTypeLabel: ${session.venueName ?: "TBD"}", style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold)
                            session.venueAddress?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            session.venueCity?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            session.venueNotes?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Capacity: ${session.currentBookings}/${session.maxCapacity}",
                            style = MaterialTheme.typography.bodySmall)
                        Text("Duration: ${session.durationMinutes} min", style = MaterialTheme.typography.bodySmall)
                        Text("Status: ${session.status.replace("_", " ")}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Text("Bookings (${uiState.sessionBookings.size})", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
            }

            if (uiState.sessionBookings.isEmpty()) {
                item {
                    Text("No bookings yet", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(uiState.sessionBookings) { booking ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(booking.momName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Status: ${booking.status}", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                booking.feedbackRating?.let {
                                    Text("Feedback: ${"⭐".repeat(it)}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (booking.status == "CONFIRMED" && session.status in listOf("OPEN_FOR_BOOKING", "FULL", "IN_PROGRESS")) {
                                val attended = uiState.attendanceMap[booking.id] ?: true
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Checkbox(
                                        checked = attended,
                                        onCheckedChange = { checked ->
                                            viewModel.handleEvent(DoctorSessionsEvent.ToggleAttendance(booking.id, checked))
                                        }
                                    )
                                    Text(if (attended) "Present" else "Absent",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (attended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                }
                            }
                            if (booking.attendanceMarked) {
                                AssistChip(onClick = { }, label = {
                                    Text(if (booking.status == "ATTENDED") "✓ Attended" else "✗ No-show",
                                        style = MaterialTheme.typography.labelSmall)
                                })
                            }
                        }
                    }
                }
            }

            if (session.sessionType == "ONLINE_VIDEO" && session.status in listOf("OPEN_FOR_BOOKING", "FULL", "SCHEDULED")) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onNavigateToLiveSession(session.id) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(MomProjIcons.videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Live Session", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("This will open the video call. Booked moms will be able to join once you start.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (session.sessionType == "ONLINE_VIDEO" && session.status == "IN_PROGRESS") {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onNavigateToLiveSession(session.id) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(MomProjIcons.videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rejoin Live Session", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Session is currently live. Tap to rejoin the video call.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold)
                }
            }

            if (session.status in listOf("OPEN_FOR_BOOKING", "FULL", "IN_PROGRESS") && uiState.sessionBookings.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.handleEvent(DoctorSessionsEvent.CompleteSession(session.id)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Complete Session & Record Attendance")
                    }
                    Text("This will mark attendance for all checked moms and increment their session count.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (session.status in listOf("OPEN_FOR_BOOKING", "FULL", "SCHEDULED")) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.handleEvent(DoctorSessionsEvent.CancelSession(session.id)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Cancel Session") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSessionForm(uiState: DoctorSessionsUiState, viewModel: DoctorSessionsViewModel) {
    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(
            title = { Text("Create Group Session") },
            navigationIcon = {
                IconButton(onClick = { viewModel.handleEvent(DoctorSessionsEvent.HideCreateForm) }) {
                    Icon(MomProjIcons.arrowBack, contentDescription = "Back")
                }
            }
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.createTitle, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateTitle(it)) },
                modifier = Modifier.fillMaxWidth(), label = { Text("Session Title") },
                placeholder = { Text("e.g., Coping with Anxiety During Pregnancy") }, singleLine = true
            )

            OutlinedTextField(
                value = uiState.createDescription, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateDescription(it)) },
                modifier = Modifier.fillMaxWidth(), label = { Text("Description") },
                placeholder = { Text("Describe what the session will cover...") }, minLines = 3, maxLines = 5
            )

            Text("Session Type", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.createSessionType == "ONLINE_VIDEO",
                    onClick = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateSessionType("ONLINE_VIDEO")) },
                    label = { Text("Live Session") }, leadingIcon = { Icon(MomProjIcons.video, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = uiState.createSessionType == "PHYSICAL_MEETING",
                    onClick = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateSessionType("PHYSICAL_MEETING")) },
                    label = { Text("Meet in Person") }, leadingIcon = { Icon(MomProjIcons.location, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            if (uiState.createSessionType == "ONLINE_VIDEO") {
                OutlinedTextField(
                    value = uiState.createMeetingUrl, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateMeetingUrl(it)) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Live Call Link") },
                    placeholder = { Text("Zoom, Google Meet, or other video call link") }, singleLine = true
                )
            } else {
                Text("Where will you meet?", style = MaterialTheme.typography.titleSmall)
                Text("Choose a public, family-friendly place where moms feel comfortable",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("Venue Type", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    data class VenueOption(val type: String, val label: String)
                    listOf(
                        VenueOption("CAFE", "Café"),
                        VenueOption("RESTAURANT", "Restaurant"),
                        VenueOption("PARK", "Park"),
                    ).forEach { opt ->
                        FilterChip(
                            selected = uiState.createVenueType == opt.type,
                            onClick = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueType(opt.type)) },
                            label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    data class VenueOption2(val type: String, val label: String)
                    listOf(
                        VenueOption2("COMMUNITY_CENTER", "Community Center"),
                        VenueOption2("SUPPORT_CLUB", "Support Club"),
                        VenueOption2("HOTEL_LOUNGE", "Hotel Lounge"),
                    ).forEach { opt ->
                        FilterChip(
                            selected = uiState.createVenueType == opt.type,
                            onClick = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueType(opt.type)) },
                            label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.createVenueName, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueName(it)) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Place Name") },
                    placeholder = { Text("e.g., Café Corniche, Al-Azhar Park, TBS Club") }, singleLine = true
                )
                OutlinedTextField(
                    value = uiState.createVenueAddress, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueAddress(it)) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Address") },
                    placeholder = { Text("Street address or landmark") }, singleLine = true
                )
                OutlinedTextField(
                    value = uiState.createVenueCity, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueCity(it)) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("City") },
                    placeholder = { Text("Cairo, Giza, Alexandria...") }, singleLine = true
                )
                OutlinedTextField(
                    value = uiState.createVenueNotes, onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateVenueNotes(it)) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Notes for moms") },
                    placeholder = { Text("e.g., Baby-friendly, stroller access, parking, reserved area...") },
                    minLines = 2, maxLines = 3
                )
            }

            Text("Max Capacity: ${uiState.createMaxCapacity} moms", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = uiState.createMaxCapacity.toFloat(), onValueChange = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateMaxCapacity(it.toInt())) },
                valueRange = 2f..7f, steps = 4
            )

            Text("Duration: ${uiState.createDurationMinutes} minutes", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60, 75, 90).forEach { mins ->
                    FilterChip(
                        selected = uiState.createDurationMinutes == mins,
                        onClick = { viewModel.handleEvent(DoctorSessionsEvent.UpdateCreateDuration(mins)) },
                        label = { Text("${mins}m") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.handleEvent(DoctorSessionsEvent.SubmitCreateSession) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Create Session")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
