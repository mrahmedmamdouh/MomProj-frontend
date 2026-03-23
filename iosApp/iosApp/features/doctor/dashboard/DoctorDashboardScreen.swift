import SwiftUI
import Shared

struct DoctorDashboardScreen: View {
    @StateObject private var viewModel = DoctorDashboardViewModelWrapper()
    @EnvironmentObject private var navigationManager: NavigationManager
    
    var body: some View {
        ZStack {
            if viewModel.uiState.isLoading {
                VStack {
                    Spacer()
                    ProgressView(LocalizedString.commonLoading.localized)
                    Spacer()
                }
            } else if viewModel.uiState.isAuthorizationChecked {
                if viewModel.uiState.isAuthorized {
                    StandardTabView(
                        bottomBarState: viewModel.uiState.bottomBarState,
                        onTabSelected: { itemType in
                            viewModel.handleEvent(DoctorDashboardEvent.BottomBarItemSelected(item: itemType))
                        },
                        content: { itemType in
                            tabContent(for: itemType, viewModel: viewModel)
                        }
                    )
                } else {
                    DoctorWaitingApprovalView(viewModel: viewModel)
                }
            } else {
                VStack {
                    Spacer()
                    ProgressView(LocalizedString.doctorDashboardCheckingAuthorization.localized)
                    Spacer()
                }
            }
        }
        .navigationBarHidden(true)
        .onAppear {
            viewModel.setNavigationManager(navigationManager)
            viewModel.startObserving()
        }
    }
}

struct DoctorHomeView: View {
    @ObservedObject var viewModel: DoctorDashboardViewModelWrapper
    
    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                DashboardProfileHeaderView(
                    greetingMessage: viewModel.uiState.greetingMessage,
                    fullName: viewModel.uiState.doctorName,
                    userInitials: viewModel.uiState.userInitials,
                    profileImageUrl: viewModel.uiState.profileImageUrl,
                    onProfileClick: { 
                        viewModel.handleEvent(DoctorDashboardEvent.NavigateToProfile())
                    }
                )
                
                VStack(spacing: 16) {
                    Text(LocalizedString.doctorDashboardWelcome.localized)
                        .font(.title2)
                        .multilineTextAlignment(.center)
                        .foregroundColor(.secondary)
                    
                    Text(LocalizedString.doctorDashboardAccountApproved.localized)
                        .font(.body)
                        .multilineTextAlignment(.center)
                        .foregroundColor(.secondary)
                }
                
                Spacer()
            }
            .padding()
        }
    }
}

struct DoctorMoreView: View {
    @ObservedObject var viewModel: DoctorDashboardViewModelWrapper
    @EnvironmentObject private var navigationManager: NavigationManager
    
    var body: some View {
        MoreScreenView(
            userName: viewModel.uiState.doctorName,
            userEmail: viewModel.uiState.email,
            onProfileClick: { viewModel.handleEvent(DoctorDashboardEvent.NavigateToProfile()) },
            onContactUsClick: { },
            onAboutClick: { },
            onPrivacyPolicyClick: { },
            onTermsOfServiceClick: { },
            onLogoutClick: { viewModel.handleEvent(DoctorDashboardEvent.Logout()) }
        )
        .padding(.bottom, 0)
    }
}

struct DoctorWaitingApprovalView: View {
    @ObservedObject var viewModel: DoctorDashboardViewModelWrapper
    @State private var rotationAngle: Double = 0
    
    var body: some View {
        VStack(spacing: 24) {
            Spacer()
            
            Image(systemName: LocalizedIcon.time.resolveSystemName())
                .font(.system(size: 72))
                .foregroundColor(LocalizedColor.warning.resolveColor())
                .rotationEffect(.degrees(rotationAngle))
                .onAppear {
                    withAnimation(.linear(duration: 2).repeatForever(autoreverses: false)) {
                        rotationAngle = 360
                    }
                }
            
            Text(LocalizedString.doctorDashboardWaitingTitle.localized)
                .font(.title)
                .fontWeight(.bold)
                .foregroundColor(.accentColor)
                .multilineTextAlignment(.center)
            
            Text(LocalizedString.doctorDashboardWaitingMessage.localized)
                .font(.body)
                .multilineTextAlignment(.center)
                .foregroundColor(.secondary)
                .padding(.horizontal)
            
            Text(LocalizedString.doctorApprovalSteps.localized)
                .font(.body)
                .multilineTextAlignment(.leading)
                .foregroundColor(.secondary)
                .padding(.horizontal)
            
            Spacer()
            
            VStack(spacing: 16) {
                Button(LocalizedString.doctorDashboardRefreshStatus.localized) {
                    viewModel.handleEvent(DoctorDashboardEvent.RefreshAuthorizationFromBackend())
                }
                .frame(maxWidth: .infinity)
                .padding()
                .background(Color.accentColor)
                .foregroundColor(.white)
                .cornerRadius(12)
                
                Button(LocalizedString.doctorDashboardLogout.localized) {
                    viewModel.handleEvent(DoctorDashboardEvent.Logout())
                }
                .frame(maxWidth: .infinity)
                .padding()
                .background(LocalizedColor.neutralContainer.resolveColor())
                .foregroundColor(.primary)
                .cornerRadius(12)
            }
            .padding(.horizontal)
        }
        .padding(24)
    }
}

@ViewBuilder
private func tabContent(for itemType: BottomBarItemType, viewModel: DoctorDashboardViewModelWrapper) -> some View {
    switch itemType {
    case BottomBarItemType.home:
        DoctorHomeView(viewModel: viewModel)
    case BottomBarItemType.more:
        DoctorMoreView(viewModel: viewModel)
    case BottomBarItemType.store, BottomBarItemType.cart:
        DoctorHomeView(viewModel: viewModel)
    default:
        DoctorHomeView(viewModel: viewModel)
    }
}

