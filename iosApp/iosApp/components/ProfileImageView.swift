import SwiftUI

struct ProfileImageView: View {
    let imageUrl: String?
    let userInitials: String
    let size: CGFloat
    let onTap: (() -> Void)?
    
    @State private var showFallback: Bool = false
    
    init(
        imageUrl: String? = nil,
        userInitials: String,
        size: CGFloat = 40,
        onTap: (() -> Void)? = nil
    ) {
        self.imageUrl = imageUrl
        self.userInitials = userInitials
        self.size = size
        self.onTap = onTap
    }
    
    var body: some View {
        Button(action: {
            onTap?()
        }) {
            ZStack {
                if let imageUrl = imageUrl, !imageUrl.isEmpty {
                    if showFallback {
                        fallbackView
                    } else {
                        AsyncImage(url: URL(string: imageUrl)) { phase in
                            switch phase {
                            case .success(let image):
                                image
                                    .resizable()
                                    .aspectRatio(contentMode: .fill)
                                    .frame(width: size, height: size)
                                    .clipShape(Circle())
                            case .failure(_):
                                fallbackView
                                    .onAppear {
                                        showFallback = true
                                    }
                            case .empty:
                                ProgressView()
                                    .frame(width: size, height: size)
                            @unknown default:
                                fallbackView
                            }
                        }
                    }
                } else {
                    fallbackView
                }
            }
        }
        .buttonStyle(PlainButtonStyle())
        .frame(width: size, height: size)
        .onChange(of: imageUrl) {
            showFallback = false
        }
    }
    
    private var fallbackView: some View {
        ZStack {
            Circle()
                .fill(Color.accentColor)
                .frame(width: size, height: size)
            
            Text(userInitials)
                .font(fontForSize(size))
                .fontWeight(.bold)
                .foregroundColor(.white)
        }
    }
    
    private func fontForSize(_ size: CGFloat) -> Font {
        switch size {
        case 80...:
            return .largeTitle
        case 60..<80:
            return .title
        case 40..<60:
            return .headline
        default:
            return .caption
        }
    }
}

#Preview {
    VStack(spacing: 20) {
        ProfileImageView(
            imageUrl: "",
            userInitials: "AM",
            size: 60
        )
        
        ProfileImageView(
            imageUrl: nil,
            userInitials: "JD",
            size: 40
        )
    }
    .padding()
}