import SwiftUI
import Shared

struct LanguageSelectionSheet: View {
    @Binding var selected: String
    @Environment(\.dismiss) private var dismiss
    let onLanguageChanged: (String) -> Void

    var body: some View {
        NavigationView {
            List {
                LanguageRow(code: "system", label: LocalizedString.languageSystem.localized, selected: $selected)
                LanguageRow(code: "en", label: LocalizedString.languageEnglish.localized, selected: $selected)
                LanguageRow(code: "ar", label: LocalizedString.languageArabic.localized, selected: $selected)
            }
            .navigationTitle(LocalizedString.languageChangeTitle.localized)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(LocalizedString.commonCancel.localized) { dismiss() }
                }
            }
            .onChange(of: selected) { newValue in
                onLanguageChanged(newValue)
                let koin = KoinHelper.companion.shared
                let prefs = koin.getLanguagePreferences()
                let provider = koin.getAuthenticatedHttpClientProvider()
                let code = newValue == "system" ? "en" : newValue
                let sharedLang: Shared.Language = (code == "ar") ? Shared.Language.arabic : Shared.Language.english
                Task {
                    _ = try? await prefs.setLanguage(language: sharedLang)
                    _ = try? await provider.refreshClient()
                }
            }
        }
        .presentationDetents([.medium, .large])
    }
}

private struct LanguageRow: View {
    let code: String
    let label: String
    @Binding var selected: String

    var body: some View {
        Button(action: { selected = code }) {
            HStack {
                Text(label)
                Spacer()
                if selected == code {
                    Image(systemName: LocalizedIcon.success.resolveSystemName())
                        .foregroundColor(.accentColor)
                }
            }
        }
        .buttonStyle(.plain)
    }
}
