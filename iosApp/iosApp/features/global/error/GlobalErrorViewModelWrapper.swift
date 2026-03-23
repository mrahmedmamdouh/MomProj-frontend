import SwiftUI
import Shared

class GlobalErrorViewModelWrapper: BaseViewModelWrapper<GlobalErrorUiState, GlobalErrorEffect, GlobalErrorEvent> {
    var onDismiss: (() -> Void)?
    var onRetry: (() -> Void)?
    
    init() {
        let viewModel = KoinHelper.companion.shared.getGlobalErrorViewModel()
        super.init(viewModel: viewModel)
    }
    
    func showError(errorCode: String, retryContext: RetryContext? = nil) {
        if let viewModel = viewModel as? GlobalErrorViewModel {
            viewModel.showError(errorCode: errorCode, retryContext: retryContext)
        }
    }
    
    @MainActor
    override func handleEffect(_ effect: GlobalErrorEffect) async {
        switch effect {
        case _ as GlobalErrorEffect.RetryRequested:
            onRetry?()
            onDismiss?()
        default:
            break
        }
    }
}