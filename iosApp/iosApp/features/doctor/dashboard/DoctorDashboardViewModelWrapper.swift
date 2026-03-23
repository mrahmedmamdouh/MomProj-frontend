import SwiftUI
import Shared

class DoctorDashboardViewModelWrapper: BaseViewModelWrapper<DoctorDashboardUiState, DoctorDashboardEffect, DoctorDashboardEvent> {
    
    private var navigationManager: NavigationManager?
    
    init(navigationManager: NavigationManager? = nil) {
        self.navigationManager = navigationManager
        let viewModel = DIContainer.shared.getDoctorDashboardViewModel()
        super.init(viewModel: viewModel)
    }
    
    func setNavigationManager(_ navigationManager: NavigationManager) {
        self.navigationManager = navigationManager
    }
    
    @MainActor
    override func handleEffect(_ effect: DoctorDashboardEffect) async {
        switch effect {
        case is DoctorDashboardEffect.NavigateToLogin:
            navigationManager?.navigate(to: .login)
        case is DoctorDashboardEffect.NavigateToProfile:
            navigationManager?.navigate(to: .doctorProfile)
        case is DoctorDashboardEffect.NavigateToMore:
            break
        default:
            break
        }
    }
    
    override func startObserving() {
        super.startObserving()
        handleEvent(DoctorDashboardEvent.CheckAuthorizationFromCache())
    }
}