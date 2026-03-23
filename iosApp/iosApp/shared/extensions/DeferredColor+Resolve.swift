import Foundation
import SwiftUI
import Shared

extension DeferredColor {
    func resolve() -> Color {
        if let resourceColor = self as? DeferredColor.Resource {
            return resolveColorResource(key: resourceColor.name)
        } else if let hexColor = self as? DeferredColor.Hex {
            return Color(hex: hexColor.value)
        } else if let argbColor = self as? DeferredColor.ARGB {
            return Color(
                red: Double(argbColor.red) / 255.0,
                green: Double(argbColor.green) / 255.0,
                blue: Double(argbColor.blue) / 255.0,
                opacity: Double(argbColor.alpha) / 255.0
            )
        } else {
            return .primary
        }
    }
}

private func resolveColorResource(key: String) -> Color {
    guard let colorEnum = LocalizedColor.companion.fromKey(key: key) else {
        return .primary
    }
    return colorEnum.resolveColor()
}
