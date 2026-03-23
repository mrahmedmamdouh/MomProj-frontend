import SwiftUI
import Shared

struct DoctorRegistrationScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        DoctorRegistrationScreen(navigationManager: navigationManager)
    }
}

struct DoctorRegistrationScreen: View {
    @ObservedObject private var viewModel: DoctorRegistrationViewModelWrapper
    
    @State private var selectedDoctorPhoto: UIImage?
    @State private var selectedNidFrontPhoto: UIImage?
    @State private var selectedNidBackPhoto: UIImage?
    
    @State private var showDoctorPhotoImagePicker = false
    @State private var showNidFrontImagePicker = false
    @State private var showNidBackImagePicker = false
    @State private var showAlert = false
    @State private var alertMessage = ""
    
    init(navigationManager: NavigationManager) {
        self.viewModel = DoctorRegistrationViewModelWrapper(navigationManager: navigationManager)
    }
    
    private var formFields: some View {
        VStack(spacing: 16) {
            TextField(LocalizedString.doctorRegistrationEmail.localized, text: Binding(
                get: { viewModel.uiState.email },
                set: { viewModel.handleEvent(DoctorRegistrationEvent.EmailChanged(email: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            .keyboardType(.emailAddress)
            .autocapitalization(.none)
            
            SecureField(LocalizedString.doctorRegistrationPassword.localized, text: Binding(
                get: { viewModel.uiState.password },
                set: { viewModel.handleEvent(DoctorRegistrationEvent.PasswordChanged(password: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            SecureField(LocalizedString.doctorRegistrationConfirmPassword.localized, text: Binding(
                get: { viewModel.uiState.confirmPassword },
                set: { viewModel.handleEvent(DoctorRegistrationEvent.ConfirmPasswordChanged(confirmPassword: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            TextField(LocalizedString.doctorRegistrationFullName.localized, text: Binding(
                get: { viewModel.uiState.fullName },
                set: { viewModel.handleEvent(DoctorRegistrationEvent.FullNameChanged(fullName: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            TextField(LocalizedString.doctorRegistrationPhone.localized, text: Binding(
                get: { viewModel.uiState.phone },
                set: { newValue in
                    let filtered = newValue.filter { $0.isNumber }
                    viewModel.handleEvent(DoctorRegistrationEvent.PhoneChanged(phone: filtered))
                }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            .keyboardType(.numberPad)
            
            CustomDropdown(
                selectedValue: viewModel.uiState.selectedSpecialization,
                options: viewModel.uiState.availableSpecializations,
                label: LocalizedString.doctorRegistrationSpecialization.localized,
                onSelectionChanged: { specialization in
                    viewModel.handleEvent(DoctorRegistrationEvent.SpecializationChanged(specialization: specialization))
                },
                displayText: { $0.replacingOccurrences(of: "_", with: " ") }
            )
        }
    }
    
    private var photoUploadButtons: some View {
        VStack(spacing: 12) {
            PhotoUploadButton(
                title: LocalizedString.doctorRegistrationSelectPhoto.localized,
                isSelected: viewModel.uiState.isDoctorPhotoSelected
            ) {
                showDoctorPhotoImagePicker = true
            }
            
            PhotoUploadButton(
                title: LocalizedString.doctorRegistrationSelectNidFront.localized,
                isSelected: viewModel.uiState.isNidFrontPhotoSelected
            ) {
                showNidFrontImagePicker = true
            }
            
            PhotoUploadButton(
                title: LocalizedString.doctorRegistrationSelectNidBack.localized,
                isSelected: viewModel.uiState.isNidBackPhotoSelected
            ) {
                showNidBackImagePicker = true
            }
        }
    }
    
    private var submitButton: some View {
        Button(action: {
            viewModel.handleEvent(DoctorRegistrationEvent.SubmitRegistration())
        }) {
            if viewModel.uiState.isLoading {
                ProgressView()
                    .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    .frame(height: 20)
            } else {
                Text(LocalizedString.doctorRegistrationRegisterButton.localized)
                    .fontWeight(.semibold)
            }
        }
        .frame(maxWidth: .infinity)
        .padding()
        .background(viewModel.uiState.isFormValid ? LocalizedColor.info.resolveColor() : LocalizedColor.neutral.resolveColor())
        .foregroundColor(.white)
        .cornerRadius(10)
        .disabled(!viewModel.uiState.isFormValid || viewModel.uiState.isLoading)
    }
    
    var body: some View {
        mainContent
            .onAppear {
                viewModel.startObserving()
            }
            .onReceive(viewModel.$uiState) { state in
                if let errorMessage = state.error {
                    alertMessage = errorMessage
                    showAlert = true
                }
            }
            .alert(LocalizedString.commonError.localized, isPresented: $showAlert) {
                Button(LocalizedString.commonOk.localized) {
                    showAlert = false
                }
            } message: {
                Text(alertMessage)
            }
            .modifier(DoctorImagePickerModifier(
                showDoctorPhotoImagePicker: $showDoctorPhotoImagePicker,
                showNidFrontImagePicker: $showNidFrontImagePicker,
                showNidBackImagePicker: $showNidBackImagePicker,
                selectedDoctorPhoto: $selectedDoctorPhoto,
                selectedNidFrontPhoto: $selectedNidFrontPhoto,
                selectedNidBackPhoto: $selectedNidBackPhoto
            ))
            .modifier(DoctorPhotoUploadModifier(
                selectedDoctorPhoto: $selectedDoctorPhoto,
                selectedNidFrontPhoto: $selectedNidFrontPhoto,
                selectedNidBackPhoto: $selectedNidBackPhoto,
                viewModel: viewModel
            ))
    }
    
    private var mainContent: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 20) {
                    Text(LocalizedString.doctorRegistrationTitle.localized)
                        .font(.largeTitle)
                        .fontWeight(.bold)
                        .padding(.top)
                    
                    VStack(spacing: 16) {
                        formFields
                        photoUploadButtons
                        submitButton
                    }
                    .padding(.horizontal)
                }
            }
        }
    }
}

struct DoctorPhotoUploadButton: View {
    let title: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack {
                Image(systemName: isSelected ? LocalizedIcon.success.resolveSystemName() : LocalizedIcon.camera.resolveSystemName())
                    .foregroundColor(isSelected ? LocalizedColor.success.resolveColor() : LocalizedColor.info.resolveColor())
                Text(title)
                    .foregroundColor(isSelected ? LocalizedColor.success.resolveColor() : LocalizedColor.info.resolveColor())
                Spacer()
            }
            .padding()
            .background(LocalizedColor.neutral.resolveColor().opacity(0.1))
            .cornerRadius(8)
            .overlay(
                RoundedRectangle(cornerRadius: 8)
                    .stroke(isSelected ? LocalizedColor.success.resolveColor() : LocalizedColor.info.resolveColor(), lineWidth: 1)
            )
        }
    }
}

struct DoctorImagePickerModifier: ViewModifier {
    @Binding var showDoctorPhotoImagePicker: Bool
    @Binding var showNidFrontImagePicker: Bool
    @Binding var showNidBackImagePicker: Bool
    @Binding var selectedDoctorPhoto: UIImage?
    @Binding var selectedNidFrontPhoto: UIImage?
    @Binding var selectedNidBackPhoto: UIImage?
    
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showDoctorPhotoImagePicker) {
                ImagePicker(selectedImage: $selectedDoctorPhoto, isPresented: $showDoctorPhotoImagePicker)
            }
            .sheet(isPresented: $showNidFrontImagePicker) {
                ImagePicker(selectedImage: $selectedNidFrontPhoto, isPresented: $showNidFrontImagePicker)
            }
            .sheet(isPresented: $showNidBackImagePicker) {
                ImagePicker(selectedImage: $selectedNidBackPhoto, isPresented: $showNidBackImagePicker)
            }
    }
}

struct DoctorPhotoUploadModifier: ViewModifier {
    @Binding var selectedDoctorPhoto: UIImage?
    @Binding var selectedNidFrontPhoto: UIImage?
    @Binding var selectedNidBackPhoto: UIImage?
    let viewModel: DoctorRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .onChange(of: selectedDoctorPhoto) { photo in
                if let image = photo {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(DoctorRegistrationEvent.DoctorPhotoSelected(photoUrl: base64String))
                }
            }
            .onChange(of: selectedNidFrontPhoto) { photo in
                if let image = photo {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(DoctorRegistrationEvent.NidFrontPhotoSelected(photoUrl: base64String))
                }
            }
            .onChange(of: selectedNidBackPhoto) { photo in
                if let image = photo {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(DoctorRegistrationEvent.NidBackPhotoSelected(photoUrl: base64String))
                }
            }
    }
}

struct DoctorRegistrationScreen_Previews: PreviewProvider {
    static var previews: some View {
        DoctorRegistrationScreen(navigationManager: NavigationManager())
    }
}
