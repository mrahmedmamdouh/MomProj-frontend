import SwiftUI
import Shared

class MomProfileViewModelWrapper: BaseViewModelWrapper<MomProfileUiState, MomProfileEffect, MomProfileEvent> {
    
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        self.navigationManager = navigationManager
        let viewModel = DIContainer.shared.getMomProfileViewModel()
        super.init(viewModel: viewModel)
    }
    
    func setNavigationManager(_ navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
    }
    
    @MainActor
    override func handleEffect(_ effect: MomProfileEffect) async {
        switch effect {
        case is MomProfileEffect.NavigateBack:
            navigationManager?.navigate(to: .momDashboard)
        case is MomProfileEffect.OpenGallery:
            break
        case is MomProfileEffect.OpenCamera:
            break
        case let showToastEffect as MomProfileEffect.ShowToast:
            break
        default:
            break
        }
    }
}
