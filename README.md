# iCall Manager Pro — Android 11
Native Android dialer starter project with iPhone-inspired animated keypad, contacts search, call history, and default dialer role request.

## Build APK with GitHub
1. Create a new GitHub repository.
2. Upload the contents of this project ZIP.
3. Open Actions and run **Build iCall Manager Pro APK**.
4. Download the `iCall-Manager-Pro-APK` artifact from the completed workflow.
5. Extract it and install `app-debug.apk`.

## Notes
- Android asks the user to approve this app as the default phone app. The app does not silently change the default.
- Contacts and call-log access are permission-gated.
- Call history and call placement depend on Android permission and role approval.
- Android/OEM call audio recording is restricted and not reliably available to third-party dialers. This project does not secretly record calls or bypass restrictions. The recordings screen allows opening audio files already saved on the device.
- This is a starter implementation; verify call UI behavior on the target handset before daily use.
