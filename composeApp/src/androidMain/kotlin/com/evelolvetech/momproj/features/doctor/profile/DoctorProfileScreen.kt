package com.evelolvetech.momproj.features.doctor.profile

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import com.evelolvetech.momproj.services.PhotoUploadService
import com.evelolvetech.momproj.shared.components.ProfileImage
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

import com.evelolvetech.momproj.shared.components.CustomDropdown
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileEffect
import com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileEvent
import com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: DoctorProfileViewModel = koinInject()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val photoUploadService = remember { PhotoUploadService.getInstance(context) }
    val scope = rememberCoroutineScope()
    
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    val getContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                val base64Data = photoUploadService.convertUriToBase64(it)
                base64Data?.let { data -> viewModel.handleEvent(DoctorProfileEvent.PhotoSelected(data)) }
            }
        }
    }
    
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            scope.launch {
                val base64Data = photoUploadService.convertUriToBase64(tempImageUri!!)
                base64Data?.let { data -> viewModel.handleEvent(DoctorProfileEvent.PhotoSelected(data)) }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleEvent(DoctorProfileEvent.LoadProfile)
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DoctorProfileEffect.NavigateBack -> {
                    onNavigateBack()
                }

                is DoctorProfileEffect.ShowToast -> {

                }

                is DoctorProfileEffect.OpenGallery -> {
                    getContentLauncher.launch("image/*")
                }

                is DoctorProfileEffect.OpenCamera -> {
                    val tempFile = File.createTempFile("camera_", ".jpg", context.cacheDir)
                    val tempUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.provider",
                        tempFile
                    )
                    takePictureLauncher.launch(tempUri)
                }

                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.doctor_profile_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back_button)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileImage(
                    modifier = Modifier,
                    imageUrl = if (state.isPhotoChanged && state.selectedPhotoBase64 != null) state.selectedPhotoBase64 else state.photoUrl,
                    userInitials = state.fullName.take(2).uppercase(),
                    size = 80,
                    onImageClick = {
                        if (state.isEditing) {
                            viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(16.dp))
                if (state.isEditing) {
                    TextButton(onClick = { viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange) }) {
                        Text(stringResource(R.string.doctor_profile_change_photo))
                    }
                }
            }

            ProfileField(
                label = stringResource(R.string.doctor_profile_full_name),
                value = state.fullName,
                onValueChange = { value ->
                    viewModel.handleEvent(DoctorProfileEvent.FullNameChanged(value))
                },
                enabled = state.isEditing
            )

            ProfileField(
                label = stringResource(R.string.doctor_profile_email),
                value = state.email,
                onValueChange = { value ->
                    viewModel.handleEvent(DoctorProfileEvent.EmailChanged(value))
                },
                keyboardType = KeyboardType.Email,
                enabled = state.isEditing
            )

            ProfileField(
                label = stringResource(R.string.doctor_profile_phone),
                value = state.phone,
                onValueChange = { value ->
                    viewModel.handleEvent(DoctorProfileEvent.PhoneChanged(value))
                },
                keyboardType = KeyboardType.Phone,
                enabled = state.isEditing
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
                selectedValue = state.specialization,
                options = state.availableSpecializations.map { it.key },
                label = stringResource(R.string.doctor_profile_specialization),
                onSelectionChanged = { value ->
                    viewModel.handleEvent(DoctorProfileEvent.SpecializationChanged(value))
                },
                displayText = { value ->
                    specializationDisplayNames[value] ?: value
                },
                enabled = state.isEditing
            )

            ProfileField(
                label = stringResource(R.string.doctor_profile_license_number),
                value = state.licenseNumber,
                onValueChange = { value ->
                    viewModel.handleEvent(DoctorProfileEvent.LicenseNumberChanged(value))
                },
                enabled = state.isEditing
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isEditing) {
                Button(
                    onClick = {
                        viewModel.handleEvent(DoctorProfileEvent.SaveProfile)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.doctor_profile_saving_text))
                        }
                    } else {
                        Text(stringResource(R.string.common_save))
                    }
                }

                Button(
                    onClick = {
                        viewModel.handleEvent(DoctorProfileEvent.CancelEdit)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            } else {
                Button(
                    onClick = {
                        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.doctor_profile_edit))
                }
            }
        }
    }

    if (state.showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.handleEvent(DoctorProfileEvent.DismissPhotoDialog) },
            title = { Text(stringResource(R.string.doctor_profile_select_photo_title)) },
            text = { Text(stringResource(R.string.doctor_profile_select_photo_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.handleEvent(DoctorProfileEvent.DismissPhotoDialog)
                        getContentLauncher.launch("image/*")
                    }
                ) {
                    Text(stringResource(R.string.doctor_profile_gallery_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.handleEvent(DoctorProfileEvent.DismissPhotoDialog)
                        val tempFile = File.createTempFile("camera_", ".jpg", context.cacheDir)
                        tempImageUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            tempFile
                        )
                        takePictureLauncher.launch(tempImageUri!!)
                    }
                ) {
                    Text(stringResource(R.string.doctor_profile_camera_button))
                }
            }
        )
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        enabled = enabled
    )
}