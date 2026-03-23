import SwiftUI
import Shared

struct DashboardProfileHeaderView: View {
    let greetingMessage: DeferredText
    let fullName: String
    let userInitials: String
    let profileImageUrl: String?
    let onProfileClick: () -> Void
    
    init(
        greetingMessage: DeferredText,
        fullName: String,
        userInitials: String,
        profileImageUrl: String? = nil,
        onProfileClick: @escaping () -> Void
    ) {
        self.greetingMessage = greetingMessage
        self.fullName = fullName
        self.userInitials = userInitials
        self.profileImageUrl = profileImageUrl
        self.onProfileClick = onProfileClick
    }
    
    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            ProfileImageView(
                imageUrl: profileImageUrl,
                userInitials: userInitials,
                size: 40,
                onTap: onProfileClick
            )
            
            VStack(alignment: .leading, spacing: 0) {
                Text(greetingMessage.resolve())
                    .font(.headline)
                    .fontWeight(.medium)
                    .foregroundColor(.primary)
                
                Text(fullName)
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }
            
            Spacer()
        }
        .padding(.all, 16)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}