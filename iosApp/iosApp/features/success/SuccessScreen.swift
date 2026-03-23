import SwiftUI
import Shared

struct SuccessScreenContainer: View {
    let navigationManager: NavigationManager
    
    var body: some View {
        SuccessScreen(navigationManager: navigationManager)
    }
}

struct SuccessScreen: View {
    @ObservedObject private var viewModel: SuccessViewModelWrapper
    @State private var animationScale: CGFloat = 0.5
    @State private var animationOpacity: Double = 0.0
    
    init(navigationManager: NavigationManager) {
        self.viewModel = SuccessViewModelWrapper(navigationManager: navigationManager)
    }
    
    var body: some View {
        VStack(spacing: 32) {
            Spacer()
            
            if viewModel.uiState.isShowingCelebration {
                VStack(spacing: 16) {
                    ZStack {
                        Circle()
                            .fill(LocalizedColor.success.resolveColor())
                            .frame(width: 120, height: 120)
                            .scaleEffect(animationScale)
                            .opacity(animationOpacity)
                        
                        Image(systemName: LocalizedIcon.success.resolveSystemName())
                            .font(.system(size: 72))
                            .fontWeight(.bold)
                            .foregroundColor(LocalizedColor.success.resolveColor())
                    }
                    
                    HStack(spacing: 8) {
                        Text("🎉")
                        Text("✨")
                        Text("🎊")
                        Text("✨")
                        Text("🎉")
                    }
                    .font(.system(size: 30))
                    .scaleEffect(animationScale)
                    .opacity(animationOpacity)
                }
                .onAppear {
                    withAnimation(.spring(response: 0.6, dampingFraction: 0.7)) {
                        animationScale = 1.0
                        animationOpacity = 1.0
                    }
                    
                    DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) {
                        viewModel.handleEvent(SuccessEvent.CelebrationShown())
                    }
                }
            }
            
            VStack(spacing: 16) {
                Text(LocalizedString.successTitle.localized)
                    .font(.largeTitle)
                    .fontWeight(.bold)
                    .multilineTextAlignment(.center)
                
                Text(viewModel.uiState.successMessage)
                    .font(.body)
                    .foregroundColor(.secondary)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal)
            }
            
            Spacer()
            
            if viewModel.uiState.canNavigateToHome {
                Button(action: {
                    viewModel.handleEvent(SuccessEvent.ContinueToHome())
                }) {
                    Text(LocalizedString.successContinueButton.localized)
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(LocalizedColor.info.resolveColor())
                        .foregroundColor(.white)
                        .cornerRadius(12)
                }
                .padding(.horizontal, 32)
                .transition(.opacity.combined(with: .move(edge: .bottom)))
            }
            
            Spacer()
        }
        .background(
            LinearGradient(
                gradient: Gradient(colors: [LocalizedColor.info.resolveColor().opacity(0.1), LocalizedColor.success.resolveColor().opacity(0.1)]),
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .onAppear {
            viewModel.startObserving()
        }
    }
}

struct SuccessScreen_Previews: PreviewProvider {
    static var previews: some View {
        SuccessScreen(navigationManager: NavigationManager())
    }
}
