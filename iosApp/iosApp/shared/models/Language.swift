import Foundation

enum Language: String, CaseIterable {
    case english = "en"
    case arabic = "ar"
    
    var code: String {
        return self.rawValue
    }
    
    var localeIdentifier: String {
        return self.rawValue
    }
    
    static func fromCode(_ code: String) -> Language {
        return Language(rawValue: code) ?? .english
    }
    
    static var defaultLanguage: Language {
        return .english
    }
}

extension Language {
    func toLocale() -> Locale {
        return Locale(identifier: self.localeIdentifier)
    }
}