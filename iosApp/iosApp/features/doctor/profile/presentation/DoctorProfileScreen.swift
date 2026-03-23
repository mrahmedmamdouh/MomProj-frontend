import SwiftUI
import Shared

struct DoctorProfileScreen: View {
    @StateObject private var viewModel = DoctorProfileViewModelWrapper()
    @EnvironmentObject private var navigationManager: NavigationManager
    @State private var showImagePicker = false
    @State private var selectedImage: UIImage? = nil

    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 16) {
                    if viewModel.uiState.isLoading {
                        ProgressView()
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                    } else {
                        VStack(spacing: 16) {
                            HStack(alignment: .center, spacing: 16) {
                                if let base64 = viewModel.uiState.selectedPhotoBase64, viewModel.uiState.isPhotoChanged, let uiImage = decodeBase64Image(base64) {
                                    Image(uiImage: uiImage)
                                        .resizable()
                                        .scaledToFill()
                                        .frame(width: 80, height: 80)
                                        .clipShape(Circle())
                                        .onTapGesture {
                                            showImagePicker = true
                                        }
                                } else {
                                    ProfileImageView(
                                        imageUrl: viewModel.uiState.photoUrl.isEmpty ? nil : viewModel.uiState.photoUrl,
                                        userInitials: extractUserInitials(from: viewModel.uiState.fullName),
                                        size: 80
                                    ) {
                                        showImagePicker = true
                                    }
                                }
                                if viewModel.uiState.isEditing {
                                    Button(LocalizedString.doctorProfileChangePhoto.localized) { showImagePicker = true }
                                }
                            }

                            DoctorProfileTextField(
                                label: LocalizedString.doctorProfileFullName.localized,
                                text: Binding(
                                    get: { viewModel.uiState.fullName },
                                    set: { viewModel.handleEvent(DoctorProfileEvent.FullNameChanged(name: $0)) }
                                ),
                                isEnabled: viewModel.uiState.isEditing
                            )

                            DoctorProfileTextField(
                                label: LocalizedString.doctorProfileEmail.localized,
                                text: Binding(
                                    get: { viewModel.uiState.email },
                                    set: { _ in }
                                ),
                                keyboardType: .emailAddress,
                                isEnabled: false
                            )

                            DoctorProfileTextField(
                                label: LocalizedString.doctorProfilePhone.localized,
                                text: Binding(
                                    get: { viewModel.uiState.phone },
                                    set: { viewModel.handleEvent(DoctorProfileEvent.PhoneChanged(phone: $0)) }
                                ),
                                keyboardType: .phonePad,
                                isEnabled: viewModel.uiState.isEditing
                            )

                            CustomDropdown(
                                selectedValue: viewModel.uiState.availableSpecializations.first { $0.key == viewModel.uiState.specialization },
                                options: viewModel.uiState.availableSpecializations,
                                label: LocalizedString.doctorProfileSpecialization.localized,
                                onSelectionChanged: { option in
                                    if let option = option {
                                        viewModel.handleEvent(DoctorProfileEvent.SpecializationChanged(specialization: option.key))
                                    }
                                },
                                displayText: { $0?.displayNameKey ?? "" }
                            )
                            .disabled(!viewModel.uiState.isEditing)

                            DoctorProfileTextField(
                                label: LocalizedString.doctorProfileLicenseNumber.localized,
                                text: Binding(
                                    get: { viewModel.uiState.licenseNumber },
                                    set: { viewModel.handleEvent(DoctorProfileEvent.LicenseNumberChanged(licenseNumber: $0)) }
                                ),
                                isEnabled: viewModel.uiState.isEditing
                            )
                        }
                        .padding()
                    }
                }
            }
            .navigationTitle(LocalizedString.doctorProfileTitle.localized)
            .navigationBarTitleDisplayMode(.large)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(LocalizedString.commonBackButton.localized) {
                        viewModel.handleEvent(DoctorProfileEvent.NavigateBack())
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    if viewModel.uiState.isEditing {
                        HStack {
                            Button(LocalizedString.commonCancel.localized) {
                                viewModel.handleEvent(DoctorProfileEvent.CancelEdit())
                            }
                            .foregroundColor(LocalizedColor.errorSystemColor.resolveColor())
                            
                            Button(action: {
                                viewModel.handleEvent(DoctorProfileEvent.SaveProfile())
                            }) {
                                if viewModel.uiState.isLoading {
                                    ProgressView()
                                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                        .frame(height: 20)
                                } else {
                                    Text(LocalizedString.doctorProfileSave.localized)
                                }
                            }
                            .disabled(viewModel.uiState.isLoading)
                        }
                    } else {
                        Button(LocalizedString.doctorProfileEdit.localized) {
                            viewModel.handleEvent(DoctorProfileEvent.EditProfile())
                        }
                    }
                }
            }
            .sheet(isPresented: $showImagePicker) {
                ImagePicker(selectedImage: $selectedImage, isPresented: $showImagePicker)
                    .onDisappear {
                        if let image = selectedImage {
                            if let base64 = RegistrationUtils.convertImageToBase64(image: image) as String? {
                                viewModel.handleEvent(DoctorProfileEvent.PhotoSelected(base64Data: base64))
                            }
                        }
                    }
            }
        }
        .onAppear {
            viewModel.setNavigationManager(navigationManager)
            viewModel.startObserving()
            viewModel.handleEvent(DoctorProfileEvent.LoadProfile())
        }
    }
}

private func decodeBase64Image(_ base64: String) -> UIImage? {
    let parts = base64.split(separator: ",", maxSplits: 1, omittingEmptySubsequences: true)
    let raw = parts.count == 2 ? String(parts[1]) : base64
    if let data = Data(base64Encoded: raw) {
        return UIImage(data: data)
    }
    return nil
}

struct DoctorProfileTextField: View {
    let label: String
    @Binding var text: String
    var keyboardType: UIKeyboardType = .default
    var isEnabled: Bool = true
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(label)
                .font(.caption)
                .foregroundColor(.secondary)
            
            TextField(label, text: $text)
                .textFieldStyle(RoundedBorderTextFieldStyle())
                .keyboardType(keyboardType)
                .disabled(!isEnabled)
        }
    }
}