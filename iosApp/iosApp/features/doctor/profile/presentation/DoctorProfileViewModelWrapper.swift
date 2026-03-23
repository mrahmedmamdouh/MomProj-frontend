import SwiftUI
import Shared
import Combine

@MainActor
class DoctorProfileViewModelWrapper: BaseViewModelWrapper<DoctorProfileUiState, DoctorProfileEffect, DoctorProfileEvent> {
    
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        self.navigationManager = navigationManager
        let viewModel = KoinHelper.companion.shared.getDoctorProfileViewModel()
        super.init(viewModel: viewModel)
    }
    
    func setNavigationManager(_ navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
    }
    
    override func handleEffect(_ effect: DoctorProfileEffect) async {
        switch effect {
        case is DoctorProfileEffect.NavigateBack:
            navigationManager?.navigate(to: .doctorDashboard)
        case is DoctorProfileEffect.OpenGallery:
            break
        case is DoctorProfileEffect.OpenCamera:
            break
        case let toastEffect as DoctorProfileEffect.ShowToast:
            break
        default:
            break
        }
    }
}