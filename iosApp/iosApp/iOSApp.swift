import SwiftUI
import Shared

@main
struct iOSApp: App {
    @AppStorage("appLanguage") private var appLanguage: String = "system"
    
    init() {
        KoinInitializerKt.doInitKoinForIos()
    }
    
    var body: some Scene {
        WindowGroup {
            let code = appLanguage == "ar" ? "ar" : "en"
            NavigationCoordinator()
                .environment(\.layoutDirection, code == "ar" ? .rightToLeft : .leftToRight)
                .environment(\.locale, Locale(identifier: code))
                .id(appLanguage)
        }
    }
}