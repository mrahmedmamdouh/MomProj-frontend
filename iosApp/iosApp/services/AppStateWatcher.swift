import Foundation
import Shared

class AppStateWatcher {
    private var closeable: AppStateCloseable?

    func start(onChange: @escaping (String) -> Void) {
        stop()
        let manager = KoinHelper.companion.shared.getAppStateManager()
        closeable = AppStateBridgeKt.watchAppState(manager: manager) { state in
            onChange(state)
        }
    }

    func stop() {
        closeable?.close()
        closeable = nil
    }
}
