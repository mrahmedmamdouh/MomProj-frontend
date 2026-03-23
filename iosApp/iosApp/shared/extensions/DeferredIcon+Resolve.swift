import Foundation
import SwiftUI
import Shared

extension DeferredIcon {
    func resolve() -> String {
        if let resourceIcon = self as? DeferredIcon.Resource {
            return resolveIconResource(key: resourceIcon.name)
        } else if let systemIcon = self as? DeferredIcon.SystemIcon {
            return systemIcon.systemName
        } else {
            return "questionmark.circle"
        }
    }
}

private func resolveIconResource(key: String) -> String {
    guard let iconEnum = LocalizedIcon.companion.fromKey(key: key) else {
        return "questionmark.circle"
    }
    return iconEnum.resolveSystemName()
}
