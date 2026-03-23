import SwiftUI
import Shared

@MainActor
class DoctorRegistrationViewModelWrapper: BaseViewModelWrapper<DoctorRegistrationUiState, DoctorRegistrationEffect, DoctorRegistrationEvent> {
    
    private let navigationManager: NavigationManager
    
    init(navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
        let viewModel = DIContainer.shared.getDoctorRegistrationViewModel()
        super.init(viewModel: viewModel)
    }
    
    @MainActor
    override func handleEffect(_ effect: DoctorRegistrationEffect) async {
        if effect is DoctorRegistrationEffect.NavigateToSuccess {
            navigationManager.navigate(to: .success)
        } else if effect is DoctorRegistrationEffect.NavigateToDoctorHome {
            navigationManager.navigate(to: .doctorDashboard)
        }
    }
}
