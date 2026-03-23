package com.evelolvetech.momproj.features.doctor.register

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import com.evelolvetech.momproj.shared.components.CustomDropdown
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationEffect
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationEvent
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationUiState
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationViewModel
import com.evelolvetech.momproj.services.PhotoUploadService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorRegistrationScreen(
    viewModel: DoctorRegistrationViewModel,
    onNavigateToSuccess: () -> Unit = {},
    onNavigateToDoctorHome: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DoctorRegistrationEffect.NavigateToSuccess -> {
                    onNavigateToSuccess()
                }
                is DoctorRegistrationEffect.NavigateToDoctorHome -> {
                    onNavigateToDoctorHome()
                }

                is DoctorRegistrationEffect.OpenCamera -> {

                }

                is DoctorRegistrationEffect.OpenGallery -> {

                }
            }
        }
    }

    DoctorRegistrationContent(
        uiState = uiState,
        onEvent = viewModel::handleEvent,
        onNavigateToDoctorHome = onNavigateToDoctorHome
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoctorRegistrationContent(
    uiState: DoctorRegistrationUiState,
    onEvent: (DoctorRegistrationEvent) -> Unit,
    onNavigateToDoctorHome: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val photoUploadService = remember { PhotoUploadService.getInstance(context) }

    val doctorPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                val base64Data = photoUploadService.convertUriToBase64(selectedUri)
                base64Data?.let {
                    onEvent(DoctorRegistrationEvent.DoctorPhotoSelected(it))
                }
            }
        }
    }

    val nidFrontPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                val base64Data = photoUploadService.convertUriToBase64(selectedUri)
                base64Data?.let {
                    onEvent(DoctorRegistrationEvent.NidFrontPhotoSelected(it))
                }
            }
        }
    }

    val nidBackPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                val base64Data = photoUploadService.convertUriToBase64(selectedUri)
                base64Data?.let {
                    onEvent(DoctorRegistrationEvent.NidBackPhotoSelected(it))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.doctor_registration_title), style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = {
                onEvent(DoctorRegistrationEvent.FullNameChanged(it))
            },
            label = { Text(stringResource(R.string.doctor_registration_full_name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = uiState.email,
            onValueChange = { onEvent(DoctorRegistrationEvent.EmailChanged(it)) },
            label = { Text(stringResource(R.string.doctor_registration_email)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        val specializationDisplayNames = mapOf(
            "GENERAL_MEDICINE" to stringResource(R.string.doctor_registration_general),
            "PEDIATRICS" to stringResource(R.string.doctor_registration_pediatrics),
            "GYNECOLOGY" to stringResource(R.string.doctor_registration_obstetrics),
            "CARDIOLOGY" to stringResource(R.string.doctor_registration_cardiology),
            "ORTHOPEDICS" to stringResource(R.string.doctor_registration_orthopedics)
        )

        CustomDropdown(
            modifier = Modifier,
            selectedValue = uiState.selectedSpecialization,
            options = uiState.availableSpecializations,
            label = stringResource(R.string.doctor_registration_specialization),
            onSelectionChanged = { specialization ->
                onEvent(DoctorRegistrationEvent.SpecializationChanged(specialization))
            },
            displayText = { value ->
                specializationDisplayNames[value] ?: value.replace("_", " ")
            }
        )

        OutlinedTextField(
            value = uiState.phone,
            onValueChange = { onEvent(DoctorRegistrationEvent.PhoneChanged(it)) },
            label = { Text(stringResource(R.string.doctor_registration_phone)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        OutlinedTextField(
            value = uiState.password,
            onValueChange = {
                onEvent(DoctorRegistrationEvent.PasswordChanged(it))
            },
            label = { Text(stringResource(R.string.doctor_registration_password)) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        OutlinedTextField(
            value = uiState.confirmPassword,
            onValueChange = {
                onEvent(DoctorRegistrationEvent.ConfirmPasswordChanged(it))
            },
            label = { Text(stringResource(R.string.doctor_registration_confirm_password)) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.doctor_registration_photo_section_title), style = MaterialTheme.typography.titleMedium)

                Button(
                    onClick = { doctorPhotoLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.doctor_registration_select_photo))
                }

                if (uiState.isDoctorPhotoSelected) {
                    Text(stringResource(R.string.doctor_registration_photo_selected), color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.doctor_registration_nid_section_title), style = MaterialTheme.typography.titleMedium)

                Button(
                    onClick = { nidFrontPhotoLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.doctor_registration_select_nid_front))
                }

                if (uiState.isNidFrontPhotoSelected) {
                    Text(stringResource(R.string.doctor_registration_nid_front_selected), color = MaterialTheme.colorScheme.primary)
                }

                Button(
                    onClick = { nidBackPhotoLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.doctor_registration_select_nid_back))
                }

                if (uiState.isNidBackPhotoSelected) {
                    Text(stringResource(R.string.doctor_registration_nid_back_selected), color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.error?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = { onEvent(DoctorRegistrationEvent.SubmitRegistration) },
            enabled = !uiState.isLoading && uiState.isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.doctor_registration_register_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorRegistrationScreenPreview() {
    MaterialTheme {
        DoctorRegistrationContent(
            uiState = DoctorRegistrationUiState(
                fullName = stringResource(R.string.demo_doctor_name),
                email = stringResource(R.string.demo_doctor_email),
                phone = "1234567890",
                selectedSpecialization = "CARDIOLOGY",
                password = "password123",
                confirmPassword = "password123",
                isFormValid = true
            ),
            onEvent = { },
            onNavigateToDoctorHome = { }
        )
    }
}
