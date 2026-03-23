import Foundation

func extractUserInitials(from fullName: String) -> String {
    let trimmedName = fullName.trimmingCharacters(in: .whitespacesAndNewlines)
    
    if trimmedName.isEmpty {
        return "U"
    }
    
    let words = trimmedName.components(separatedBy: .whitespacesAndNewlines)
        .filter { !$0.isEmpty }
    
    switch words.count {
    case 0:
        return "U"
    case 1:
        let firstWord = words[0]
        return firstWord.count >= 2 
            ? String(firstWord.prefix(2)).uppercased()
            : String(firstWord.prefix(1)).uppercased()
    default:
        let firstInitial = String(words[0].prefix(1))
        let secondInitial = String(words[1].prefix(1))
        return (firstInitial + secondInitial).uppercased()
    }
}