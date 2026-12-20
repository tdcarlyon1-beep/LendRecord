package com.carlyonapps.lendrecord.domain.model

/** Part 23 / Phase 4 — the named theme palettes a user can pick in
 *  Settings > Appearance. NAVY is the original brand identity and the
 *  default; the other four are the "additional themes" item from the spec. */
enum class ThemeVariant {
    NAVY,
    MIDNIGHT,
    SLATE,
    OCEAN,
    LIGHT_PROFESSIONAL,
}

/** Whether the app follows the device's light/dark setting or overrides it. */
enum class DarkModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}
