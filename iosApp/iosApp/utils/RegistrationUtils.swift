import Foundation
import UIKit

struct RegistrationUtils {
    static func getCurrentTimestamp() -> String {
        let formatter = ISO8601DateFormatter()
        return formatter.string(from: Date())
    }
    
    static func generateUniqueFileName(prefix: String, extension: String = "jpg") -> String {
        let timestamp = Int(Date().timeIntervalSince1970)
        return "\(prefix)_\(timestamp).\(`extension`)"
    }
    
    static func convertImageToBase64(image: UIImage) -> String {
        let imageData = image.jpegData(compressionQuality: 0.8) ?? Data()
        let base64String = imageData.base64EncodedString()
        return "data:image/jpeg;base64,\(base64String)"
    }
}
