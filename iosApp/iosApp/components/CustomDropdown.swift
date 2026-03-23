import SwiftUI
import Shared

struct CustomDropdown<T>: View where T: Equatable {
    let selectedValue: T
    let options: [T]
    let label: String
    let onSelectionChanged: (T) -> Void
    let displayText: (T) -> String
    let placeholder: String?
    
    init(
        selectedValue: T,
        options: [T],
        label: String,
        onSelectionChanged: @escaping (T) -> Void,
        displayText: @escaping (T) -> String = { String(describing: $0) },
        placeholder: String? = nil
    ) {
        self.selectedValue = selectedValue
        self.options = options
        self.label = label
        self.onSelectionChanged = onSelectionChanged
        self.displayText = displayText
        self.placeholder = placeholder
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label)
                .font(.caption)
                .foregroundColor(.secondary)
            
            Menu {
                ForEach(options.indices, id: \.self) { index in
                    Button(displayText(options[index])) {
                        onSelectionChanged(options[index])
                    }
                }
            } label: {
                HStack {
                    Text(displayText(selectedValue))
                        .foregroundColor(.primary)
                    Spacer()
                    Image(systemName: "chevron.down")
                        .foregroundColor(.secondary)
                        .font(.caption)
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(
                    RoundedRectangle(cornerRadius: 8)
                        .stroke(LocalizedColor.neutral.resolveColor().opacity(0.5), lineWidth: 1)
                )
            }
        }
    }
}
