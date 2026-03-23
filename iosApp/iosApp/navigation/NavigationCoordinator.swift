import SwiftUI
import Shared

class NavigationManager: ObservableObject {
    @Published var currentScreen: AppScreen = .splash
    @Published var navigationPath: [AppScreen] = []
    @Published var toastMessage: String = ""
    @Published var showingToast: Bool = false
    
    func navigate(to screen: AppScreen) {
        DispatchQueue.main.async {
            withAnimation(.easeInOut(duration: 0.3)) {
                if screen == .momDashboard || screen == .doctorDashboard {
                    self.navigationPath.removeAll()
                } else {
                    self.navigationPath.append(self.currentScreen)
                }
                self.currentScreen = screen
            }
        }
    }
    
    func navigateBack() {
        DispatchQueue.main.async {
            if !self.navigationPath.isEmpty {
                self.currentScreen = self.navigationPath.removeLast()
            }
        }
    }
    
    func navigateWithStackClear(to screen: AppScreen) {
        DispatchQueue.main.async {
            withAnimation(.easeInOut(duration: 0.3)) {
                self.navigationPath.removeAll()
                self.currentScreen = screen
            }
        }
    }
    
    func navigateToRoot() {
        DispatchQueue.main.async {
            self.navigationPath.removeAll()
            self.currentScreen = .splash
        }
    }
    
    func navigateToSplash() {
        DispatchQueue.main.async {
            self.currentScreen = .splash
            self.navigationPath.removeAll()
        }
    }
    
    func showToast(_ message: String) {
        DispatchQueue.main.async {
            self.toastMessage = message
            self.showingToast = true
        }
    }
}

struct NavigationCoordinator: View {
    @StateObject private var navigationManager = NavigationManager()
    @StateObject private var globalErrorWrapper = GlobalErrorViewModelWrapper()
    @State private var appStateCloseable: AppStateCloseable? = nil
    @AppStorage("appLanguage") private var appLanguage: String = "system"
    
    var body: some View {
        ZStack {
            currentView
                .environment(\.locale, resolvedLocale())
                .environmentObject(navigationManager)
                .id(appLanguage)
                .onAppear {
                    globalErrorWrapper.startObserving()
                    
                    if appStateCloseable == nil {
                        let manager = KoinHelper.companion.shared.getAppStateManager()
                        appStateCloseable = AppStateBridgeKt.watchAppState(manager: manager) { state in
                            switch state {
                            case "unauthenticated":
                                navigationManager.navigateWithStackClear(to: .login)
                            case "mom":
                                navigationManager.navigateWithStackClear(to: .momDashboard)
                            case "doctor":
                                navigationManager.navigateWithStackClear(to: .doctorDashboard)
                            default:
                                break
                            }
                        }
                    }
                }
                .onDisappear {
                    appStateCloseable?.close()
                    appStateCloseable = nil
                }
                .sheet(isPresented: .constant(globalErrorWrapper.uiState.isVisible)) {
                    GlobalErrorSheetView(
                        viewModel: globalErrorWrapper,
                        onDismiss: {
                            globalErrorWrapper.handleEvent(GlobalErrorEvent.DismissClicked())
                        },
                        onRetry: globalErrorWrapper.uiState.isRetriable ? {
                            globalErrorWrapper.handleEvent(GlobalErrorEvent.RetryClicked())
                        } : nil
                    )
                    .presentationDetents([.medium])
                    .presentationDragIndicator(.visible)
                }
            

        }
    }
    
    @ViewBuilder
    private var currentView: some View {
        switch navigationManager.currentScreen {
        case .splash:
            SplashScreenContainer(navigationManager: navigationManager)
        case .login:
            LoginScreenContainer(navigationManager: navigationManager)
        case .momDashboard:
            MomDashboardScreen()
                .environmentObject(navigationManager)
        case .doctorDashboard:
            DoctorDashboardScreen()
                .environmentObject(navigationManager)
        case .momRegistration:
            MomRegistrationScreenContainer(navigationManager: navigationManager)
        case .doctorRegistration:
            DoctorRegistrationScreenContainer(navigationManager: navigationManager)
        case .momProfile:
            MomProfileScreen()
                .environmentObject(navigationManager)
        case .doctorProfile:
            DoctorProfileScreen()
                .environmentObject(navigationManager)
        case .success:
            SuccessScreenContainer(navigationManager: navigationManager)
        case .store:
            StoreScreen()
                .environmentObject(navigationManager)
        case .cart:
            CartScreen()
                .environmentObject(navigationManager)
        }
    }
}

private extension NavigationCoordinator {
    private func resolvedLocale() -> Locale {
        let languageCode = appLanguage.isEmpty ? "system" : appLanguage
        guard let language = Language(rawValue: languageCode) else {
            return Locale.current
        }
        return language.toLocale()
    }
}

enum AppScreen {
    case splash
    case login
    case momRegistration
    case doctorRegistration
    case success
    case momProfile
    case doctorProfile
    case momDashboard
    case doctorDashboard
    case store
    case cart
}
