import UIKit
import Foundation

class PhotoUploadService {
    static let shared = PhotoUploadService()
    
    private init() {}
    
    func uploadImage(_ image: UIImage, completion: @escaping (String?) -> Void) {
        let fileName = generateFileName(for: .momPhoto)
        let fileURL = saveImageToDocuments(image: image, fileName: fileName)
        completion(fileURL)
    }
    
    func convertImageToBase64(image: UIImage) -> String? {
        guard let imageData = image.jpegData(compressionQuality: 0.8) else {
            return nil
        }
        return imageData.base64EncodedString()
    }
    
    func saveImageToDocuments(image: UIImage, fileName: String) -> String? {
        guard let data = image.jpegData(compressionQuality: 0.8) else {
            return nil
        }
        
        let documentsDirectory = FileManager.default.urls(for: .documentDirectory,
                                                         in: .userDomainMask).first!
        let fileURL = documentsDirectory.appendingPathComponent("\(fileName).jpg")
        
        do {
            try data.write(to: fileURL)
            return fileURL.absoluteString
        } catch {
            return nil
        }
    }
    
    func generateFileName(for type: PhotoType) -> String {
        return RegistrationUtils.generateUniqueFileName(prefix: type.rawValue, extension: "jpg")
    }
}

enum PhotoType: String {
    case momPhoto = "mom_photo"
    case nidFront = "nid_front"
    case nidBack = "nid_back"
}
