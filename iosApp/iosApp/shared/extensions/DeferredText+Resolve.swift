import Foundation
import SwiftUI
import Shared

extension DeferredText {
    func resolve() -> String {
        if let resourceText = self as? DeferredText.Resource {
            return resolveTextResource(key: resourceText.key)
        } else if let textValue = self as? DeferredText.Text {
            return textValue.text
        } else if let formattedText = self as? DeferredText.Formatted {
            return resolveFormattedText(key: formattedText.key, args: formattedText.args)
        } else {
            return ""
        }
    }
}

private func resolveTextResource(key: String) -> String {
    let localizedString = NSLocalizedString(key, comment: "")
    return localizedString != key ? localizedString : key
}

private func resolveFormattedText(key: String, args: [Any]) -> String {
    let format = resolveTextResource(key: key)
    var result = format
    for (index, arg) in args.enumerated() {
        let placeholder = "%\(index + 1)$@"
        result = result.replacingOccurrences(of: placeholder, with: "\(arg)")
    }
    return result
}
