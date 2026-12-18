<!--
    When adding new changelog entries, use [Issue #0] to link to issues and
    [PR #0] to link to pull requests. Then run:

        ./gradlew changelogUpdateLinks

    to update the actual links at the bottom of the file.
-->

### Version 3.35

* Improve TLS validation for web UI WebView ([PR #313])
* Make error details dialog content scrollable ([PR #315])
* Update dependencies ([PR #316])
* Sync translations from Weblate ([PR #314])

### Version 3.34

* Fix invisible startup failure loop when using direct file access and a broken external storage device is connected ([Issue #310], [PR #312])
* Sync translations from Weblate ([PR #311])

### Version 3.33

* Request the media location access permission ([Issue #304], [PR #305])
  * This prevents Android from altering images and videos during syncing to redact GPS location tags. Only some setups are affected:
    * Shared folders that use storage access framework on all Android >=10 devices.
    * Shared folders that use direct file access on certain Xiaomi devices.
  * After granting the permission, Syncthing must be forced to reread all files inside the affected shared folders. The easiest way is to export and reimport the configuration. Removing and readding the shared folders also works.
* Scroll to the top to make missing permissions visible after importing a config that requires additional storage permissions ([PR #306])
* Sync translations from Weblate ([PR #308])

### Version 3.32

* Update Syncthing to 2.2.0 ([PR #303])
  * Users who set custom passwords no longer need to log into the web UI once.
  * It's now impossible to get locked out of the app's web UI by forgetting a custom password.
* Update golang to 1.27.5 ([PR #303])
  * Includes post-quantum cryptography-related improvements for TLS.

### Version 3.31

* Respect Android's setting for whether to temporarily show the last character when typing in a password field ([PR #300])
* Update dependencies ([PR #301])
* Sync translations from Weblate ([PR #298])

### Version 3.30

* Add setting to disable receiving announcement packets for local discovery ([PR #295])
* Sync translations from Weblate ([PR #296])

### Version 3.29

* Allow syncing to BasicSync's external app directory without the "All files" permission ([PR #292])
* Fix missing permission UI elements sometimes requiring the user to manually scroll up to see them ([PR #293])
* Update dependencies ([PR #294])
* Sync translations from Weblate ([PR #291])

### Version 3.28

* Add support for receiving broadcast/multicast announcement packets when local discovery is enabled ([PR #287])
* Update dependencies ([PR #288])
* Sync translations from Weblate ([PR #289])

### Version 3.27

* Fix detection of empty password for imported configs ([Issue #281], [PR #282])
* Only close the web UI instead of the whole app UI if Syncthing restarts ([PR #283])

### Version 3.26

* Update Syncthing to 2.1.7 ([PR #279])

### Version 3.25

* Only show "Started at"/"Stopped at" in the notification when the sync schedule feature is enabled ([PR #277])
* Update golang to 1.27.3 for [CVE-2026-111943](https://github.com/golang/go/issues/82345) ([PR #278])
  * Several of eMudhra's intermediate CA certificates are being distrusted due to [their private keys being trivially discoverable](https://bugzilla.mozilla.org/show_bug.cgi?id=2083449).

### Version 3.24

* Work around Android issue that causes ` (#).stignore` files to be created when editing ignore patterns for shared folders that use SAF ([Issue #275], [PR #276])

### Version 3.23

* Show state transition timestamps in notification body ([Issue #268], [PR #272])
* Allow changing the web UI password ([PR #273])
* Update dependencies ([PR #274])
* Sync translations from Weblate ([PR #270])

### Version 3.22

* Update syncthing to 2.1.6 ([PR #269])
* Sync translations from Weblate ([PR #266])

### Version 3.21

* Fix logic error when listing the contents of a SAF directory with an expired cache ([Issue #263], [PR #264])
* Reduce memory usage when traversing SAF path components ([Issue #263], [PR #265])
* Sync translations from Weblate ([PR #262])

### Version 3.20

* Implement better workaround for the permission revocation issue introduced in Android's 2026-09 security patches ([PR #256])
  * The "Overwrite files safely" option is now obsolete and has been removed.
* Add support for setting a custom proxy URL (including SOCKS5) instead of using Android's proxy settings ([Issue #258], [PR #259])
* Sync translations from Weblate ([PR #257], [PR #260])
* Update dependencies ([PR #261])

### Version 3.19

* Add global toggle for controlling whether to overwrite files safely ([PR #248])
  * This is enabled by default to match upstream Syncthing behavior, effectively undoing the workaround added in version 3.17.
  * **NOTE**: Folks who want to prevent other apps from losing permissions to shared files when synced need to **turn off the new "Overwrite files safely" option** on the main screen.
* Add counts of folder and device states to remote control broadcasts ([Issue #249], [PR #253])
* Fix keyboard overlapping web UI elements when the system webview version is <144 ([Issue #251], [PR #254])
* Allow selecting `Android/data/com.chiller3.basicsync/files` on USB drives and SD cards with Android <11 ([Issue #251], [PR #255])
* Sync translations from Weblate ([PR #250])

### Version 3.18

* Add support for reporting status when remote control is enabled ([Issue #246], [PR #247])

### Version 3.17

* Use in-place file overwrites on MediaProvider FUSE filesystems ([PR #245])
  * This works around an issue introduced with Android's 2026-09 security patches where external apps that previously opened a shared file lose permissions to it when it is synced.
  * This increases the chance of file corruption if BasicSync/Syncthing were to crash while the file was being written. However, it is impossible to work around this issue any other way due to Android's limitations.

### Version 3.16

* Avoid changing Syncthing's default log level when the app is set to debug mode ([PR #242])
  * Syncthing already has a builtin way to change this in Web UI -> Logs -> Debugging Facilities.
* Fix duplicate web UI javascript log messages caused by an interaction between chromium and gomobile ([PR #243])
* Update dependencies ([PR #244])

### Version 3.15

* There are no changes in this release. A new release is being created only because updating `metadata/version.txt` was inadvertently omitted from version 3.14.

### Version 3.14

* Update syncthing to 2.1.5 ([PR #241])
* Sync translations from Weblate ([PR #240])

### Version 3.13

* Update dependencies ([PR #239])
* Sync translations from Weblate ([PR #238])

### Version 3.12

* Add separate toggle for controlling if syncing is allowed when mobile data is roaming ([Issue #233], [PR #234])
  * This option is disabled by default.
* Sync translations from Weblate ([PR #235])

### Version 3.11

* Update golang to 1.27.0 ([PR #226], [PR #230])
* Add support for building the app on Windows ([PR #231])
* Update dependencies ([PR #232])
* Sync translations from Weblate ([PR #227])

### Version 3.10

* Add setting for turning off folder and device status information in the persistent notification ([Issue #219], [PR #220])
* Backport upstream fix for generating support bundles ([PR #221])
  * This was a regression introduced in Syncthing version 2.1.3.
* Fix git submodules not being rebuilt in certain scenarios ([PR #222])
* Sync translations from Weblate ([PR #225])

### Version 3.9

* Update syncthing to 2.1.3 ([PR #218])
* Sync translations from Weblate ([PR #217])

### Version 3.8

* Fix bug that led to inefficiency when renaming files in shared folders that use SAF ([Issue #214], [PR #215])
* Update dependencies ([PR #216])
* Sync translations from Weblate ([PR #211])

### Version 3.7

* Fix the "stop early when idle" feature not stopping early in some scenarios ([Issue #212], [PR #213])
  * This was a regression introduced in version 3.6.

### Version 3.6

* Align sync schedule intervals to Unix timestamp 0 ([Issue #207], [PR #208])
  * This ensures two devices running BasicSync with the same sync schedule settings will wake at the same time.

### Version 3.5

* Sync translations from Weblate ([PR #205])

### Version 3.4

* Update syncthing to 2.1.2 ([PR #200])
  * BasicSync now uses the upstream Syncthing defaults for the number of file hashers, but only for new installations. For existing installations, to use the upstream defaults, set hashers to 0 for every folder and also the default folder in Web UI -> Gear Icon -> Advanced.
* Add support for direct file access to SD cards and USB drives ([PR #201])
  * This is only supported on Android >=11.
  * Existing shared folders on external storage need to be removed and re-added to take advantage of this. They previously used Android's storage access framework (SAF).
* Change storage type wording to direct file access vs. SAF instead of internal vs. external ([PR #201])
* Automatically refresh folder selector if contents change while browsing ([PR #201])
* Fix opening folders containing file conflicts on SD cards and USB drives ([PR #201])
* Fix opening folders containing file conflicts when using SAF ([PR #201])
* Open folder picker to proper directory when granting missing SAF permissions after importing an existing configuration ([PR #201])
* Sync translations from Weblate ([PR #202], [PR #204])
* Clean up English translation strings ([PR #203])

### Version 3.3

* Update dynamic background color to match AOSP Settings ([PR #195])
* Fix back button background being opaque on QR code scanner screen ([PR #196])
* Update golang to 1.26.5 ([PR #199])
* Sync translations from Weblate ([PR #194])

### Version 3.2

* Add optional `INTERACT_ACROSS_USERS` permission to allow two copies of BasicSync installed in different users/profiles on the same device to communicate with each other over localhost on Android 17 ([Issue #192], [PR #193])

### Version 3.1

* Fix UI crash when viewing sync conflicts if the same file is reported multiple times ([Issue #188], [PR #189])
* Improve fade transition from loading spinner to the Syncthing web UI ([PR #190])
* Sync translations from Weblate ([PR #191])

### Version 3.0

* Add support for using Android's Storage Access Framework (SAF) to access external storage (eg. SD cards) ([PR #177], [PR #182])
  * This is less efficient and reliable than syncing to internal storage. Please read [the documentation](./README.md#external-storage) before using it.
* Update target API version to API 37 (Android 17) ([PR #179])
  * **Action required**: Android 17 now blocks local network connections by default, which in many cases forces sync traffic to pass through Syncthing's relay servers. Open the app to grant the new permission for allowing local network access again.
* Reduce minimum API version to API 26 (Android 8.0) ([Issue #165], [PR #167])
* Add workaround to fix file watchers on x86_64 (for Android emulator and other x86_64 devices) ([PR #174])
* Go up one level in the folder picker dialog when pressing back ([PR #166])
* Make back navigation icon filled to match Material 3 Expressive styling in Android's system settings ([PR #180])
* Show loading spinner when loading Syncthing's web UI ([PR #181])
* Add option to disable starting on boot ([Issue #170], [PR #183])
* Disable quick settings tile when app is not running ([Issue #172], [PR #184])
* Add separate notification channel for the persistent notification when Syncthing is stopped ([Issue #175], [PR #185])
* Update dependencies ([PR #187])
* Sync translations from Weblate ([PR #173], [PR #186])

### Version 2.4

* Disable floating web UI nav bar on Android TV to fix arrow button navigation ([PR #163])
  * This was a regression introduced in version 2.3.
* Close open dropdown menus in Syncthing's web UI when pressing back ([PR #164])

### Version 2.3

* Show device sync state in notification ([Issue #150], [PR #157])
* Make Syncthing's web UI edge to edge and remove duplicate app bar ([PR #159])
* Close open dialogs in Syncthing's web UI before closing the entire page when pressing back ([PR #160])
* Prevent Syncthing's web UI from reloading when switching between light and dark mode ([PR #161])
* Add support for the support bundle feature in Syncthing's web UI ([PR #162])
* Sync translations from Weblate ([PR #158])

### Version 2.2

* Add new option for completely disabling auto mode ([Issue #150], [PR #151])
* Show folder state and number of connected devices in notification ([Issue #150], [PR #152])
* Avoid showing QR scanner icon on Android TV ([PR #156])
* Update dependencies ([PR #154])
* Sync translations from Weblate ([PR #153])

### Version 2.1

* Add support for Android TV ([PR #146])
* Sync translations from Weblate ([PR #147])

### Version 2.0

* Port UI to Jetpack Compose and adopt Material 3 Expressive styling ([PR #140], [PR #142], [PR #143])
* Update syncthing to 2.1.1 ([PR #141])
* Fix potential ANR ("app not responding" warning) when using the Exit button if Syncthing shuts down slowly ([PR #135])
* Add basic notification for Syncthing's in-app alerts, like new devices requesting to connect ([PR #136])
* Fix error when importing a configuration zip before Syncthing starts for the first time ([PR #144])
* Update golang to 1.26.4 ([PR #145])
* Sync translations from Weblate ([PR #139])

### Version 1.30

* Fix exit button not working when app is in recents screen, but not currently open ([Issue #130], [PR #133])
* Fix crash when opening external links in the web UI and no browser is installed ([Issue #131], [PR #132])
* Sync translations from Weblate ([PR #134])

### Version 1.29

* Fix warnings about sync conflicts being shown for files that do not exist locally ([Issue #128], [PR #129])
* Sync translations from Weblate ([PR #127])

### Version 1.28

* Update syncthing to 2.1.0 ([PR #125])
* Add quick settings tile to cycle through auto mode, manually started, and manually stopped ([Issue #124], [PR #126])

### Version 1.27

* Add optional idle timer to stop Syncthing early when using sync schedule feature ([Issue #116], [PR #119])
* Update golang to 1.26.3 ([PR #120])
* Avoid unnecessary reevaluation of run conditions to reduce log spam ([PR #122])
* Fix titles of switch preferences being truncated when they don't fit ([PR #123])
* Sync translations from Weblate ([PR #121])

### Version 1.26

* Add new option to use time schedule only when running on battery power ([Issue #109], [PR #110])
* Minor bug fix for long-clickable preferences ([PR #113])
* Add fallback logic for devices running Linux kernel version <3.15 ([Issue #114], [PR #115])
* Use distinct version code for each APK split ([Issue #111], [PR #118])
* Sync translations from Weblate ([PR #117])

### Version 1.25

* Add optional button to persistent notification to exit the app entirely ([Issue #105], [PR #107])
* Sync translations from Weblate ([PR #106])

### Version 1.24

* Add support for reporting sync conflicts ([Issue #79], [PR #102])
* Update dependencies ([PR #103])
* Sync translations from Weblate ([PR #100])

### Version 1.23

* Resend persistent notification if it is inadvertently dismissed on Android 14+ ([Issue #98], [PR #99])
  * Folks who prefer to have no notification can still disable it from Android's settings.

### Version 1.22

* Switch to using exact alarms for the time schedule feature ([Issue #83], [PR #97])
* Sync translations from Weblate ([PR #94])

### Version 1.21

* Update syncthing to 2.0.16 ([PR #93])
* Fix time schedule feature to use the system's realtime clock that still advances while the device is in deep sleep ([Issue #83], [PR #84])
* Exclude Syncthing database during imports and exports ([Issue #86], [PR #85])
  * This prevents data loss when importing a config if the actual files in shared folders are missing. Syncthing will now download missing files instead of thinking they were deleted.
  * This also allows exporting the config on one device and importing it on a different device.
* Improve Android backup opt-out to also include D2D transfers since those cannot be done safely ([PR #87])
  * Users should use the builtin import/export mechanism instead.
* Prevent Syncthing from running when the local storage permission is denied ([Issue #86], [PR #88])
  * This prevents data loss because when the permission is denied, Android only hides files, not folders. `.stfolder` remains visible, so Syncthing would think all files were deleted.
* Fix folder picker button incorrectly being clickable when editing existing shared folder ([PR #89])
* Backport upstream golang fix to resolve crash on 32-bit devices running Android <11 ([PR #90])
* Update golang to 1.26.2 ([PR #92])
* Simplify workaround for avoiding pidfd crash on Android <=11 ([PR #91])
* Sync translations from Weblate ([PR #78])

### Version 1.20

* Stop automatically replacing `127.0.0.1` with `::1` for the GUI listen address ([PR #76])
  * This was originally intended to make the GUI dual-stack, but didn't actually work that way. Now, the default behavior matches upstream Syncthing.
* Fix sync protocol listen addresses being reset after a full restart of Syncthing ([Issue #75], [PR #77])
* Sync translations from Weblate ([PR #74])

### Version 1.19

* Fix Syncthing never running when location permissions are denied after setting up allowed Wi-Fi SSIDs ([Issue #68], [PR #73])

### Version 1.18

* Fix reproducible builds issue caused by a timestamp field in autogenerated Syncthing asset files ([PR #71])
* Sync translations from Weblate ([PR #70])

### Version 1.17

* Fix typo in English description of "Keep Syncthing alive" setting ([PR #67])
* Fix reproducible builds issue caused by overridden ldflags ([PR #69])

### Version 1.16

* Update dependencies ([PR #66])
* Sync translations from Weblate ([PR #63])

### Version 1.15

* Ensure that the background service automatically restarts after the app is killed ([PR #59])
  * This also fixes the app not restarting for GrapheneOS users when tapping the `Tap to restart apps that were optimized` notification after an OS update.
* Add support for allowing external apps to control when Syncthing runs via Android broadcasts ([PR #60])
  * This is disabled by default.
* Update golang to 1.26.1 ([PR #61])
* Sync translations from Weblate ([PR #62])

### Version 1.14

* Update syncthing to 2.0.15 ([PR #58])
* Switch to using upstream golang MTE fix ([PR #50])

### Version 1.13

* Fix Syncthing occasionally being incorrectly stopped ([Issue #54], [PR #56])
* Shut down Syncthing safely when Android prevents BasicSync's service from running ([PR #57])
* Sync translations from Weblate ([PR #53])

### Version 1.12

* Update Traditional Chinese (zh-TW) translations ([PR #48])
* Add descriptions for all translation strings ([PR #49])
* Sync translations from Weblate ([PR #51], [PR #52])

### Version 1.11

* Add Romanian translations ([PR #41], [PR #45])
* Add French translations ([PR #42], [PR #46])
* Add Hungarian translations ([PR #43], [PR #47])
* Display the reason syncthing is paused/stopped ([PR #44])

### Version 1.10

* Add option to respect Android's auto-sync data setting ([Issue #39], [PR #40])
  * This is enabled by default.

### Version 1.9

* Make configuration import atomic ([PR #37])
  * If the import fails, the existing configuration remains unchanged now.
* Add support for interval-based time schedule ([Issue #14], [Issue #36], [PR #38])

### Version 1.8

* Shut down all listening sockets when syncthing is paused ([Issue #26], [PR #27])
* Add support for importing and exporting encrypted zip files ([Issue #29], [PR #30], [PR #34])
* Ensure that the golang fork is always used, even if the host toolchain is newer ([PR #31])
* Update dependencies ([PR #32], [PR #33])
  * Includes quic-go update that fixes intermittent crashes.

### Version 1.7

* Reenable default proguard optimizations ([PR #21], [PR #22])
  * For folks who want to decode stack traces from log files, the mapping files are now included with the official releases in `mappings.tar.zst`
* Don't fail the build if some languages have missing strings in their translations ([PR #24])
* Add Romanian translations ([PR #23])
* Add support for Android's per-app language setting ([PR #25])

### Version 1.6

* Fix save button not being enabled after selecting a folder path or scanning a device QR code ([PR #15])
* Fix device ID not being filled in when scanning a QR code the second time after adding or editing a device ([PR #16])
* Fix QR code scanner button being clickable when editing an existing device ([PR #17])
* Add support for customizing the minimum battery level threshold ([Issue #14], [PR #18])
* Add support for run conditions based on network interface type or connected Wi-Fi network ([Issue #14], [PR #19])

### Version 1.5

* Enable MTE on supported devices ([Issue #12], [PR #13])

### Version 1.4

* Update syncthing to 2.0.14 ([PR #10])
* Disable badge (dot on launcher icon) for persistent notifications by default ([PR #11])
  * This only applies to new installs. For existing installs, this can be disabled from Android's notification settings for BasicSync's "Background services" notification channel.
* Update AGP to 9.0.0 ([PR #9])

### Version 1.3

* By default, don't run when Android's battery saver mode is enabled (configurable) ([PR #7])

### Version 1.2

* Consider plugged in device as charging (eg. when device reached charge limit) ([PR #3])
* Update syncthing to 2.0.13 ([PR #4])
* Backport upstream fix to skip point-to-point interfaces ([PR #5])
  * Reduces power consumption previously caused by use of the cellular interface when local discovery was enabled.
* Pause Syncthing instead of shutting it down by default ([PR #6])
  * Reduces power consumption caused by the initial folder scan at startup.
  * Makes the most difference when using large folders or when the network connection is unstable and frequently flapping.

### Version 1.1

* Update syncthing to 2.0.12 ([PR #2])

### Version 1.0

* Initial release

<!-- Do not manually edit the lines below. Use `./gradlew changelogUpdateLinks` to regenerate. -->
[Issue #12]: https://github.com/chenxiaolong/BasicSync/issues/12
[Issue #14]: https://github.com/chenxiaolong/BasicSync/issues/14
[Issue #26]: https://github.com/chenxiaolong/BasicSync/issues/26
[Issue #29]: https://github.com/chenxiaolong/BasicSync/issues/29
[Issue #36]: https://github.com/chenxiaolong/BasicSync/issues/36
[Issue #39]: https://github.com/chenxiaolong/BasicSync/issues/39
[Issue #54]: https://github.com/chenxiaolong/BasicSync/issues/54
[Issue #68]: https://github.com/chenxiaolong/BasicSync/issues/68
[Issue #75]: https://github.com/chenxiaolong/BasicSync/issues/75
[Issue #79]: https://github.com/chenxiaolong/BasicSync/issues/79
[Issue #83]: https://github.com/chenxiaolong/BasicSync/issues/83
[Issue #86]: https://github.com/chenxiaolong/BasicSync/issues/86
[Issue #98]: https://github.com/chenxiaolong/BasicSync/issues/98
[Issue #105]: https://github.com/chenxiaolong/BasicSync/issues/105
[Issue #109]: https://github.com/chenxiaolong/BasicSync/issues/109
[Issue #111]: https://github.com/chenxiaolong/BasicSync/issues/111
[Issue #114]: https://github.com/chenxiaolong/BasicSync/issues/114
[Issue #116]: https://github.com/chenxiaolong/BasicSync/issues/116
[Issue #124]: https://github.com/chenxiaolong/BasicSync/issues/124
[Issue #128]: https://github.com/chenxiaolong/BasicSync/issues/128
[Issue #130]: https://github.com/chenxiaolong/BasicSync/issues/130
[Issue #131]: https://github.com/chenxiaolong/BasicSync/issues/131
[Issue #150]: https://github.com/chenxiaolong/BasicSync/issues/150
[Issue #165]: https://github.com/chenxiaolong/BasicSync/issues/165
[Issue #170]: https://github.com/chenxiaolong/BasicSync/issues/170
[Issue #172]: https://github.com/chenxiaolong/BasicSync/issues/172
[Issue #175]: https://github.com/chenxiaolong/BasicSync/issues/175
[Issue #188]: https://github.com/chenxiaolong/BasicSync/issues/188
[Issue #192]: https://github.com/chenxiaolong/BasicSync/issues/192
[Issue #207]: https://github.com/chenxiaolong/BasicSync/issues/207
[Issue #212]: https://github.com/chenxiaolong/BasicSync/issues/212
[Issue #214]: https://github.com/chenxiaolong/BasicSync/issues/214
[Issue #219]: https://github.com/chenxiaolong/BasicSync/issues/219
[Issue #233]: https://github.com/chenxiaolong/BasicSync/issues/233
[Issue #246]: https://github.com/chenxiaolong/BasicSync/issues/246
[Issue #249]: https://github.com/chenxiaolong/BasicSync/issues/249
[Issue #251]: https://github.com/chenxiaolong/BasicSync/issues/251
[Issue #258]: https://github.com/chenxiaolong/BasicSync/issues/258
[Issue #263]: https://github.com/chenxiaolong/BasicSync/issues/263
[Issue #268]: https://github.com/chenxiaolong/BasicSync/issues/268
[Issue #275]: https://github.com/chenxiaolong/BasicSync/issues/275
[Issue #281]: https://github.com/chenxiaolong/BasicSync/issues/281
[Issue #304]: https://github.com/chenxiaolong/BasicSync/issues/304
[Issue #310]: https://github.com/chenxiaolong/BasicSync/issues/310
[PR #2]: https://github.com/chenxiaolong/BasicSync/pull/2
[PR #3]: https://github.com/chenxiaolong/BasicSync/pull/3
[PR #4]: https://github.com/chenxiaolong/BasicSync/pull/4
[PR #5]: https://github.com/chenxiaolong/BasicSync/pull/5
[PR #6]: https://github.com/chenxiaolong/BasicSync/pull/6
[PR #7]: https://github.com/chenxiaolong/BasicSync/pull/7
[PR #9]: https://github.com/chenxiaolong/BasicSync/pull/9
[PR #10]: https://github.com/chenxiaolong/BasicSync/pull/10
[PR #11]: https://github.com/chenxiaolong/BasicSync/pull/11
[PR #13]: https://github.com/chenxiaolong/BasicSync/pull/13
[PR #15]: https://github.com/chenxiaolong/BasicSync/pull/15
[PR #16]: https://github.com/chenxiaolong/BasicSync/pull/16
[PR #17]: https://github.com/chenxiaolong/BasicSync/pull/17
[PR #18]: https://github.com/chenxiaolong/BasicSync/pull/18
[PR #19]: https://github.com/chenxiaolong/BasicSync/pull/19
[PR #21]: https://github.com/chenxiaolong/BasicSync/pull/21
[PR #22]: https://github.com/chenxiaolong/BasicSync/pull/22
[PR #23]: https://github.com/chenxiaolong/BasicSync/pull/23
[PR #24]: https://github.com/chenxiaolong/BasicSync/pull/24
[PR #25]: https://github.com/chenxiaolong/BasicSync/pull/25
[PR #27]: https://github.com/chenxiaolong/BasicSync/pull/27
[PR #30]: https://github.com/chenxiaolong/BasicSync/pull/30
[PR #31]: https://github.com/chenxiaolong/BasicSync/pull/31
[PR #32]: https://github.com/chenxiaolong/BasicSync/pull/32
[PR #33]: https://github.com/chenxiaolong/BasicSync/pull/33
[PR #34]: https://github.com/chenxiaolong/BasicSync/pull/34
[PR #37]: https://github.com/chenxiaolong/BasicSync/pull/37
[PR #38]: https://github.com/chenxiaolong/BasicSync/pull/38
[PR #40]: https://github.com/chenxiaolong/BasicSync/pull/40
[PR #41]: https://github.com/chenxiaolong/BasicSync/pull/41
[PR #42]: https://github.com/chenxiaolong/BasicSync/pull/42
[PR #43]: https://github.com/chenxiaolong/BasicSync/pull/43
[PR #44]: https://github.com/chenxiaolong/BasicSync/pull/44
[PR #45]: https://github.com/chenxiaolong/BasicSync/pull/45
[PR #46]: https://github.com/chenxiaolong/BasicSync/pull/46
[PR #47]: https://github.com/chenxiaolong/BasicSync/pull/47
[PR #48]: https://github.com/chenxiaolong/BasicSync/pull/48
[PR #49]: https://github.com/chenxiaolong/BasicSync/pull/49
[PR #50]: https://github.com/chenxiaolong/BasicSync/pull/50
[PR #51]: https://github.com/chenxiaolong/BasicSync/pull/51
[PR #52]: https://github.com/chenxiaolong/BasicSync/pull/52
[PR #53]: https://github.com/chenxiaolong/BasicSync/pull/53
[PR #56]: https://github.com/chenxiaolong/BasicSync/pull/56
[PR #57]: https://github.com/chenxiaolong/BasicSync/pull/57
[PR #58]: https://github.com/chenxiaolong/BasicSync/pull/58
[PR #59]: https://github.com/chenxiaolong/BasicSync/pull/59
[PR #60]: https://github.com/chenxiaolong/BasicSync/pull/60
[PR #61]: https://github.com/chenxiaolong/BasicSync/pull/61
[PR #62]: https://github.com/chenxiaolong/BasicSync/pull/62
[PR #63]: https://github.com/chenxiaolong/BasicSync/pull/63
[PR #66]: https://github.com/chenxiaolong/BasicSync/pull/66
[PR #67]: https://github.com/chenxiaolong/BasicSync/pull/67
[PR #69]: https://github.com/chenxiaolong/BasicSync/pull/69
[PR #70]: https://github.com/chenxiaolong/BasicSync/pull/70
[PR #71]: https://github.com/chenxiaolong/BasicSync/pull/71
[PR #73]: https://github.com/chenxiaolong/BasicSync/pull/73
[PR #74]: https://github.com/chenxiaolong/BasicSync/pull/74
[PR #76]: https://github.com/chenxiaolong/BasicSync/pull/76
[PR #77]: https://github.com/chenxiaolong/BasicSync/pull/77
[PR #78]: https://github.com/chenxiaolong/BasicSync/pull/78
[PR #84]: https://github.com/chenxiaolong/BasicSync/pull/84
[PR #85]: https://github.com/chenxiaolong/BasicSync/pull/85
[PR #87]: https://github.com/chenxiaolong/BasicSync/pull/87
[PR #88]: https://github.com/chenxiaolong/BasicSync/pull/88
[PR #89]: https://github.com/chenxiaolong/BasicSync/pull/89
[PR #90]: https://github.com/chenxiaolong/BasicSync/pull/90
[PR #91]: https://github.com/chenxiaolong/BasicSync/pull/91
[PR #92]: https://github.com/chenxiaolong/BasicSync/pull/92
[PR #93]: https://github.com/chenxiaolong/BasicSync/pull/93
[PR #94]: https://github.com/chenxiaolong/BasicSync/pull/94
[PR #97]: https://github.com/chenxiaolong/BasicSync/pull/97
[PR #99]: https://github.com/chenxiaolong/BasicSync/pull/99
[PR #100]: https://github.com/chenxiaolong/BasicSync/pull/100
[PR #102]: https://github.com/chenxiaolong/BasicSync/pull/102
[PR #103]: https://github.com/chenxiaolong/BasicSync/pull/103
[PR #106]: https://github.com/chenxiaolong/BasicSync/pull/106
[PR #107]: https://github.com/chenxiaolong/BasicSync/pull/107
[PR #110]: https://github.com/chenxiaolong/BasicSync/pull/110
[PR #113]: https://github.com/chenxiaolong/BasicSync/pull/113
[PR #115]: https://github.com/chenxiaolong/BasicSync/pull/115
[PR #117]: https://github.com/chenxiaolong/BasicSync/pull/117
[PR #118]: https://github.com/chenxiaolong/BasicSync/pull/118
[PR #119]: https://github.com/chenxiaolong/BasicSync/pull/119
[PR #120]: https://github.com/chenxiaolong/BasicSync/pull/120
[PR #121]: https://github.com/chenxiaolong/BasicSync/pull/121
[PR #122]: https://github.com/chenxiaolong/BasicSync/pull/122
[PR #123]: https://github.com/chenxiaolong/BasicSync/pull/123
[PR #125]: https://github.com/chenxiaolong/BasicSync/pull/125
[PR #126]: https://github.com/chenxiaolong/BasicSync/pull/126
[PR #127]: https://github.com/chenxiaolong/BasicSync/pull/127
[PR #129]: https://github.com/chenxiaolong/BasicSync/pull/129
[PR #132]: https://github.com/chenxiaolong/BasicSync/pull/132
[PR #133]: https://github.com/chenxiaolong/BasicSync/pull/133
[PR #134]: https://github.com/chenxiaolong/BasicSync/pull/134
[PR #135]: https://github.com/chenxiaolong/BasicSync/pull/135
[PR #136]: https://github.com/chenxiaolong/BasicSync/pull/136
[PR #139]: https://github.com/chenxiaolong/BasicSync/pull/139
[PR #140]: https://github.com/chenxiaolong/BasicSync/pull/140
[PR #141]: https://github.com/chenxiaolong/BasicSync/pull/141
[PR #142]: https://github.com/chenxiaolong/BasicSync/pull/142
[PR #143]: https://github.com/chenxiaolong/BasicSync/pull/143
[PR #144]: https://github.com/chenxiaolong/BasicSync/pull/144
[PR #145]: https://github.com/chenxiaolong/BasicSync/pull/145
[PR #146]: https://github.com/chenxiaolong/BasicSync/pull/146
[PR #147]: https://github.com/chenxiaolong/BasicSync/pull/147
[PR #151]: https://github.com/chenxiaolong/BasicSync/pull/151
[PR #152]: https://github.com/chenxiaolong/BasicSync/pull/152
[PR #153]: https://github.com/chenxiaolong/BasicSync/pull/153
[PR #154]: https://github.com/chenxiaolong/BasicSync/pull/154
[PR #156]: https://github.com/chenxiaolong/BasicSync/pull/156
[PR #157]: https://github.com/chenxiaolong/BasicSync/pull/157
[PR #158]: https://github.com/chenxiaolong/BasicSync/pull/158
[PR #159]: https://github.com/chenxiaolong/BasicSync/pull/159
[PR #160]: https://github.com/chenxiaolong/BasicSync/pull/160
[PR #161]: https://github.com/chenxiaolong/BasicSync/pull/161
[PR #162]: https://github.com/chenxiaolong/BasicSync/pull/162
[PR #163]: https://github.com/chenxiaolong/BasicSync/pull/163
[PR #164]: https://github.com/chenxiaolong/BasicSync/pull/164
[PR #166]: https://github.com/chenxiaolong/BasicSync/pull/166
[PR #167]: https://github.com/chenxiaolong/BasicSync/pull/167
[PR #173]: https://github.com/chenxiaolong/BasicSync/pull/173
[PR #174]: https://github.com/chenxiaolong/BasicSync/pull/174
[PR #177]: https://github.com/chenxiaolong/BasicSync/pull/177
[PR #179]: https://github.com/chenxiaolong/BasicSync/pull/179
[PR #180]: https://github.com/chenxiaolong/BasicSync/pull/180
[PR #181]: https://github.com/chenxiaolong/BasicSync/pull/181
[PR #182]: https://github.com/chenxiaolong/BasicSync/pull/182
[PR #183]: https://github.com/chenxiaolong/BasicSync/pull/183
[PR #184]: https://github.com/chenxiaolong/BasicSync/pull/184
[PR #185]: https://github.com/chenxiaolong/BasicSync/pull/185
[PR #186]: https://github.com/chenxiaolong/BasicSync/pull/186
[PR #187]: https://github.com/chenxiaolong/BasicSync/pull/187
[PR #189]: https://github.com/chenxiaolong/BasicSync/pull/189
[PR #190]: https://github.com/chenxiaolong/BasicSync/pull/190
[PR #191]: https://github.com/chenxiaolong/BasicSync/pull/191
[PR #193]: https://github.com/chenxiaolong/BasicSync/pull/193
[PR #194]: https://github.com/chenxiaolong/BasicSync/pull/194
[PR #195]: https://github.com/chenxiaolong/BasicSync/pull/195
[PR #196]: https://github.com/chenxiaolong/BasicSync/pull/196
[PR #199]: https://github.com/chenxiaolong/BasicSync/pull/199
[PR #200]: https://github.com/chenxiaolong/BasicSync/pull/200
[PR #201]: https://github.com/chenxiaolong/BasicSync/pull/201
[PR #202]: https://github.com/chenxiaolong/BasicSync/pull/202
[PR #203]: https://github.com/chenxiaolong/BasicSync/pull/203
[PR #204]: https://github.com/chenxiaolong/BasicSync/pull/204
[PR #205]: https://github.com/chenxiaolong/BasicSync/pull/205
[PR #208]: https://github.com/chenxiaolong/BasicSync/pull/208
[PR #211]: https://github.com/chenxiaolong/BasicSync/pull/211
[PR #213]: https://github.com/chenxiaolong/BasicSync/pull/213
[PR #215]: https://github.com/chenxiaolong/BasicSync/pull/215
[PR #216]: https://github.com/chenxiaolong/BasicSync/pull/216
[PR #217]: https://github.com/chenxiaolong/BasicSync/pull/217
[PR #218]: https://github.com/chenxiaolong/BasicSync/pull/218
[PR #220]: https://github.com/chenxiaolong/BasicSync/pull/220
[PR #221]: https://github.com/chenxiaolong/BasicSync/pull/221
[PR #222]: https://github.com/chenxiaolong/BasicSync/pull/222
[PR #225]: https://github.com/chenxiaolong/BasicSync/pull/225
[PR #226]: https://github.com/chenxiaolong/BasicSync/pull/226
[PR #227]: https://github.com/chenxiaolong/BasicSync/pull/227
[PR #230]: https://github.com/chenxiaolong/BasicSync/pull/230
[PR #231]: https://github.com/chenxiaolong/BasicSync/pull/231
[PR #232]: https://github.com/chenxiaolong/BasicSync/pull/232
[PR #234]: https://github.com/chenxiaolong/BasicSync/pull/234
[PR #235]: https://github.com/chenxiaolong/BasicSync/pull/235
[PR #238]: https://github.com/chenxiaolong/BasicSync/pull/238
[PR #239]: https://github.com/chenxiaolong/BasicSync/pull/239
[PR #240]: https://github.com/chenxiaolong/BasicSync/pull/240
[PR #241]: https://github.com/chenxiaolong/BasicSync/pull/241
[PR #242]: https://github.com/chenxiaolong/BasicSync/pull/242
[PR #243]: https://github.com/chenxiaolong/BasicSync/pull/243
[PR #244]: https://github.com/chenxiaolong/BasicSync/pull/244
[PR #245]: https://github.com/chenxiaolong/BasicSync/pull/245
[PR #247]: https://github.com/chenxiaolong/BasicSync/pull/247
[PR #248]: https://github.com/chenxiaolong/BasicSync/pull/248
[PR #250]: https://github.com/chenxiaolong/BasicSync/pull/250
[PR #253]: https://github.com/chenxiaolong/BasicSync/pull/253
[PR #254]: https://github.com/chenxiaolong/BasicSync/pull/254
[PR #255]: https://github.com/chenxiaolong/BasicSync/pull/255
[PR #256]: https://github.com/chenxiaolong/BasicSync/pull/256
[PR #257]: https://github.com/chenxiaolong/BasicSync/pull/257
[PR #259]: https://github.com/chenxiaolong/BasicSync/pull/259
[PR #260]: https://github.com/chenxiaolong/BasicSync/pull/260
[PR #261]: https://github.com/chenxiaolong/BasicSync/pull/261
[PR #262]: https://github.com/chenxiaolong/BasicSync/pull/262
[PR #264]: https://github.com/chenxiaolong/BasicSync/pull/264
[PR #265]: https://github.com/chenxiaolong/BasicSync/pull/265
[PR #266]: https://github.com/chenxiaolong/BasicSync/pull/266
[PR #269]: https://github.com/chenxiaolong/BasicSync/pull/269
[PR #270]: https://github.com/chenxiaolong/BasicSync/pull/270
[PR #272]: https://github.com/chenxiaolong/BasicSync/pull/272
[PR #273]: https://github.com/chenxiaolong/BasicSync/pull/273
[PR #274]: https://github.com/chenxiaolong/BasicSync/pull/274
[PR #276]: https://github.com/chenxiaolong/BasicSync/pull/276
[PR #277]: https://github.com/chenxiaolong/BasicSync/pull/277
[PR #278]: https://github.com/chenxiaolong/BasicSync/pull/278
[PR #279]: https://github.com/chenxiaolong/BasicSync/pull/279
[PR #282]: https://github.com/chenxiaolong/BasicSync/pull/282
[PR #283]: https://github.com/chenxiaolong/BasicSync/pull/283
[PR #287]: https://github.com/chenxiaolong/BasicSync/pull/287
[PR #288]: https://github.com/chenxiaolong/BasicSync/pull/288
[PR #289]: https://github.com/chenxiaolong/BasicSync/pull/289
[PR #291]: https://github.com/chenxiaolong/BasicSync/pull/291
[PR #292]: https://github.com/chenxiaolong/BasicSync/pull/292
[PR #293]: https://github.com/chenxiaolong/BasicSync/pull/293
[PR #294]: https://github.com/chenxiaolong/BasicSync/pull/294
[PR #295]: https://github.com/chenxiaolong/BasicSync/pull/295
[PR #296]: https://github.com/chenxiaolong/BasicSync/pull/296
[PR #298]: https://github.com/chenxiaolong/BasicSync/pull/298
[PR #300]: https://github.com/chenxiaolong/BasicSync/pull/300
[PR #301]: https://github.com/chenxiaolong/BasicSync/pull/301
[PR #303]: https://github.com/chenxiaolong/BasicSync/pull/303
[PR #305]: https://github.com/chenxiaolong/BasicSync/pull/305
[PR #306]: https://github.com/chenxiaolong/BasicSync/pull/306
[PR #308]: https://github.com/chenxiaolong/BasicSync/pull/308
[PR #311]: https://github.com/chenxiaolong/BasicSync/pull/311
[PR #312]: https://github.com/chenxiaolong/BasicSync/pull/312
[PR #313]: https://github.com/chenxiaolong/BasicSync/pull/313
[PR #314]: https://github.com/chenxiaolong/BasicSync/pull/314
[PR #315]: https://github.com/chenxiaolong/BasicSync/pull/315
[PR #316]: https://github.com/chenxiaolong/BasicSync/pull/316
