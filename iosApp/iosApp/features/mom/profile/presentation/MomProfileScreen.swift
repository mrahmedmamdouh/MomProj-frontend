import SwiftUI
import Shared

struct ProfileScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        MomProfileScreen()
    }
}

struct MomProfileScreen: View {
    @StateObject private var viewModel = MomProfileViewModelWrapper()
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
                                    Button(LocalizedString.momProfileChangePhoto.localized) { showImagePicker = true }
                                }
                            }

                            MomProfileTextField(
                                label: LocalizedString.momProfileFullName.localized,
                                text: Binding(
                                    get: { viewModel.uiState.fullName },
                                    set: { viewModel.handleEvent(MomProfileEvent.FullNameChanged(name: $0)) }
                                ),
                                isEnabled: viewModel.uiState.isEditing
                            )
                            
                            MomProfileTextField(
                                label: LocalizedString.momProfileEmail.localized,
                                text: Binding(
                                    get: { viewModel.uiState.email },
                                    set: { viewModel.handleEvent(MomProfileEvent.EmailChanged(email: $0)) }
                                ),
                                keyboardType: .emailAddress,
                                isEnabled: viewModel.uiState.isEditing
                            )
                            
                            MomProfileTextField(
                                label: LocalizedString.momProfilePhone.localized,
                                text: Binding(
                                    get: { viewModel.uiState.phone },
                                    set: { viewModel.handleEvent(MomProfileEvent.PhoneChanged(phone: $0)) }
                                ),
                                keyboardType: .phonePad,
                                isEnabled: viewModel.uiState.isEditing
                            )
                            
                            CustomDropdown(
                                selectedValue: viewModel.uiState.availableMaritalStatusOptions.first { $0.value == viewModel.uiState.maritalStatus },
                                options: viewModel.uiState.availableMaritalStatusOptions,
                                label: LocalizedString.momProfileMaritalStatus.localized,
                                onSelectionChanged: { option in
                                    if let option = option {
                                        viewModel.handleEvent(MomProfileEvent.MaritalStatusChanged(status: option.value))
                                    }
                                },
                                displayText: { $0?.displayName ?? "" }
                            )
                            .disabled(!viewModel.uiState.isEditing)
                            
                        }
                        .padding()
                    }
                    
                    
                }
            }
            .navigationTitle(LocalizedString.momProfileTitle.localized)
            .navigationBarTitleDisplayMode(.large)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(LocalizedString.commonBackButton.localized) {
                        viewModel.handleEvent(MomProfileEvent.NavigateBack())
                    }
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    if viewModel.uiState.isEditing {
                        HStack {
                            Button(LocalizedString.momProfileCancel.localized) {
                                viewModel.handleEvent(MomProfileEvent.CancelEdit())
                                selectedImage = nil
                            }
                            .disabled(viewModel.uiState.isLoading)

                            Button(action: {
                                viewModel.handleEvent(MomProfileEvent.SaveProfile())
                            }) {
                                if viewModel.uiState.isLoading {
                                    ProgressView()
                                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                        .frame(height: 20)
                                } else {
                                    Text(LocalizedString.momProfileSave.localized)
                                }
                            }
                            .disabled(viewModel.uiState.isLoading)
                        }
                    } else {
                        Button(LocalizedString.momProfileEdit.localized) {
                            viewModel.handleEvent(MomProfileEvent.EditProfile())
                        }
                        .disabled(viewModel.uiState.isLoading)
                    }
                }
            }
        }
        .onAppear {
            viewModel.setNavigationManager(navigationManager)
            viewModel.startObserving()
            viewModel.handleEvent(MomProfileEvent.LoadProfile())
        }
        .sheet(isPresented: $showImagePicker) {
            ImagePicker(selectedImage: $selectedImage, isPresented: $showImagePicker)
                .onDisappear {
                    if let image = selectedImage {
                        let base64 = RegistrationUtils.convertImageToBase64(image: image)
                        viewModel.handleEvent(MomProfileEvent.PhotoSelected(base64Data: base64))
                    }
                }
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

struct MomProfileTextField: View {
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
