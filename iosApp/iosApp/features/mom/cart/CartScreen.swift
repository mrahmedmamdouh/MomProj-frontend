import SwiftUI
import Shared

struct CartScreen: View {
    var body: some View {
        VStack(spacing: 20) {
            Image(systemName: LocalizedIcon.cart.resolveSystemName())
                .font(.system(size: 80))
                .foregroundColor(.secondary)
            
            Text(LocalizedString.shoppingCartTitle.localized)
                .font(.largeTitle)
                .fontWeight(.bold)
            
            Text(LocalizedString.storeComingSoon.localized)
                .font(.title2)
                .foregroundColor(.secondary)
            
            Text(LocalizedString.cartEmptyMessage.localized)
                .font(.body)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding(.bottom, 120)
        .background(LocalizedColor.neutral.resolveColor().opacity(0.1))
    }
}

#Preview {
    CartScreen()
}