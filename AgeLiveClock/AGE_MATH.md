# Age math spec (shared)

## Goal
Display a continuously updating **decimal age** from a user's date-of-birth (DOB).

## Inputs
- **DOB**: stored as a *date-only* value in the user's local calendar (YYYY-MM-DD).
- **Now**: current time in milliseconds since Unix epoch.

## Converting DOB to a timestamp
Because DOB is date-only, we need a consistent convention for the time-of-day:
- **DOB timestamp** = the user's **local midnight** at the start of the DOB date.

This matches typical user expectations when they enter a DOB using a date picker.

## Decimal age formula
We use a constant average year length:
- **Mean tropical year**: \(365.2425\) days

Constants:
- `MS_PER_YEAR = 1000 * 60 * 60 * 24 * 365.2425`

Compute:
- `decimalAge = (nowMs - birthMs) / MS_PER_YEAR`

## Display
- Default precision: **9 fractional digits**
- Render: `decimalAge` formatted with fixed digits (no scientific notation).

## Notes
- This is an intentionally simple, smooth “time is passing” metric.
- It will not exactly match “calendar age” on every day boundary (because real calendar years vary in length).

