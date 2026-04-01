import Foundation

@MainActor
final class AgeTicker: ObservableObject {
    @Published private(set) var displayText: String = "Set DOB"

    private var timer: Timer?
    private let prefs: AppPreferences

    init(prefs: AppPreferences = .shared) {
        self.prefs = prefs
        refreshDisplay()
        start()
    }

    func start() {
        stop()

        let hz = max(1.0, min(prefs.updateHz, 30.0))
        let interval = 1.0 / hz
        timer = Timer.scheduledTimer(withTimeInterval: interval, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.refreshDisplay()
            }
        }
        timer?.tolerance = interval * 0.15
    }

    func stop() {
        timer?.invalidate()
        timer = nil
    }

    func refreshDisplay() {
        guard let dob = prefs.dobDateOnly else {
            displayText = "Set DOB"
            return
        }

        let birthMs = AgeMath.birthMsFromLocalDateOnly(dob)
        let nowMs = Date().timeIntervalSince1970 * 1000.0
        let age = AgeMath.decimalAge(nowMs: nowMs, birthMs: birthMs)
        displayText = AgeMath.formatDecimalAge(age, digits: prefs.precisionDigits)
    }
}

