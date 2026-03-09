@echo off
setlocal

REM Usage:
REM   create_ravenguard_scaffold.bat [target_path]
REM Example:
REM   create_ravenguard_scaffold.bat D:\Projects

set "BASE=%~1"
if "%BASE%"=="" set "BASE=%cd%"
set "ROOT=%BASE%\RavenGuard"

echo Creating project at: %ROOT%

REM Root
mkdir "%ROOT%" 2>nul
mkdir "%ROOT%\app" 2>nul
mkdir "%ROOT%\app\src\main" 2>nul

REM Java package tree
mkdir "%ROOT%\app\src\main\java\com\ravenguard\ble" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\data\local" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\receiver" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\service" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\ui\emergency" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\ui\home" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\ui\scan" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\ui\settings" 2>nul
mkdir "%ROOT%\app\src\main\java\com\ravenguard\util" 2>nul

REM Resource tree
mkdir "%ROOT%\app\src\main\res\anim" 2>nul
mkdir "%ROOT%\app\src\main\res\drawable" 2>nul
mkdir "%ROOT%\app\src\main\res\layout" 2>nul
mkdir "%ROOT%\app\src\main\res\menu" 2>nul
mkdir "%ROOT%\app\src\main\res\mipmap-anydpi-v26" 2>nul
mkdir "%ROOT%\app\src\main\res\navigation" 2>nul
mkdir "%ROOT%\app\src\main\res\raw" 2>nul
mkdir "%ROOT%\app\src\main\res\values" 2>nul
mkdir "%ROOT%\app\src\main\res\values-night" 2>nul
mkdir "%ROOT%\app\src\main\res\xml" 2>nul

REM Root files
(type nul > "%ROOT%\.gitignore")
(type nul > "%ROOT%\build.gradle.kts")
(type nul > "%ROOT%\gradle.properties")
(type nul > "%ROOT%\settings.gradle.kts")

REM App module files
(type nul > "%ROOT%\app\build.gradle.kts")
(type nul > "%ROOT%\app\proguard-rules.pro")
(type nul > "%ROOT%\app\src\main\AndroidManifest.xml")

REM Kotlin files
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\MainActivity.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\RavenGuardApp.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ble\BleManager.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\data\local\AppDatabase.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\data\local\ContactDao.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\data\local\ContactEntity.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\data\local\ContactRepository.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\receiver\BootReceiver.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\service\BleForegroundService.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\emergency\EmergencyFragment.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\home\HomeFragment.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\home\HomeViewModel.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\scan\ScanAdapter.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\scan\ScanFragment.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\scan\ScanViewModel.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\settings\ContactAdapter.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\settings\SettingsFragment.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\ui\settings\SettingsViewModel.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\util\BatteryOptimizationHelper.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\util\LocationHelper.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\util\PermissionHelper.kt")
(type nul > "%ROOT%\app\src\main\java\com\ravenguard\util\SmsHelper.kt")

REM Resource files
(type nul > "%ROOT%\app\src\main\res\anim\pulse.xml")
(type nul > "%ROOT%\app\src\main\res\anim\slide_in_right.xml")
(type nul > "%ROOT%\app\src\main\res\anim\slide_out_left.xml")
(type nul > "%ROOT%\app\src\main\res\drawable\bg_gradient.xml")
(type nul > "%ROOT%\app\src\main\res\drawable\glass_card_bg.xml")
(type nul > "%ROOT%\app\src\main\res\drawable\ic_stat_shield.xml")
(type nul > "%ROOT%\app\src\main\res\drawable\status_dot_green.xml")
(type nul > "%ROOT%\app\src\main\res\drawable\status_dot_red.xml")
(type nul > "%ROOT%\app\src\main\res\layout\activity_main.xml")
(type nul > "%ROOT%\app\src\main\res\layout\dialog_contact.xml")
(type nul > "%ROOT%\app\src\main\res\layout\fragment_emergency.xml")
(type nul > "%ROOT%\app\src\main\res\layout\fragment_home.xml")
(type nul > "%ROOT%\app\src\main\res\layout\fragment_scan.xml")
(type nul > "%ROOT%\app\src\main\res\layout\fragment_settings.xml")
(type nul > "%ROOT%\app\src\main\res\layout\item_ble_device.xml")
(type nul > "%ROOT%\app\src\main\res\layout\item_contact.xml")
(type nul > "%ROOT%\app\src\main\res\menu\bottom_menu.xml")
(type nul > "%ROOT%\app\src\main\res\mipmap-anydpi-v26\ic_launcher.xml")
(type nul > "%ROOT%\app\src\main\res\mipmap-anydpi-v26\ic_launcher_round.xml")
(type nul > "%ROOT%\app\src\main\res\navigation\nav_graph.xml")
(type nul > "%ROOT%\app\src\main\res\raw\alert_siren.mp3")
(type nul > "%ROOT%\app\src\main\res\raw\alert_warning.mp3")
(type nul > "%ROOT%\app\src\main\res\raw\sos_animation.json")
(type nul > "%ROOT%\app\src\main\res\values\colors.xml")
(type nul > "%ROOT%\app\src\main\res\values\strings.xml")
(type nul > "%ROOT%\app\src\main\res\values\themes.xml")
(type nul > "%ROOT%\app\src\main\res\values-night\themes.xml")
(type nul > "%ROOT%\app\src\main\res\xml\backup_rules.xml")
(type nul > "%ROOT%\app\src\main\res\xml\data_extraction_rules.xml")

echo Done.
endlocal
