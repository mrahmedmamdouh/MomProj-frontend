package com.evelolvetech.momproj.features.mom.persona

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.persona.presentation.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaScreen(
    viewModel: PersonaViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.handleEvent(PersonaEvent.LoadPersonaStatus)
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(title = { Text("My Profile & Circles") })

        TabRow(selectedTabIndex = when (uiState.selectedTab) {
            PersonaTab.PROFILE -> 0; PersonaTab.MY_CIRCLES -> 1; PersonaTab.DISCOVER -> 2
        }) {
            Tab(selected = uiState.selectedTab == PersonaTab.PROFILE,
                onClick = { viewModel.handleEvent(PersonaEvent.TabSelected(PersonaTab.PROFILE)) },
                text = { Text("Profile") })
            Tab(selected = uiState.selectedTab == PersonaTab.MY_CIRCLES,
                onClick = { viewModel.handleEvent(PersonaEvent.TabSelected(PersonaTab.MY_CIRCLES)) },
                text = { Text("My Circles") })
            Tab(selected = uiState.selectedTab == PersonaTab.DISCOVER,
                onClick = { viewModel.handleEvent(PersonaEvent.TabSelected(PersonaTab.DISCOVER)) },
                text = { Text("Discover") })
        }

        if (uiState.isLoading && uiState.personaStatus == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else when (uiState.selectedTab) {
            PersonaTab.PROFILE -> PersonaProfileContent(uiState, viewModel)
            PersonaTab.MY_CIRCLES -> MyCirclesContent(uiState, viewModel)
            PersonaTab.DISCOVER -> DiscoverContent(uiState, viewModel)
        }
    }
}

@Composable
private fun PersonaProfileContent(uiState: PersonaUiState, viewModel: PersonaViewModel) {
    val status = uiState.personaStatus

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val pct = status?.completionPercentage ?: 0
                    CircularProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.size(80.dp),
                        strokeWidth = 8.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("${pct}% Complete", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (status?.isComplete == true) {
                        Text("Your persona is ready! You've been matched to a support circle.",
                            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        status.clusterId?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            AssistChip(onClick = { }, label = { Text("Cluster: $it") })
                        }
                    } else {
                        Text("Tell us about yourself so we can find the best support circle for you.",
                            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        status?.fields?.let { fields ->
            items(fields) { field ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (field.filled) MomProjIcons.checkCircle else MomProjIcons.circle,
                            contentDescription = null, modifier = Modifier.size(24.dp),
                            tint = if (field.filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                field.field.replaceFirstChar { it.uppercase() }.replace(Regex("([A-Z])"), " $1").trim(),
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
                            )
                            field.currentValue?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        status?.nextQuestion?.let { question ->
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uiState.answerText,
                            onValueChange = { viewModel.handleEvent(PersonaEvent.AnswerTextChanged(it)) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Type your answer...") },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { viewModel.handleEvent(PersonaEvent.SubmitAnswer) }),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.handleEvent(PersonaEvent.SubmitAnswer) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.answerText.isNotBlank() && !uiState.isLoading
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Submit")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyCirclesContent(uiState: PersonaUiState, viewModel: PersonaViewModel) {
    LaunchedEffect(Unit) { viewModel.handleEvent(PersonaEvent.LoadMyCircles) }

    if (uiState.myCircles.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(MomProjIcons.people, contentDescription = null, modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Text("No circles yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Complete your profile and discover circles", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.myCircles) { circle ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(circle.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(circle.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Text("${circle.memberCount}/${circle.maxSize} members", style = MaterialTheme.typography.bodySmall)
                            circle.city?.let {
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(it, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (circle.commonInterests.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                circle.commonInterests.take(4).forEach {
                                    SuggestionChip(onClick = { }, label = { Text(it, style = MaterialTheme.typography.labelSmall) })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.handleEvent(PersonaEvent.LeaveCircle(circle.id)) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Leave Circle") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverContent(uiState: PersonaUiState, viewModel: PersonaViewModel) {
    LaunchedEffect(Unit) { viewModel.handleEvent(PersonaEvent.LoadRecommendations) }

    if (uiState.personaStatus?.isComplete != true) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Icon(MomProjIcons.heart, contentDescription = null, modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Complete your profile first", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text("We need to know more about you to find the best circles",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.handleEvent(PersonaEvent.TabSelected(PersonaTab.PROFILE)) }) {
                    Text("Go to Profile")
                }
            }
        }
    } else if (uiState.recommendations.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No recommendations yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.recommendations) { rec ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rec.circle.name, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(onClick = { },
                                label = { Text("${String.format("%.0f", rec.compatibilityScore)}% match") })
                        }
                        Text(rec.circle.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        rec.matchReasons.forEach { reason ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(MomProjIcons.checkCircle, contentDescription = null, modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(reason, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Text("${rec.circle.memberCount}/${rec.circle.maxSize} members", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.weight(1f))
                            Button(onClick = { viewModel.handleEvent(PersonaEvent.JoinCircle(rec.circle.id)) }) {
                                Text("Join Circle")
                            }
                        }
                    }
                }
            }
        }
    }
}
