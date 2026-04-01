import AppKit
import SwiftUI

@MainActor
final class StatusBarController: NSObject {
    private let statusItem: NSStatusItem
    private let popover: NSPopover
    private let prefs = AppPreferences.shared
    private let ticker = AgeTicker()

    override init() {
        statusItem = NSStatusBar.system.statusItem(withLength: NSStatusItem.variableLength)
        popover = NSPopover()
        super.init()

        if let button = statusItem.button {
            button.title = ticker.displayText
            button.action = #selector(togglePopover(_:))
            button.target = self
        }

        popover.behavior = .transient
        popover.contentViewController = NSHostingController(
            rootView: PreferencesView(prefs: prefs) { [weak self] in
                self?.popover.performClose(nil)
            }
        )

        ticker.objectWillChange.sink { [weak self] _ in
            guard let self else { return }
            self.statusItem.button?.title = self.ticker.displayText
        }.store(in: &cancellables)

        // Restart timer if update rate changes.
        prefs.objectWillChange.sink { [weak self] _ in
            self?.ticker.start()
        }.store(in: &cancellables)
    }

    private var cancellables: Set<AnyCancellable> = []

    @objc private func togglePopover(_ sender: Any?) {
        if popover.isShown {
            popover.performClose(sender)
            return
        }
        guard let button = statusItem.button else { return }
        popover.show(relativeTo: button.bounds, of: button, preferredEdge: .minY)
        NSApp.activate(ignoringOtherApps: true)
    }
}

import Combine

