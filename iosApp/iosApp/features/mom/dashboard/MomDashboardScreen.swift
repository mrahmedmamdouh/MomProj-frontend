import SwiftUI
import Shared

struct MomDashboardScreen: View {
    @StateObject private var viewModel = MomDashboardViewModelWrapper()
    @EnvironmentObject private var navigationManager: NavigationManager
    
    var body: some View {
        Group {
            if viewModel.uiState.isLoading {
                VStack {
                    Spacer()
                    ProgressView(LocalizedString.commonLoading.localized)
                    Spacer()
                }
            } else {
                StandardTabView(
                    bottomBarState: viewModel.uiState.bottomBarState,
                    onTabSelected: { itemType in
                        viewModel.handleEvent(MomDashboardEvent.BottomBarItemSelected(item: itemType))
                    },
                    content: { itemType in
                        tabContent(for: itemType)
                    }
                )
            }
        }
        .navigationBarHidden(true)
        .onAppear {
            viewModel.setNavigationManager(navigationManager)
            viewModel.startObserving()
            viewModel.handleEvent(MomDashboardEvent.LoadProfile())
        }
    }
    
    @ViewBuilder
    private func tabContent(for itemType: BottomBarItemType) -> some View {
        switch itemType {
        case BottomBarItemType.home:
            MomHomeScreenContent(viewModel: viewModel)
        case BottomBarItemType.store:
            MomStoreScreenContent()
        case BottomBarItemType.cart:
            MomCartScreenContent()
        case BottomBarItemType.more:
            MomMoreScreenContent(viewModel: viewModel)
        default:
            MomHomeScreenContent(viewModel: viewModel)
        }
    }
}

struct MomHomeScreenContent: View {
    @ObservedObject var viewModel: MomDashboardViewModelWrapper
    @EnvironmentObject private var navigationManager: NavigationManager
    
    var body: some View {
        VStack(spacing: 0) {
            DashboardProfileHeaderView(
                greetingMessage: viewModel.uiState.greetingMessage,
                fullName: viewModel.uiState.fullName,
                userInitials: viewModel.uiState.userInitials,
                profileImageUrl: viewModel.uiState.profileImageUrl,
                onProfileClick: { 
                    viewModel.handleEvent(MomDashboardEvent.NavigateToProfile())
                }
            )
            
            ScrollView {
                LazyVStack(spacing: 16) {
                    VStack(spacing: 16) {
                        Image(systemName: LocalizedIcon.heart.resolveSystemName())
                            .font(.system(size: 48))
                            .foregroundColor(.accentColor)
                        
                        VStack(spacing: 8) {
                            Text(LocalizedString.momDashboardWelcome.localized)
                                .font(.title2)
                                .fontWeight(.bold)
                                .multilineTextAlignment(.center)
                            
                            Text(LocalizedString.momDashboardSubtitle.localized)
                                .font(.body)
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.center)
                        }
                    }
                    .padding()
                    .background(LocalizedColor.neutralContainer.resolveColor())
                    .cornerRadius(12)
                }
                .padding(.horizontal, 16)
            }
        }
    }
}

struct MomStoreScreenContent: View {
    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: LocalizedIcon.cart.resolveSystemName())
                .font(.system(size: 60))
                .foregroundColor(.accentColor)
            
            Text(LocalizedString.momDashboardStoreTitle.localized)
                .font(.title2)
                .fontWeight(.semibold)
            
            Text(LocalizedString.momDashboardStoreDescription.localized)
                .font(.body)
                .multilineTextAlignment(.center)
                .foregroundColor(.secondary)
            
            Button(LocalizedString.momDashboardBrowseProducts.localized) {
            }
            .buttonStyle(.borderedProminent)
            
        }
        .padding()
    }
}

struct MomCartScreenContent: View {
    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: LocalizedIcon.cart.resolveSystemName())
                .font(.system(size: 60))
                .foregroundColor(.accentColor)
            
            Text(LocalizedString.momDashboardCartTitle.localized)
                .font(.title2)
                .fontWeight(.semibold)
            
            Text(LocalizedString.momDashboardCartEmpty.localized)
                .font(.body)
                .multilineTextAlignment(.center)
                .foregroundColor(.secondary)
            
            Button(LocalizedString.commonContinueShopping.localized) {
            }
            .buttonStyle(.borderedProminent)
            
        }
        .padding()
    }
}

struct MomMoreScreenContent: View {
    @ObservedObject var viewModel: MomDashboardViewModelWrapper
    
    var body: some View {
        MoreScreenView(
            userName: viewModel.uiState.fullName,
            userEmail: viewModel.uiState.email,
            onProfileClick: { viewModel.handleEvent(MomDashboardEvent.NavigateToProfile()) },
            onContactUsClick: { },
            onAboutClick: { },
            onPrivacyPolicyClick: { },
            onTermsOfServiceClick: { },
            onLogoutClick: { viewModel.handleEvent(MomDashboardEvent.Logout()) }
        )
    }
}

struct NavigationRowView: View {
    let icon: String
    let title: String
    let subtitle: String?
    let action: () -> Void
    
    init(icon: String, title: String, subtitle: String? = nil, action: @escaping () -> Void) {
        self.icon = icon
        self.title = title
        self.subtitle = subtitle
        self.action = action
    }
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: icon)
                    .font(.title3)
                    .foregroundColor(.accentColor)
                    .frame(width: 24)
                
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundColor(.primary)
                    
                    if let subtitle = subtitle {
                        Text(subtitle)
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                
                Spacer()
                
                Image(systemName: LocalizedIcon.forward.resolveSystemName())
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
        }
        .buttonStyle(.plain)
    }
}