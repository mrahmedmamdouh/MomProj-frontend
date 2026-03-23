import SwiftUI
import Shared

struct StandardTabView<Content: View>: View {
    let bottomBarState: BottomBarState
    let onTabSelected: (BottomBarItemType) -> Void
    let content: (BottomBarItemType) -> Content
    
    @State private var internalSelectedIndex: Int = 0
    
    private var selectedTabIndex: Int {
        bottomBarState.items.firstIndex(of: bottomBarState.selected) ?? 0
    }
    
    var body: some View {
        TabView(selection: $internalSelectedIndex) {
            ForEach(Array(bottomBarState.items.enumerated()), id: \.offset) { index, itemType in
                content(itemType)
                    .tabItem {
                        Image(systemName: iconName(for: itemType, isSelected: internalSelectedIndex == index))
                        Text(labelName(for: itemType))
                    }
                    .tag(index)
            }
        }
        .onChange(of: internalSelectedIndex) { newValue in
            if newValue < bottomBarState.items.count {
                let selectedItemType = bottomBarState.items[newValue]
                onTabSelected(selectedItemType)
            }
        }
        .onChange(of: selectedTabIndex) { newValue in
            if internalSelectedIndex != newValue {
                internalSelectedIndex = newValue
            }
        }
        .onAppear {
            internalSelectedIndex = selectedTabIndex
        }
    }
    
    private func iconName(for itemType: BottomBarItemType, isSelected: Bool) -> String {
        let baseName: String
        switch itemType {
        case BottomBarItemType.home:
            baseName = "house"
        case BottomBarItemType.store:
            baseName = "bag"
        case BottomBarItemType.cart:
            baseName = "cart"
        case BottomBarItemType.more:
            baseName = "ellipsis.circle"
        default:
            baseName = "house"
        }
        return isSelected ? "\(baseName).fill" : baseName
    }
    
    private func labelName(for itemType: BottomBarItemType) -> String {
        switch itemType {
        case BottomBarItemType.home:
            return LocalizedString.navHome.localized
        case BottomBarItemType.store:
            return LocalizedString.navStore.localized
        case BottomBarItemType.cart:
            return LocalizedString.navCart.localized
        case BottomBarItemType.more:
            return LocalizedString.navMore.localized
        default:
            return LocalizedString.navHome.localized
        }
    }
}