import SwiftUI
import Shared

struct LoginScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        LoginScreen(navigationManager: navigationManager)
    }
}

struct LoginScreen: View {
    @ObservedObject private var viewModel: LoginViewModelWrapper
    
    init(navigationManager: NavigationManager) {
        self.viewModel = LoginViewModelWrapper(navigationManager: navigationManager)
    }
    
    var body: some View {
        ScrollView {
            VStack(spacing: 32) {
                VStack(spacing: 8) {
                    Text(LocalizedString.loginWelcomeTitle.localized)
                        .font(.largeTitle)
                        .fontWeight(.bold)
                    
                    Text(LocalizedString.loginSubtitle.localized)
                        .font(.body)
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.top, 40)
                
                VStack(spacing: 16) {
                    TextField(LocalizedString.loginEmailLabel.localized, text: Binding(
                        get: { viewModel.uiState.email },
                        set: { viewModel.handleEvent(LoginEvent.EmailChanged(email: $0)) }
                    ))
                    .textFieldStyle(.roundedBorder)
                    .keyboardType(.emailAddress)
                    .autocapitalization(.none)

                    SecureField(LocalizedString.loginPasswordLabel.localized, text: Binding(
                        get: { viewModel.uiState.password },
                        set: { viewModel.handleEvent(LoginEvent.PasswordChanged(password: $0)) }
                    ))
                    .textFieldStyle(.roundedBorder)
                }
                
                Button(action: {
                    viewModel.handleEvent(LoginEvent.Login())
                }) {
                    HStack {
                        if viewModel.uiState.isLoading {
                            ProgressView()
                                .scaleEffect(0.8)
                                .foregroundColor(.white)
                        }
                        Text(LocalizedString.loginButton.localized)
                            .fontWeight(.medium)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(viewModel.uiState.isFormValid && !viewModel.uiState.isLoading ? Color.accentColor : LocalizedColor.neutralContainer.resolveColor())
                    .foregroundColor(viewModel.uiState.isFormValid && !viewModel.uiState.isLoading ? .white : LocalizedColor.neutral.resolveColor())
                    .cornerRadius(8)
                }
                .disabled(!viewModel.uiState.isFormValid || viewModel.uiState.isLoading)
                
                VStack(spacing: 16) {
                    Text(LocalizedString.loginNewUserPrompt.localized)
                        .font(.body)
                        .foregroundColor(.secondary)
                    
                    HStack(spacing: 12) {
                        Button(action: {
                            viewModel.handleEvent(LoginEvent.NavigateToMomRegistration())
                        }) {
                            Text(LocalizedString.loginRegisterMom.localized)
                                .fontWeight(.medium)
                                .frame(maxWidth: .infinity)
                                .padding()
                                .background(Color.clear)
                                .foregroundColor(.accentColor)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 8)
                                        .stroke(Color.accentColor, lineWidth: 1)
                                )
                        }
                        
                        Button(action: {
                            viewModel.handleEvent(LoginEvent.NavigateToDoctorRegistration())
                        }) {
                            Text(LocalizedString.loginRegisterDoctor.localized)
                                .fontWeight(.medium)
                                .frame(maxWidth: .infinity)
                                .padding()
                                .background(Color.clear)
                                .foregroundColor(.accentColor)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 8)
                                        .stroke(Color.accentColor, lineWidth: 1)
                                )
                        }
                    }
                }
                
                Spacer()
            }
            .padding(.horizontal, 16)
        }
        .navigationBarHidden(true)
        .onAppear {
            viewModel.startObserving()
        }

    }
}

struct LoginScreen_Previews: PreviewProvider {
    static var previews: some View {
        LoginScreen(navigationManager: NavigationManager())
    }
}
