# Universal Data Recovery Pro

Mobile-first starter project. Includes a light-themed interface, file-type filters, scan progress, selection, preview, and a GitHub Actions workflow that builds a debug Android APK.

## Build from an Android phone

1. Sign in at https://github.com and create a **public or private** repository.
2. Upload the contents of this ZIP to the repository (not the ZIP itself). On GitHub mobile web, use **Add file → Upload files**.
3. Open the **Actions** tab and enable workflows if GitHub asks.
4. Open the workflow named **Build Android APK** and choose **Run workflow**.
5. When it finishes, open the run and download the `universal-data-recovery-debug-apk` artifact.
6. Extract the artifact ZIP on your phone and install the APK. Android may ask you to allow installs from your browser/files app.

## Current technical scope

This starter app can browse files the user explicitly selects through Android/browser file picker, show previews where the browser supports them, filter by file type, and export selected items to a separate recovered-download area.

It cannot discover files that were permanently deleted before the app was installed, bypass Android scoped-storage permissions, or recover data from formatted/overwritten storage. Those capabilities require a purpose-built native recovery engine, appropriate device access, and in many cases root or forensic-level access. WhatsApp media can only be browsed where Android grants access.

## Next development stages

- Add native Android Storage Access Framework integration for folder selection.
- Add app-private recovered-file management and deletion controls.
- Add metadata-based scan and duplicate detection.
- Evaluate a native recovery module for supported devices and permissions.
