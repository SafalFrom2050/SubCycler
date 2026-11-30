<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme-hero-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/readme-hero-light.png">
  <img alt="SubCycler — Pause. Binge. Save. 100% offline 45-day subscription rotation for Android" src="docs/assets/readme-hero-light.png" width="100%">
</picture>

<br>

**Binge what you want. Take intentional breaks. Cut recurring subscription bills by 33%–50% — completely offline with zero internet permission.**

<p>
  <a href="#how-it-works">How It Works</a> &nbsp;·&nbsp;
  <a href="#highlights">Highlights</a> &nbsp;·&nbsp;
  <a href="#interface">Interface</a> &nbsp;·&nbsp;
  <a href="#widgets--alerts">Widgets &amp; Alerts</a> &nbsp;·&nbsp;
  <a href="#build--run">Build</a> &nbsp;·&nbsp;
  <a href="https://dif-subcycler.web.app/privacy">Privacy Policy</a>
</p>

</div>

---

## How It Works

Instead of paying for 12 uninterrupted auto-renewals a year, SubCycler schedules each service on an intentional active and unbilled-break rhythm.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/cycle-rhythm-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="docs/assets/cycle-rhythm-light.png">
    <img alt="90-day comparison of Standard Auto-Renew, SubCycler 45-Day Rotation, and Paired Swap" src="docs/assets/cycle-rhythm-light.png" width="100%">
  </picture>
</p>

| Mode | Cadence | Billings / Year | Savings |
| :--- | :--- | :---: | :---: |
| **Standard** | 30d continuous auto-renew | 12 | 0% |
| **45-Day Cycle** | 30d active · 15d break | 8 | **33.3%** |
| **Paired Swap** | Two services alternating 30d / 30d | 6 each | **50.0%** |

---

## Highlights

- **100% Offline & Private** — Zero `INTERNET` or `USE_EXACT_ALARM` permissions, no accounts, no ads, and no telemetry. Data stays locally in Room & DataStore.
- **Rotation Studio, Planner & Savings** — Configure `Always`, `45-Day`, `Paired Swap`, or custom cycles, forecast 90-day timelines, and track `1Y → 5Y` savings.
- **Adaptive Material 3 Expressive UI** — Bold Color-Block theming, offline **Google Sans Flex** typography, and 6 switchable app icons that auto-match your active stack.
- **Home-Screen Widgets & Actionable Alerts** — Responsive `2×2`, `4×2`, `4×3`, and sculptural `Next Up Cookie` widgets, plus 1-tap notification shade actions.
- **Offline Stack Sharing & Local Calendar** — Export/import via QR Stack Cards, `subcycler://` links, or `.subcycler` files, with optional read-only on-device calendar suggestions.

---

## Interface

<div align="center">

| Welcome | Home · Light | Home · Dark |
| :---: | :---: | :---: |
| <img src="docs/screenshots/welcome.png" alt="SubCycler Welcome screen" width="230"> | <img src="docs/screenshots/dashboard.png" alt="SubCycler Home dashboard in Light Mode" width="230"> | <img src="docs/screenshots/dashboard_dark.png" alt="SubCycler Home dashboard in Dark Mode" width="230"> |

| Cycle Detail | Planner | Savings |
| :---: | :---: | :---: |
| <img src="docs/screenshots/detail_sheet.png" alt="Subscription detail sheet and wave scrubber" width="230"> | <img src="docs/screenshots/planner.png" alt="Planner cycle timeline" width="230"> | <img src="docs/screenshots/savings.png" alt="Savings and 5-year ROI projections" width="230"> |

</div>

---

## Widgets & Alerts

<div align="center">

| Living Pulse · 2×2 | Next Up Cookie · 2×2 | Living Pulse · 4×3 | Hybrid Shade Alert |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/widget_living_2x2.png" alt="Living Pulse 2x2 dark widget" width="175"> | <img src="docs/screenshots/widget_next_up_cookie.png" alt="Next Up Cookie 2x2 widget" width="175"> | <img src="docs/screenshots/widget_living_4x3_light.png" alt="Living Pulse 4x3 light widget" width="215"> | <img src="docs/screenshots/notification_rhythm_card.png" alt="Hybrid native cycle rhythm notification" width="235"> |

</div>

---

## Build & Run

Requires **JDK 17+** (or 21), **Android SDK 36**, and an **Android 8.0+ (API 26+)** device or emulator (`dif.subcycler`). Built with Kotlin 2.0, Jetpack Compose, Material 3, Room, DataStore, Hilt, and WorkManager.

```bash
./gradlew assembleDebug          # Build debug APK
./gradlew testDebugUnitTest      # Run unit tests across all modules
./gradlew bundleRelease          # Build minified Play Store AAB
```

---

## Documentation & License

[`DESIGN.md`](DESIGN.md) · [`ARCHITECTURE.md`](ARCHITECTURE.md) · [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`SECURITY.md`](SECURITY.md) · [Privacy Policy](https://dif-subcycler.web.app/privacy) · [MIT License](LICENSE)
