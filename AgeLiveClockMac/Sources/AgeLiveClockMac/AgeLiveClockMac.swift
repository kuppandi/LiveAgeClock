import AppKit

@main
final class AgeLiveClockMacMain: NSObject, NSApplicationDelegate {
    private var controller: StatusBarController?

    static func main() {
        let app = NSApplication.shared
        let delegate = AgeLiveClockMacMain()
        app.delegate = delegate
        app.setActivationPolicy(.accessory) // menu bar only (no Dock icon)
        app.run()
    }

    func applicationDidFinishLaunching(_ notification: Notification) {
        controller = StatusBarController()
    }
}
