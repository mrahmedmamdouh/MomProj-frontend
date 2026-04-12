package com.evelolvetech.momproj.features.mom.sessions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.sessions.presentation.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    onNavigateToLiveSession: (sessionId: String) -> Unit = {},
    viewModel: SessionsViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.handleEvent(SessionsEvent.LoadSessions)
        viewModel.handleEvent(SessionsEvent.LoadSummary)
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(title = { Text("Support Sessions") })

        uiState.summary?.let { summary ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Your Journey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (summary.completedSessions.toFloat() / 8f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${summary.completedSessions}/8 sessions completed", style = MaterialTheme.typography.bodySmall)
                    if (!summary.isEligibleForEcommerce) {
                        Text("${summary.sessionsUntilEcommerce} more to unlock the Mom Store!",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Text("Mom Store unlocked!", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        Text("${summary.upcomingBookings} upcoming", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("${summary.totalBookings} total bookings", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        TabRow(selectedTabIndex = when (uiState.selectedTab) {
            SessionTab.BROWSE -> 0; SessionTab.MY_BOOKINGS -> 1; SessionTab.SUMMARY -> 2
        }) {
            Tab(selected = uiState.selectedTab == SessionTab.BROWSE,
                onClick = { viewModel.handleEvent(SessionsEvent.TabSelected(SessionTab.BROWSE)) },
                text = { Text("Browse") })
            Tab(selected = uiState.selectedTab == SessionTab.MY_BOOKINGS,
                onClick = { viewModel.handleEvent(SessionsEvent.TabSelected(SessionTab.MY_BOOKINGS)) },
                text = { Text("My Bookings") })
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else when (uiState.selectedTab) {
            SessionTab.BROWSE -> BrowseSessionsContent(uiState, viewModel, onNavigateToLiveSession)
            SessionTab.MY_BOOKINGS -> MyBookingsContent(uiState, viewModel, onNavigateToLiveSession)
            SessionTab.SUMMARY -> {}
        }
    }
}

@Composable
private fun BrowseSessionsContent(uiState: SessionsUiState, viewModel: SessionsViewModel, onNavigateToLiveSession: (String) -> Unit) {
    if (uiState.sessions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(MomProjIcons.time, contentDescription = null, modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Text("No upcoming sessions", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Check back soon for new group sessions", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.sessions) { session ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (session.sessionType == "ONLINE_VIDEO") MomProjIcons.video else MomProjIcons.location,
                                contentDescription = null, modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (session.sessionType == "ONLINE_VIDEO") "Live Session" else "Meet in Person",
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            AssistChip(onClick = { }, label = { Text("${session.availableSpots} spots") })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(session.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Dr. ${session.doctorName}", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(session.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        session.venueCity?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row {
                                Icon(MomProjIcons.location, contentDescription = null,
                                    modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    buildString {
                                        session.venueName?.let { append("$it — ") }
                                        append(it)
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${session.durationMinutes} min", style = MaterialTheme.typography.bodySmall)
                        if (session.targetInterests.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                session.targetInterests.take(3).forEach { interest ->
                                    SuggestionChip(onClick = { }, label = { Text(interest, style = MaterialTheme.typography.labelSmall) })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (session.status == "IN_PROGRESS" && session.sessionType == "ONLINE_VIDEO") {
                            Button(
                                onClick = { onNavigateToLiveSession(session.id) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Icon(MomProjIcons.videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Join Live Session")
                            }
                        } else if (session.status in listOf("OPEN_FOR_BOOKING", "SCHEDULED")) {
                            Button(
                                onClick = { viewModel.handleEvent(SessionsEvent.BookSession(session.id)) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = session.availableSpots > 0 && !uiState.bookingInProgress
                            ) {
                                if (uiState.bookingInProgress) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(if (session.availableSpots > 0) "Book Session" else "Full")
                            }
                        } else if (session.status == "FULL") {
                            OutlinedButton(onClick = { }, modifier = Modifier.fillMaxWidth(), enabled = false) {
                                Text("Session Full — Waitlist Coming Soon")
                            }
                        } else if (session.status == "COMPLETED") {
                            AssistChip(onClick = { }, modifier = Modifier.fillMaxWidth(),
                                label = { Text("Completed") })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyBookingsContent(uiState: SessionsUiState, viewModel: SessionsViewModel, onNavigateToLiveSession: (String) -> Unit) {
    LaunchedEffect("my_bookings_loaded") { viewModel.handleEvent(SessionsEvent.LoadMyBookings) }

    if (uiState.myBookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No bookings yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.myBookings) { booking ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Session: ${booking.sessionId.take(8)}...", style = MaterialTheme.typography.titleSmall)
                                AssistChip(onClick = { }, label = { Text(booking.status) })
                                booking.feedbackRating?.let {
                                    Text("Rating: ${"⭐".repeat(it)}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (booking.status == "CONFIRMED") {
                                OutlinedButton(onClick = { viewModel.handleEvent(SessionsEvent.CancelBooking(booking.id)) }) {
                                    Text("Cancel")
                                }
                            }
                        }
                        if (booking.status == "CONFIRMED") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onNavigateToLiveSession(booking.sessionId) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Icon(MomProjIcons.videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Join Live Session")
                            }
                            Text("The doctor will start the session when ready",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
