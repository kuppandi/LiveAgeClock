import Foundation

@MainActor
final class AppPreferences: ObservableObject {
    static let shared = AppPreferences()

    @Published var dobDateOnly: Date? {
        didSet { persistDob() }
    }

    @Published var precisionDigits: Int {
        didSet { defaults.set(precisionDigits, forKey: Keys.precisionDigits) }
    }

    @Published var updateHz: Double {
        didSet { defaults.set(updateHz, forKey: Keys.updateHz) }
    }

    private let defaults = UserDefaults.standard

    private enum Keys {
        static let dobIso = "AgeLiveClockMac.dobIsoDateOnly"
        static let precisionDigits = "AgeLiveClockMac.precisionDigits"
        static let updateHz = "AgeLiveClockMac.updateHz"
    }

    private init() {
        self.precisionDigits = defaults.object(forKey: Keys.precisionDigits) as? Int ?? 9
        self.updateHz = defaults.object(forKey: Keys.updateHz) as? Double ?? 10.0
        self.dobDateOnly = Self.loadDob(defaults: defaults)
    }

    private static func loadDob(defaults: UserDefaults) -> Date? {
        guard let iso = defaults.string(forKey: Keys.dobIso) else { return nil }
        let f = ISO8601DateFormatter()
        f.formatOptions = [.withFullDate]
        return f.date(from: iso)
    }

    private func persistDob() {
        guard let dobDateOnly else {
            defaults.removeObject(forKey: Keys.dobIso)
            return
        }
        let f = ISO8601DateFormatter()
        f.formatOptions = [.withFullDate]
        defaults.set(f.string(from: dobDateOnly), forKey: Keys.dobIso)
    }
}

