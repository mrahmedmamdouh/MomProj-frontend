import SwiftUI
import Shared

struct MoreScreenView: View {
    let userName: String
    let userEmail: String
    let onProfileClick: () -> Void
    let onContactUsClick: () -> Void
    let onAboutClick: () -> Void
    let onPrivacyPolicyClick: () -> Void
    let onTermsOfServiceClick: () -> Void
    let onLogoutClick: () -> Void
    @AppStorage("appLanguage") private var appLanguage: String = "system"
    @State private var showLanguageSheet = false
    
    var body: some View {
        NavigationView {
            List {
                if !userName.isEmpty {
                    Section {
                        DashboardProfileHeaderRow(
                            userName: userName,
                            userEmail: userEmail,
                            onProfileClick: onProfileClick
                        )
                    }
                }
                
                Section(LocalizedString.moreSettingsTitle.localized) {
                    DashboardNavigationRowView(
                        icon: LocalizedIcon.language.resolveSystemName(),
                        title: LocalizedString.languageSettingsTitle.localized,
                        subtitle: languageLabel()
                    ) {
                        showLanguageSheet = true
                    }
                    
                    DashboardNavigationRowView(
                        icon: LocalizedIcon.email.resolveSystemName(),
                        title: LocalizedString.moreContactUs.localized,
                        subtitle: LocalizedString.moreContactUsSubtitle.localized
                    ) {
                        onContactUsClick()
                    }
                }
                
                Section(LocalizedString.moreAboutTitle.localized) {
                    DashboardNavigationRowView(
                        icon: LocalizedIcon.info.resolveSystemName(),
                        title: LocalizedString.moreAboutApp.localized,
                        subtitle: LocalizedString.moreAboutAppSubtitle.localized
                    ) {
                        onAboutClick()
                    }
                    
                    DashboardNavigationRowView(
                        icon: LocalizedIcon.lock.resolveSystemName(),
                        title: LocalizedString.morePrivacyPolicy.localized
                    ) {
                        onPrivacyPolicyClick()
                    }
                    
                    DashboardNavigationRowView(
                        icon: LocalizedIcon.document.resolveSystemName(),
                        title: LocalizedString.moreTermsOfService.localized
                    ) {
                        onTermsOfServiceClick()
                    }
                }
                
                Section {
                    Button(LocalizedString.moreLogout.localized) {
                        onLogoutClick()
                    }
                    .foregroundColor(LocalizedColor.errorSystemColor.resolveColor())
                    .padding(.horizontal)
                }
            }
            .navigationTitle(LocalizedString.navMore.localized)
            .navigationBarTitleDisplayMode(.inline)
        }
        .sheet(isPresented: $showLanguageSheet) {
            LanguageSelectionSheet(selected: $appLanguage) { _ in
                showLanguageSheet = false
            }
        }
    }
    
    private func languageLabel() -> String {
        let currentCode = appLanguage == "system" ? "en" : appLanguage
        
        switch currentCode {
        case "ar": return LocalizedString.languageArabic.localized
        case "en": return LocalizedString.languageEnglish.localized
        default: return LocalizedString.languageEnglish.localized
        }
    }
}
