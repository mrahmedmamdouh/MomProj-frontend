import SwiftUI
import Shared

struct MomRegistrationScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        MomRegistrationScreen(navigationManager: navigationManager)
    }
}

import SwiftUI
import Shared

struct MomRegistrationScreen: View {
    @StateObject private var viewModel: MomRegistrationViewModelWrapper
    @State private var showMomPhotoImagePicker = false
    @State private var showNidFrontImagePicker = false
    @State private var showNidBackImagePicker = false
    @State private var selectedMomPhoto: UIImage?
    @State private var selectedNidFrontPhoto: UIImage?
    @State private var selectedNidBackPhoto: UIImage?
    @State private var showAlert = false
    @State private var alertMessage = ""
    
    init(navigationManager: NavigationManager) {
        self._viewModel = StateObject(wrappedValue: MomRegistrationViewModelWrapper(navigationManager: navigationManager))
    }
    
    private var formFields: some View {
        VStack(spacing: 16) {
            TextField(LocalizedString.momRegistrationEmail.localized, text: Binding(
                get: { viewModel.uiState.email },
                set: { viewModel.handleEvent(MomRegistrationEvent.EmailChanged(email: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            .keyboardType(.emailAddress)
            .autocapitalization(.none)
            
            SecureField(LocalizedString.momRegistrationPassword.localized, text: Binding(
                get: { viewModel.uiState.password },
                set: { viewModel.handleEvent(MomRegistrationEvent.PasswordChanged(password: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            SecureField(LocalizedString.momRegistrationConfirmPassword.localized, text: Binding(
                get: { viewModel.uiState.confirmPassword },
                set: { viewModel.handleEvent(MomRegistrationEvent.ConfirmPasswordChanged(confirmPassword: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            TextField(LocalizedString.momRegistrationFullName.localized, text: Binding(
                get: { viewModel.uiState.fullName },
                set: { viewModel.handleEvent(MomRegistrationEvent.FullNameChanged(fullName: $0)) }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            
            TextField(LocalizedString.momRegistrationPhone.localized, text: Binding(
                get: { viewModel.uiState.phone },
                set: { newValue in
                    let filtered = newValue.filter { $0.isNumber }
                    viewModel.handleEvent(MomRegistrationEvent.PhoneChanged(phone: filtered))
                }
            ))
            .textFieldStyle(RoundedBorderTextFieldStyle())
            .keyboardType(.numberPad)
        }
    }
    
    private var maritalStatusSelector: some View {
        CustomDropdown(
            selectedValue: viewModel.uiState.maritalStatus,
            options: [.single, .married, .divorced, .widowed],
            label: LocalizedString.momRegistrationMaritalStatus.localized,
            onSelectionChanged: { status in
                viewModel.handleEvent(MomRegistrationEvent.MaritalStatusChanged(maritalStatus: status))
            },
            displayText: { $0.name }
        )
    }
    
    private var photoUploadButtons: some View {
        VStack(spacing: 12) {
            PhotoUploadButton(
                title: LocalizedString.momRegistrationSelectPhoto.localized,
                isSelected: viewModel.uiState.isMomPhotoSelected
            ) {
                showMomPhotoImagePicker = true
            }
            
            PhotoUploadButton(
                title: LocalizedString.momRegistrationSelectNidFront.localized,
                isSelected: viewModel.uiState.isNidFrontPhotoSelected
            ) {
                showNidFrontImagePicker = true
            }
            
            PhotoUploadButton(
                title: LocalizedString.momRegistrationSelectNidBack.localized,
                isSelected: viewModel.uiState.isNidBackPhotoSelected
            ) {
                showNidBackImagePicker = true
            }
        }
    }
    
    private var submitButton: some View {
        Button(action: {
            viewModel.handleEvent(MomRegistrationEvent.SubmitRegistration())
        }) {
            if viewModel.uiState.isLoading {
                ProgressView()
                    .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    .frame(height: 20)
            } else {
                Text(LocalizedString.momRegistrationRegisterButton.localized)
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
            .modifier(ImagePickerModifier(
                showMomPhotoImagePicker: $showMomPhotoImagePicker,
                showNidFrontImagePicker: $showNidFrontImagePicker,
                showNidBackImagePicker: $showNidBackImagePicker,
                selectedMomPhoto: $selectedMomPhoto,
                selectedNidFrontPhoto: $selectedNidFrontPhoto,
                selectedNidBackPhoto: $selectedNidBackPhoto
            ))
            .modifier(PhotoUploadModifier(
                selectedMomPhoto: $selectedMomPhoto,
                selectedNidFrontPhoto: $selectedNidFrontPhoto,
                selectedNidBackPhoto: $selectedNidBackPhoto,
                viewModel: viewModel
            ))
    }
    
    private var mainContent: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 20) {
                                        Text(LocalizedString.momRegistrationTitle.localized)
                        .font(.largeTitle)
                        .fontWeight(.bold)
                        .padding(.top)
                    
                    VStack(spacing: 16) {
                        formFields
                        maritalStatusSelector
                        photoUploadButtons
                        submitButton
                    }
                    .padding(.horizontal)
                }
            }
        }
    }
}

struct PhotoUploadButton: View {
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

struct ImagePickerModifier: ViewModifier {
    @Binding var showMomPhotoImagePicker: Bool
    @Binding var showNidFrontImagePicker: Bool
    @Binding var showNidBackImagePicker: Bool
    @Binding var selectedMomPhoto: UIImage?
    @Binding var selectedNidFrontPhoto: UIImage?
    @Binding var selectedNidBackPhoto: UIImage?
    
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showMomPhotoImagePicker) {
                ImagePicker(selectedImage: $selectedMomPhoto, isPresented: $showMomPhotoImagePicker)
            }
            .sheet(isPresented: $showNidFrontImagePicker) {
                ImagePicker(selectedImage: $selectedNidFrontPhoto, isPresented: $showNidFrontImagePicker)
            }
            .sheet(isPresented: $showNidBackImagePicker) {
                ImagePicker(selectedImage: $selectedNidBackPhoto, isPresented: $showNidBackImagePicker)
            }
    }
}

struct PhotoUploadModifier: ViewModifier {
    @Binding var selectedMomPhoto: UIImage?
    @Binding var selectedNidFrontPhoto: UIImage?
    @Binding var selectedNidBackPhoto: UIImage?
    let viewModel: MomRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .modifier(MomPhotoUploadModifier(selectedMomPhoto: $selectedMomPhoto, viewModel: viewModel))
            .modifier(NidFrontPhotoUploadModifier(selectedNidFrontPhoto: $selectedNidFrontPhoto, viewModel: viewModel))
            .modifier(NidBackPhotoUploadModifier(selectedNidBackPhoto: $selectedNidBackPhoto, viewModel: viewModel))
    }
}

struct MomPhotoUploadModifier: ViewModifier {
    @Binding var selectedMomPhoto: UIImage?
    let viewModel: MomRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .onChange(of: selectedMomPhoto) { image in
                if let image = image {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(MomRegistrationEvent.MomPhotoSelected(photoUrl: base64String))
                }
            }
    }
}

struct NidFrontPhotoUploadModifier: ViewModifier {
    @Binding var selectedNidFrontPhoto: UIImage?
    let viewModel: MomRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .onChange(of: selectedNidFrontPhoto) { image in
                if let image = image {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(MomRegistrationEvent.NidFrontPhotoSelected(photoUrl: base64String))
                }
            }
    }
}

struct NidBackPhotoUploadModifier: ViewModifier {
    @Binding var selectedNidBackPhoto: UIImage?
    let viewModel: MomRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .onChange(of: selectedNidBackPhoto) { image in
                if let image = image {
                    let base64String = RegistrationUtils.convertImageToBase64(image: image)
                    viewModel.handleEvent(MomRegistrationEvent.NidBackPhotoSelected(photoUrl: base64String))
                }
            }
    }
}

struct MomRegistrationScreen_Previews: PreviewProvider {
    static var previews: some View {
        MomRegistrationScreen(navigationManager: NavigationManager())
    }
}
