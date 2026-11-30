# Google Play PairIP licence check (Fish Pop analysis)

Static analysis of `com.fish.pop.triple.sort.puzzle` (Fish Pop 1.0.5, Play Store split APK), explaining why launching the game requires a signed-in Google Play Store on the device and how that interacts with Shinkan's `game PKG hide com.android.vending` rule ([SPEC.md](SPEC.md) §4.8).

## Summary

Fish Pop contains no Play Games Services SDK (`com.google.android.gms.games.*`) and no native `libpairipcore.so`. The only code requiring Google Play at startup is Google Play's **PairIP** licence check injected into `classes.dex` (`com.pairip.*`).

The exact call that makes a signed-in Google Play account mandatory to load the game is a raw Binder IPC transaction inside `com.pairip.licensecheck.LicenseClient.checkLicenseInternal(IBinder)`:

```java
licensingServiceBinder.transact(
    2, // TRANSACTION_CHECK_LICENSE_V2 on com.android.vending.licensing.ILicensingService
    inputParcel, // interface descriptor, "com.fish.pop.triple.sort.puzzle", ILicenseV2ResultListener, Bundle
    replyParcel,
    0
);
```

## Manifest hooks

Google Play's distribution pipeline adds the following to `AndroidManifest.xml`:

- `<application android:name="com.pairip.application.Application">`
- `<activity android:name="com.pairip.licensecheck.LicenseActivity" android:exported="false" />`
- `<uses-permission android:name="com.android.vending.CHECK_LICENSE" />`

`com.pairip.licensecheck.LicenseContentProvider` is compiled into `classes.dex` (calling the same `LicenseClient.checkLicense(Context)` in `onCreate()`), but is not declared in this APK's manifest. No other class across `classes.dex`–`classes7.dex` references `com.pairip.*`.

## Startup call chain

### 1. Entry point

`com.pairip.application.Application.attachBaseContext(Context)` runs before any activity or Unity engine initialisation and calls:

```java
com.pairip.licensecheck.LicenseClient.checkLicense(context);
```

`checkLicense(Context)` skips isolated processes (`Process.isIsolated()`), then posts `LicenseClient.getInstance(context).initializeLicenseCheck()` onto a dedicated `HandlerThread` (`"LicenseClient"`).

### 2. Local installer check

With `licenseCheckState == CHECK_REQUIRED` and `localCheckEnabled == true`, `initializeLicenseCheck()` runs `performLocalInstallerCheck()` on a background thread:

1. On Android below API 30, returns `false`.
2. If `ApplicationInfo.flags` includes `FLAG_SYSTEM` (`0x1`) or `FLAG_UPDATED_SYSTEM_APP` (`0x80`), returns `true`.
3. Otherwise calls `PackageManager.getInstallSourceInfo("com.fish.pop.triple.sort.puzzle").getInstallingPackageName()` and checks whether it equals `"com.android.vending"`.

This splits startup into two paths:

| `performLocalInstallerCheck()` | Next state | Service bound in `com.android.vending` | Failure behaviour |
| --- | --- | --- | --- |
| `true` (installed by Play Store) | `LOCAL_CHECK_OK` | `com.android.vending.licensing.IBackgroundLicensingService` | Best-effort report (`TRANSACTION_REPORT_SUCCESSFUL_LICENSE_CHECK = 3`); errors are logged and ignored (`ignoreErrorOnFinalFailure = true`). |
| `false` (sideloaded via `adb`, Aurora Store, etc., or API < 30) | `CHECK_REQUIRED` | `com.android.vending.licensing.ILicensingService` | Full licence verification required; any bind failure, error, or `NOT_LICENSED` terminates the app. |

### 3. Binder call to Play Store

When the local check does not pass, `LicenseClient.bindToLicensingService(false)` calls `Context.bindService` with:

- package: `"com.android.vending"`
- action: `"com.android.vending.licensing.ILicensingService"`

Once `onServiceConnected` fires, `checkLicenseInternal(IBinder)` writes a `Parcel` via `populateInputDataForLicenseCheckV2`:

1. `writeInterfaceToken(binder.getInterfaceDescriptor())`
2. `writeString("com.fish.pop.triple.sort.puzzle")`
3. `writeStrongBinder(resultListener.asBinder())` (`com.pairip.licensecheck.ILicenseV2ResultListener`)
4. `Bundle` flag (`0` unless `customTrialEndTriggered` is set, in which case a `Bundle` containing `end_custom_trial = true`)

and invokes `IBinder.transact(2, inputData, reply, 0)` (`TRANSACTION_CHECK_LICENSE_V2`).

### 4. Response handling and enforcement

Play Store (`com.android.vending`) verifies whether a signed-in Google account on the device holds a licence for `com.fish.pop.triple.sort.puzzle` and invokes `ILicenseV2ResultListener.verifyLicense(int responseCode, Bundle responsePayload)`, which delegates to `LicenseClient.processResponse(int, Bundle)`:

- **`0` (`LICENSED`)**:
  `LicenseResponseHelper.validateResponse(responsePayload, packageName)` decodes the three-part JWS in `responsePayload.getString("LICENSE_DATA")`, requires `"alg": "RS256"`, verifies the `SHA256withRSA` signature against the RSA-2048 public key hardcoded in `LicenseClient.licensePubKey`, and checks `"packageName"` matches `"com.fish.pop.triple.sort.puzzle"`. If `repeatedCheckEnabled` is `true` and the payload contains `repeatedCheckDurationToRetryMillis` and `repeatedCheckTimeToRetryMillis`, the state becomes `REPEATED_CHECK_REQUIRED` and another `ILicensingService` check is scheduled; otherwise the state becomes `FULL_CHECK_OK`.
- **`2` (`NOT_LICENSED` — e.g. no signed-in Play account, or account does not own the app)**:
  Reads `PendingIntent` from `responsePayload.getParcelable("PAYWALL_INTENT")` and calls `startPaywallActivity(pendingIntent)`:
  1. Calls `scheduleAppShutdown()`, scheduling `System.exit(0)` after 30 s (`EVENTUAL_SHUTDOWN_DELAY_MILLIS = 30000`) regardless of UI state.
  2. If the app is in the background, exits immediately (`System.exit(0)`).
  3. Starts `com.pairip.licensecheck.LicenseActivity` with `ActivityType.PAYWALL`, which sends the Play Store `PendingIntent` (opening Play's sign-in / acquisition flow) and immediately calls `closeApp()` (`ActivityManager.AppTask.finishAndRemoveTask()` on every task followed by `System.exit(0)`).
- **`3` (`ERROR_INVALID_PACKAGE_NAME`), any other code, or signature/JSON failure**:
  Calls `handleError()`, which starts `LicenseActivity` with `ActivityType.ERROR_DIALOG` and schedules the 30 s shutdown.
- **Bind failure or `DeadObjectException`** (e.g. Play Store absent, disabled, or hidden via `DevicePolicyManager.setApplicationHidden`):
  `retryOrThrow()` retries up to `MAX_RETRIES = 3` times with `RETRY_DELAY_MILLIS = 2000` ms between attempts, then calls `handleError()` → `LicenseActivity` (`ActivityType.ERROR_DIALOG`), showing *"Something went wrong — Check that Google Play is enabled on your device and that you're using an up-to-date version before opening the app."* with a single non-cancelable **Close** button that exits the app.

## Implications for Shinkan

- Hiding `com.android.vending` during a game's session (`game PKG hide com.android.vending`, [SPEC.md](SPEC.md) §4.8) breaks startup for any PairIP-protected game whose installer is not `com.android.vending`, because `bindService` to `com.android.vending.licensing.ILicensingService` fails and triggers the error dialog and exit.
- When installed directly from Google Play (`getInstallingPackageName() == "com.android.vending"`) on Android 11+ (API 30+), `performLocalInstallerCheck()` passes locally and `LicenseClient` ignores failures of `IBackgroundLicensingService` (`ignoreErrorOnFinalFailure = true`).
