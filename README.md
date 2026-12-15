# LuxSMS — Android SMS application

LuxSMS is a native Kotlin + Jetpack Compose SMS client with an obsidian / ice-glass interface. It is designed to be built by Android Studio or the included GitHub Actions workflow.

## Included

- Compose messaging dashboard, conversation view, contact browser, search, and sound-import/preview screen.
- Android SMS provider integration for reading threads and history, sending SMS, and persisting sent messages.
- `SMS_DELIVER` broadcast receiver that stores incoming SMS in the system SMS provider when LuxSMS is the default SMS handler.
- Contacts Provider integration with local duplicate-number suppression.
- Runtime permission prompts and Android default-SMS-role request.
- Custom audio file selection and preview (notification channel sound routing is governed by Android).
- GitHub Actions workflow to compile a debug APK and upload it as an artifact.

## Build locally

1. Install Android Studio (Ladybug or newer), Android SDK Platform 35, and JDK 17.
2. Open this folder in Android Studio and allow Gradle sync.
3. Run `:app:assembleDebug`, or use **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow in `.github/workflows/android.yml` runs `gradle assembleDebug` and publishes the debug APK artifact on pushes and pull requests.

## Device setup

1. Install the APK on an Android phone with cellular/SMS capability.
2. Open LuxSMS, grant SMS and Contacts permissions, and choose **Set default**. Android only permits a default SMS handler to fully manage incoming SMS and the system SMS database.
3. Use the Messages tab to open a thread, or Contacts to start a new SMS. Carrier service and a valid SIM are required to send/receive SMS.
4. Sound Studio can import and preview audio. Android notification channel sound behavior is controlled by the OS; changing an already-created channel's sound may require the user to edit or recreate that channel in system settings.

## Platform limitations and scope

- SMS support is implemented through Android's public telephony APIs. MMS delivery is not implemented in this starter release; the manifest declares the WAP push receiver but it intentionally does not parse MMS payloads.
- Group SMS behavior depends on carrier/device support. Delivery reports are not yet surfaced in the UI.
- Number blocking is not exposed through a public API for ordinary third-party apps; use the system Phone/Messages blocking controls.
- Per-contact notification channels, full backup/restore, encrypted local database, and a full automated device test matrix are not included yet.
- The app does not claim end-to-end encryption and does not upload contacts or messages.

## Permissions

`READ_SMS`, `RECEIVE_SMS`, and `SEND_SMS` are requested at runtime. `READ_CONTACTS` is optional for the Contacts tab. `POST_NOTIFICATIONS` is requested on Android 13+. SMS role eligibility and Google Play distribution are subject to Android and Play policy; this project is intended for local development/testing and must be reviewed against current distribution requirements before publishing.

## GitHub build

Push this folder to a GitHub repository. The workflow builds on `push` and `pull_request`; download **LuxSMS-debug-apk** from the workflow run's Artifacts section. GitHub-hosted runners build the APK; signing/release configuration is deliberately not included. Add a protected signing secret and a release workflow before distributing a production APK.
