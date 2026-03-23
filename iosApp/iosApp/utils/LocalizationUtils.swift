import Foundation
import Shared

extension LocalizedString {
    var localized: String {
        let defaults = UserDefaults.standard
        let uiCode = defaults.string(forKey: "appLanguage")
        let effectiveCode: String? = {
            if let code = uiCode, code != "system" { return code }
            if let code = defaults.string(forKey: "app_language"), !code.isEmpty { return code }
            return nil
        }()
        if let code = effectiveCode,
           let path = Bundle.main.path(forResource: code, ofType: "lproj"),
           let bundle = Bundle(path: path) {
            return NSLocalizedString(self.key, bundle: bundle, comment: "")
        }
        return NSLocalizedString(self.key, comment: "")
    }

    func localized(with arguments: CVarArg...) -> String {
        return String(format: self.localized, arguments: arguments)
    }

    func localized(for language: String) -> String {
        guard let path = Bundle.main.path(forResource: language, ofType: "lproj"),
              let bundle = Bundle(path: path) else {
            return self.localized
        }
        return NSLocalizedString(self.key, bundle: bundle, comment: "")
    }
}
