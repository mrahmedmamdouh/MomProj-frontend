package com.evelolvetech.momproj.features.mom.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.shared.components.CustomDropdown
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.features.mom.profile.presentation.MaritalStatusOption
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import androidx.core.content.FileProvider
import com.evelolvetech.momproj.services.PhotoUploadService
import com.evelolvetech.momproj.shared.components.ProfileImage
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileEffect
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileEvent
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomProfileScreen(
    viewModel: MomProfileViewModel,
    onNavigateBack: () -> Unit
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
                base64Data?.let { data -> viewModel.handleEvent(MomProfileEvent.PhotoSelected(data)) }
            }
        }
    }
    
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            scope.launch {
                val base64Data = photoUploadService.convertUriToBase64(tempImageUri!!)
                base64Data?.let { data -> viewModel.handleEvent(MomProfileEvent.PhotoSelected(data)) }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleEvent(MomProfileEvent.LoadProfile)
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MomProfileEffect.NavigateBack -> {
                    onNavigateBack()
                }

                is MomProfileEffect.ShowToast -> {

                }

                is MomProfileEffect.OpenGallery -> {
                    getContentLauncher.launch("image/*")
                }

                is MomProfileEffect.OpenCamera -> {
                    val tempFile = File.createTempFile("camera_", ".jpg", context.cacheDir)
                    tempImageUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.provider",
                        tempFile
                    )
                    takePictureLauncher.launch(tempImageUri!!)
                }

                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mom_profile_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button)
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
                            viewModel.handleEvent(MomProfileEvent.RequestPhotoChange)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(16.dp))
                if (state.isEditing) {
                    TextButton(onClick = { viewModel.handleEvent(MomProfileEvent.RequestPhotoChange) }) {
                        Text(stringResource(R.string.mom_profile_change_photo))
                    }
                }
            }

            ProfileField(
                label = stringResource(R.string.mom_profile_full_name),
                value = state.fullName,
                onValueChange = { value ->
                    viewModel.handleEvent(MomProfileEvent.FullNameChanged(value))
                },
                enabled = state.isEditing
            )

            ProfileField(
                label = stringResource(R.string.mom_profile_email),
                value = state.email,
                onValueChange = { value ->
                    viewModel.handleEvent(MomProfileEvent.EmailChanged(value))
                },
                keyboardType = KeyboardType.Email,
                enabled = state.isEditing
            )

            ProfileField(
                label = stringResource(R.string.mom_profile_phone),
                value = state.phone,
                onValueChange = { value ->
                    viewModel.handleEvent(MomProfileEvent.PhoneChanged(value))
                },
                keyboardType = KeyboardType.Phone,
                enabled = state.isEditing
            )

            CustomDropdown(
                modifier = Modifier.fillMaxWidth(),
                selectedValue = state.availableMaritalStatusOptions.find { it.value == state.maritalStatus } 
                    ?: state.availableMaritalStatusOptions.firstOrNull(),
                options = state.availableMaritalStatusOptions,
                label = stringResource(R.string.mom_profile_marital_status),
                onSelectionChanged = { option ->
                    option?.let { viewModel.handleEvent(MomProfileEvent.MaritalStatusChanged(it.value)) }
                },
                displayText = { it?.displayName ?: "" },
                enabled = state.isEditing
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isEditing) {
                Button(
                    onClick = {
                        viewModel.handleEvent(MomProfileEvent.SaveProfile)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.mom_profile_saving_text))
                        }
                    } else {
                        Text(stringResource(R.string.mom_profile_save))
                    }
                }

                Button(
                    onClick = {
                        viewModel.handleEvent(MomProfileEvent.CancelEdit)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.mom_profile_cancel))
                }
            } else {
                Button(
                    onClick = {
                        viewModel.handleEvent(MomProfileEvent.EditProfile)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.mom_profile_edit))
                }
            }
        }
    }

    if (state.showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.handleEvent(MomProfileEvent.DismissPhotoDialog) },
            title = { Text(stringResource(R.string.mom_profile_select_photo_title)) },
            text = { Text(stringResource(R.string.mom_profile_select_photo_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.handleEvent(MomProfileEvent.DismissPhotoDialog)
                        getContentLauncher.launch("image/*")
                    }
                ) {
                    Text(stringResource(R.string.mom_profile_gallery_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.handleEvent(MomProfileEvent.DismissPhotoDialog)
                        val tempFile = File.createTempFile("camera_", ".jpg", context.cacheDir)
                        tempImageUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            tempFile
                        )
                        takePictureLauncher.launch(tempImageUri!!)
                    }
                ) {
                    Text(stringResource(R.string.mom_profile_camera_button))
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
