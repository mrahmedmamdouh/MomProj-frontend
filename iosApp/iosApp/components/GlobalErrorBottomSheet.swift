import SwiftUI
import Shared

struct GlobalErrorSheetView: View {
    @ObservedObject private var viewModel: GlobalErrorViewModelWrapper
    let onDismiss: () -> Void
    let onRetry: (() -> Void)?
    
    init(viewModel: GlobalErrorViewModelWrapper, onDismiss: @escaping () -> Void, onRetry: (() -> Void)? = nil) {
        self.viewModel = viewModel
        self.onDismiss = onDismiss
        self.onRetry = onRetry
    }
    
    var body: some View {
        NavigationView {
            VStack(spacing: 24) {
                Spacer().frame(height: 20)
                
                Image(systemName: resolveSystemIconName(viewModel.uiState.icon))
                    .font(.system(size: 64))
                    .foregroundColor(resolveColor(viewModel.uiState.iconColor))
                
                VStack(spacing: 12) {
                    Text(resolveText(viewModel.uiState.title))
                        .font(.title2)
                        .fontWeight(.bold)
                        .multilineTextAlignment(.center)
                        .foregroundColor(.primary)
                    
                    Text(resolveText(viewModel.uiState.message))
                        .font(.body)
                        .multilineTextAlignment(.center)
                        .foregroundColor(.secondary)
                        .padding(.horizontal, 24)
                }
                
                Spacer()
                
                VStack(spacing: 12) {
                    if viewModel.uiState.isRetriable && onRetry != nil {
                        Button(action: {
                            viewModel.handleEvent(GlobalErrorEvent.RetryClicked())
                        }) {
                            Text(resolveText(viewModel.uiState.retryButtonText))
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                        }
                        .buttonStyle(.borderedProminent)
                        .controlSize(.large)
                    }
                    
                    Button(action: {
                        viewModel.handleEvent(GlobalErrorEvent.DismissClicked())
                    }) {
                        Text(resolveText(viewModel.uiState.dismissButtonText))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                    }
                    .buttonStyle(.bordered)
                    .controlSize(.large)
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 24)
            }
            .navigationBarHidden(true)
        }
        .onAppear {
            viewModel.startObserving()
        }
    }
    
    private func resolveText(_ deferredText: DeferredText) -> String {
        return deferredText.resolve()
    }
    
    private func resolveColor(_ deferredColor: DeferredColor) -> Color {
        return deferredColor.resolve()
    }
    
    private func resolveSystemIconName(_ deferredIcon: DeferredIcon) -> String {
        return deferredIcon.resolve()
    }
}

extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3:
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6:
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8:
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (1, 1, 1, 0)
        }

        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue:  Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}