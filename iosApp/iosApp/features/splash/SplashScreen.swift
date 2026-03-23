import SwiftUI
import Shared

struct SplashScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        SplashScreen(navigationManager: navigationManager)
    }
}

struct SplashScreen: View {
    @StateObject private var viewModel: SplashViewModelWrapper
    @State private var didTriggerAuthCheck = false
    
    init(navigationManager: NavigationManager) {
        self._viewModel = StateObject(wrappedValue: SplashViewModelWrapper(navigationManager: navigationManager))
    }
    
    var body: some View {
        ZStack {
            LocalizedColor.mdThemeLightBackground.resolveColor()
                .ignoresSafeArea()
            
            VStack(spacing: 24) {
                Image(systemName: LocalizedIcon.heart.resolveSystemName())
                    .font(.system(size: 120))
                    .foregroundColor(.accentColor)
                
                Text(LocalizedString.splashTitle.localized)
                    .font(.largeTitle)
                    .fontWeight(.bold)
                    .foregroundColor(.accentColor)
                    .multilineTextAlignment(.center)
                
                if viewModel.uiState.isLoading {
                    VStack(spacing: 16) {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .accentColor))
                            .scaleEffect(1.2)
                        
                        Text(LocalizedString.splashInitializing.localized)
                            .font(.body)
                            .foregroundColor(.secondary)
                    }
                }
            }
            .padding()
        }
        .navigationBarHidden(true)
        .onAppear {
            viewModel.startObserving()
            viewModel.handleEvent(SplashEvent.Initialize())
            if !didTriggerAuthCheck {
                didTriggerAuthCheck = true
                let appStateManager = KoinHelper.companion.shared.getAppStateManager()
                Task {
                    try? await appStateManager.checkAuthenticationState()
                }
            }
        }
    }
}

struct SplashScreen_Previews: PreviewProvider {
    static var previews: some View {
        SplashScreen(navigationManager: NavigationManager())
    }
}