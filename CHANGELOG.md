# Changelog

All notable changes to this project will be documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-11-30

### Added
- **Companion Module Card**: Added a live-detecting card for [Alibi Mock Location](https://github.com/kizaki-R/Alibi-Mock-Location) (`com.kizakiworks.alibimocklocation`) with its 44dp official vector logo—shows **Installed / Open** when present or **Recommended / GitHub** otherwise.
- **Per-Row `ⓘ` Info Popups**: Moved detailed technical explanations into anchored Material 3 rounded popups (`showAtLocation`, auto-flips above when near the bottom) across all interception toggles, debug logging, and active Hero status.
- **Documentation**: Added a companion module comparison table in `README.md` and `README.zh-TW.md`.

### Changed
- **Compact Single-Line Switch Rows**: Condensed all toggle rows to `58dp` single-line layout with unwrapped bold titles and independent `30dp` `ⓘ` buttons.
- **Flicker-Free Language Switching**: Handled `locale|layoutDirection` changes in place so switching between Traditional Chinese, Simplified Chinese, and English updates the UI without Activity recreation flicker.
- **Font Scale & Narrow Display Resilience**: Added `11sp`–`21sp` single-line auto-sizing on the header title and flexible pill heights so large system fonts do not clip labels.

### 更新重點（繁體中文）
- 新增搭配套件 [Alibi Mock Location](https://github.com/kizaki-R/Alibi-Mock-Location) 智慧偵測卡（含官方 44dp 向量 Logo），已安裝可一鍵開啟、未安裝導連 GitHub。
- 所有開關列精簡為 `58dp` 單行設計，詳細說明收進點擊 `ⓘ` 圓鈕彈出的居中圓角氣泡卡片。
- 繁體／簡體／英文三語切換改為就地無閃爍重繪，並強化頂部標題單行自動縮放與大字體防裁切。

## [1.0.0] - 2026-11-26

### Added
- Modern Xposed API (libxposed API 101–102) module entry (`XposedModule`) with `XposedService` live status detection and `RemotePreferences` live sync.
- `system_server` hooks (`LocationProviderManager`, `LocationManagerService`) to drop `network` provider fixes and requests while preserving pure `gps` and mock location providers.
- Location-off bypass blocker that strips `mLocationSettingsIgnored` from GMS `LocationRequest` and `LastLocationRequest` objects.
- `system_server` APEX Wi-Fi hook (`WifiServiceImpl` via `SystemServiceManager` classloader interception) returning empty Wi-Fi scan results to GMS on Android 11–16+.
- GMS / GSF client-side hooks on stable Android Framework APIs (`WifiManager`, `WifiScanner`, `WifiRttManager`, `TelephonyManager`, `BluetoothLeScanner`, `LocationManager`).
- Optional system service hardening hooks for `com.android.phone` (`PhoneInterfaceManager`) and `com.android.bluetooth` (`GattService`, `ScanController`, `TransitionalScanHelper`).
- Material 3 control UI with independent toggles for each interception layer and optional `PlaceboLA` debug logging (English and Traditional Chinese).
