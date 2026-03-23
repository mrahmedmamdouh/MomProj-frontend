import SwiftUI
import Shared

class MomDashboardViewModelWrapper: BaseViewModelWrapper<MomDashboardUiState, MomDashboardEffect, MomDashboardEvent> {
    
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        self.navigationManager = navigationManager
        let viewModel = DIContainer.shared.getMomDashboardViewModel()
        super.init(viewModel: viewModel)
    }
    
    func setNavigationManager(_ navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
    }
    
    @MainActor
    override func handleEffect(_ effect: MomDashboardEffect) async {
        switch effect {
        case is MomDashboardEffect.NavigateToLogin:
            navigationManager?.navigate(to: .login)
        case is MomDashboardEffect.NavigateToProfile:
            navigationManager?.navigate(to: .momProfile)
        case is MomDashboardEffect.NavigateToStore:
            navigationManager?.navigate(to: .store)
        case is MomDashboardEffect.NavigateToCart:
            navigationManager?.navigate(to: .cart)
        case is MomDashboardEffect.NavigateToMore:
            break
        default:
            break
        }
    }
}