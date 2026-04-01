import Foundation

enum AgeMath {
    static let msPerYear: Double = 1000.0 * 60.0 * 60.0 * 24.0 * 365.2425

    static func birthMsFromLocalDateOnly(_ dateOnly: Date, calendar: Calendar = .current) -> Double {
        // DOB is treated as date-only; we use local midnight for consistency.
        let start = calendar.startOfDay(for: dateOnly)
        return start.timeIntervalSince1970 * 1000.0
    }

    static func decimalAge(nowMs: Double, birthMs: Double) -> Double {
        (nowMs - birthMs) / msPerYear
    }

    static func formatDecimalAge(_ age: Double, digits: Int) -> String {
        let clamped = max(0, min(digits, 12))
        return String(format: "%.\(clamped)f", age)
    }
}

