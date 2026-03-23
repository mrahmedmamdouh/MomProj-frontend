import Foundation
import Shared

class DIContainer {
    static let shared = DIContainer()
    
    private init() {
    }
    
    func getLoginViewModel() -> LoginViewModel {
        return KoinHelper.companion.shared.getLoginViewModel()
    }
    
    func getSplashViewModel() -> SplashViewModel {
        return KoinHelper.companion.shared.getSplashViewModel()
    }
    
    func getMomRegistrationViewModel() -> MomRegistrationViewModel {
        return KoinHelper.companion.shared.getMomRegistrationViewModel()
    }
    
    func getDoctorRegistrationViewModel() -> DoctorRegistrationViewModel {
        return KoinHelper.companion.shared.getDoctorRegistrationViewModel()
    }
    
    func getMomProfileViewModel() -> MomProfileViewModel {
        return KoinHelper.companion.shared.getMomProfileViewModel()
    }
    
    func getDoctorProfileViewModel() -> DoctorProfileViewModel {
        return KoinHelper.companion.shared.getDoctorProfileViewModel()
    }
    
    func getMomDashboardViewModel() -> MomDashboardViewModel {
        return KoinHelper.companion.shared.getMomDashboardViewModel()
    }
    
    func getDoctorDashboardViewModel() -> DoctorDashboardViewModel {
        return KoinHelper.companion.shared.getDoctorDashboardViewModel()
    }
    
    func getSuccessViewModel() -> SuccessViewModel {
        return KoinHelper.companion.shared.getSuccessViewModel()
    }
    
    func getGlobalErrorViewModel() -> GlobalErrorViewModel {
        return KoinHelper.companion.shared.getGlobalErrorViewModel()
    }
}
