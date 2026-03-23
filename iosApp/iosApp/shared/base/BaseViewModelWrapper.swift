import SwiftUI
import Shared

@MainActor
class BaseViewModelWrapper<TUiState: UiState, TEffect: Effect, TEvent: Event>: ObservableObject {
    let viewModel: BaseViewModel<TUiState, TEffect, TEvent>
    @Published var uiState: TUiState
    private var observingTasks: [Task<Void, Never>] = []
    
    init(viewModel: BaseViewModel<TUiState, TEffect, TEvent>) {
        self.viewModel = viewModel
        self.uiState = viewModel.uiState.value
    }
    
    func startObserving() {
        observingTasks.forEach { $0.cancel() }
        observingTasks.removeAll()
        
        let stateTask = Task { @MainActor in
            do {
                for try await state in viewModel.uiState {
                    self.uiState = state
                }
            } catch {}
        }
        observingTasks.append(stateTask)
        
        let effectTask = Task { @MainActor in
            do {
                for try await effect in viewModel.effect {
                    await handleEffect(effect)
                }
            } catch {}
        }
        observingTasks.append(effectTask)
    }
    
    func handleEvent(_ event: TEvent) {
        viewModel.handleEvent(event: event)
    }
    
    @MainActor
    func handleEffect(_ effect: TEffect) async {
    }
    
    deinit {
        observingTasks.forEach { $0.cancel() }
        viewModel.clear()
    }
}
