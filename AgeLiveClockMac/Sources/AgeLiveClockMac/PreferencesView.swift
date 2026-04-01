import SwiftUI

struct PreferencesView: View {
    @ObservedObject var prefs: AppPreferences
    @StateObject private var launchAtLogin = LaunchAtLoginManager.shared
    let onClose: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Age Live Clock")
                .font(.headline)

            VStack(alignment: .leading, spacing: 6) {
                Text("Date of birth")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)

                DatePicker(
                    "",
                    selection: Binding(
                        get: { prefs.dobDateOnly ?? Date() },
                        set: { prefs.dobDateOnly = $0 }
                    ),
                    displayedComponents: [.date]
                )
                .labelsHidden()
            }

            HStack {
                Text("Digits")
                Spacer()
                Stepper(
                    value: Binding(
                        get: { prefs.precisionDigits },
                        set: { prefs.precisionDigits = $0 }
                    ),
                    in: 0...12
                ) {
                    Text("\(prefs.precisionDigits)")
                        .monospacedDigit()
                }
            }

            HStack {
                Text("Update rate")
                Spacer()
                Stepper(
                    value: Binding(
                        get: { prefs.updateHz },
                        set: { prefs.updateHz = $0 }
                    ),
                    in: 1...30,
                    step: 1
                ) {
                    Text("\(Int(prefs.updateHz)) / sec")
                        .monospacedDigit()
                }
            }

            Toggle(
                "Launch at login",
                isOn: Binding(
                    get: { launchAtLogin.isEnabled },
                    set: { launchAtLogin.setEnabled($0) }
                )
            )

            if let msg = launchAtLogin.lastError {
                Text(msg)
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
            }

            Divider()

            HStack {
                Button("Quit") { NSApplication.shared.terminate(nil) }
                Spacer()
                Button("Close") { onClose() }
                    .keyboardShortcut(.defaultAction)
            }
        }
        .padding(14)
        .frame(width: 320)
    }
}

