# Changelog

All notable changes to this project will be documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-11-30

### Added
- **Companion Module Card**: Added a card for [Alibi Mock Location](https://github.com/kizaki-R/Alibi-Mock-Location) that detects whether it is installed—tap to launch directly if installed, or jump to GitHub to download.
- **Tap-to-View `ⓘ` Info Popups**: Moved feature descriptions into clean floating popups beside each toggle and status card so the main screen stays uncluttered.
- **Documentation**: Added a comparison table with Alibi Mock Location in `README.md` and `README.zh-TW.md`.

### Changed
- **Cleaner Single-Line Toggles**: Simplified every switch row into a compact single-line layout.
- **Instant Language Switching**: Switching between Traditional Chinese, Simplified Chinese, and English now updates the page smoothly without restarting or flickering.
- **Better Large-Font & Small-Screen Support**: Improved header title and pill sizing so text stays aligned and unclipped under large system fonts or narrow screens.

### 更新重點（繁體中文）
- 新增搭配套件 [Alibi Mock Location](https://github.com/kizaki-R/Alibi-Mock-Location) 卡片，會自動偵測安裝狀態：已安裝可直接開啟，未安裝可前往 GitHub 下載。
- 所有開關列精簡為單行顯示，詳細說明改由點擊各列 `ⓘ` 圖示彈出檢視，畫面更清爽。
- 繁體／簡體／英文三語切換改為即時更新，不再閃爍重載頁面。
- 最佳化系統大字體與窄螢幕下的標題與按鈕排版，避免文字被裁切。

## [1.0.0] - 2026-11-26

### Added
- Modern Xposed API (libxposed API 101–102) module entry (`XposedModule`) with `XposedService` live status detection and `RemotePreferences` live sync.
- `system_server` hooks (`LocationProviderManager`, `LocationManagerService`) to drop `network` provider fixes and requests while preserving pure `gps` and mock location providers.
- Location-off bypass blocker that strips `mLocationSettingsIgnored` from GMS `LocationRequest` and `LastLocationRequest` objects.
- `system_server` APEX Wi-Fi hook (`WifiServiceImpl` via `SystemServiceManager` classloader interception) returning empty Wi-Fi scan results to GMS on Android 11–16+.
- GMS / GSF client-side hooks on stable Android Framework APIs (`WifiManager`, `WifiScanner`, `WifiRttManager`, `TelephonyManager`, `BluetoothLeScanner`, `LocationManager`).
- Optional system service hardening hooks for `com.android.phone` (`PhoneInterfaceManager`) and `com.android.bluetooth` (`GattService`, `ScanController`, `TransitionalScanHelper`).
- Material 3 control UI with independent toggles for each interception layer and optional `PlaceboLA` debug logging (English and Traditional Chinese).
