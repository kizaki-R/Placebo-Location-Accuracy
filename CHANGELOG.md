# Changelog

All notable changes to this project will be documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-11-30

### Added
- Companion module card for [Alibi Mock Location](https://github.com/kizaki-R/Alibi-Mock-Location) (`com.kizakiworks.alibimocklocation`) with live install detection, 44dp official vector logo, and one-tap launch or GitHub link.
- Per-row `ⓘ` info hint popups (`PopupWindow` via `showAtLocation`) for all interception toggles, debug logging, and active Hero status.
- Companion suite comparison table in `README.md` and `README.zh-TW.md`.

### Changed
- Condensed all switch rows to single-line `58dp` layout with full unwrapped titles and independent `30dp` info buttons.
- Handled `locale|layoutDirection` configuration changes in place so switching between Traditional Chinese, Simplified Chinese, and English updates the screen without Activity recreation flicker.
- Added single-line auto-sizing (`11sp`–`21sp`) on the header title and flexible pill heights to hold layout integrity under large system font scales and narrow displays.

## [1.0.0] - 2026-11-26

### Added
- Modern Xposed API (libxposed API 101–102) module entry (`XposedModule`) with `XposedService` live status detection and `RemotePreferences` live sync.
- `system_server` hooks (`LocationProviderManager`, `LocationManagerService`) to drop `network` provider fixes and requests while preserving pure `gps` and mock location providers.
- Location-off bypass blocker that strips `mLocationSettingsIgnored` from GMS `LocationRequest` and `LastLocationRequest` objects.
- `system_server` APEX Wi-Fi hook (`WifiServiceImpl` via `SystemServiceManager` classloader interception) returning empty Wi-Fi scan results to GMS on Android 11–16+.
- GMS / GSF client-side hooks on stable Android Framework APIs (`WifiManager`, `WifiScanner`, `WifiRttManager`, `TelephonyManager`, `BluetoothLeScanner`, `LocationManager`).
- Optional system service hardening hooks for `com.android.phone` (`PhoneInterfaceManager`) and `com.android.bluetooth` (`GattService`, `ScanController`, `TransitionalScanHelper`).
- Material 3 control UI with independent toggles for each interception layer and optional `PlaceboLA` debug logging (English and Traditional Chinese).
