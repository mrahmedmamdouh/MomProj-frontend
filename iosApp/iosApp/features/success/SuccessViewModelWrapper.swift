import SwiftUI
import Shared

@MainActor
class SuccessViewModelWrapper: BaseViewModelWrapper<SuccessUiState, SuccessEffect, SuccessEvent> {
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        let viewModel = DIContainer.shared.getSuccessViewModel()
        super.init(viewModel: viewModel)
        self.navigationManager = navigationManager
    }
    
    @MainActor
    override func handleEffect(_ effect: SuccessEffect) async {
        switch effect {
        case is SuccessEffect.NavigateToHome:
            navigationManager?.navigate(to: .login)
            
        case is SuccessEffect.ShowCelebration:
            break
            
        default:
            break
        }
    }
}
