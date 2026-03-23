import SwiftUI
import Shared

@MainActor
class SplashViewModelWrapper: BaseViewModelWrapper<SplashUiState, SplashEffect, SplashEvent> {
    
    var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        let viewModel = DIContainer.shared.getSplashViewModel()
        super.init(viewModel: viewModel)
        self.navigationManager = navigationManager
    }
    
    @MainActor
    override func handleEffect(_ effect: SplashEffect) async {
        switch effect {
        case is SplashEffect.NavigateToLogin:
            navigationManager?.navigate(to: .login)
        case is SplashEffect.NavigateToMomDashboard:
            navigationManager?.navigateWithStackClear(to: .momDashboard)
        case is SplashEffect.NavigateToDoctorDashboard:
            navigationManager?.navigateWithStackClear(to: .doctorDashboard)
        default:
            break
        }
    }
}