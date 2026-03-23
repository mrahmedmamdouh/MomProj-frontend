import SwiftUI
import Shared

@MainActor
class LoginViewModelWrapper: BaseViewModelWrapper<LoginUiState, LoginEffect, LoginEvent> {
    
    private let navigationManager: NavigationManager
    
    init(navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
        let viewModel = DIContainer.shared.getLoginViewModel()
        super.init(viewModel: viewModel)
    }
    
    @MainActor
    override func handleEffect(_ effect: LoginEffect) async {
        if effect is LoginEffect.NavigateToMomRegistration {
            navigationManager.navigate(to: .momRegistration)
        } else if effect is LoginEffect.NavigateToDoctorRegistration {
            navigationManager.navigate(to: .doctorRegistration)
        } else if effect is LoginEffect.NavigateToMomDashboard {
            navigationManager.navigateWithStackClear(to: .momDashboard)
        } else if effect is LoginEffect.NavigateToDoctorDashboard {
            navigationManager.navigateWithStackClear(to: .doctorDashboard)
        }
    }
}
