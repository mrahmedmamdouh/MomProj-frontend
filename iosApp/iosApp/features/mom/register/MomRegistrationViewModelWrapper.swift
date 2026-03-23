import SwiftUI
import Shared

@MainActor
class MomRegistrationViewModelWrapper: BaseViewModelWrapper<MomRegistrationUiState, MomRegistrationEffect, MomRegistrationEvent> {
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        let viewModel = DIContainer.shared.getMomRegistrationViewModel()
        super.init(viewModel: viewModel)
        self.navigationManager = navigationManager
    }
    
        @MainActor
    override func handleEffect(_ effect: MomRegistrationEffect) async {
        switch effect {
        case is MomRegistrationEffect.NavigateToSuccess:
            navigationManager?.navigate(to: .success)
        case is MomRegistrationEffect.NavigateToMomHome:
            navigationManager?.navigate(to: .momDashboard)
        default:
            break
        }
    }
    
    override func handleEvent(_ event: MomRegistrationEvent) {
        super.handleEvent(event)
    }
}
