
# Word Capture

Small Android app for saving selected words.

## What it does

- Captures text shared from other apps through `PROCESS_TEXT`
- Stores captured words in a local SQLite database
- Shows saved captures in the main screen
- Requests all-files storage access on Android 11+ because the app uses a local database file

## Project layout

- `word-capture/` - Android app source
- `flake.nix` - Nix dev shells for Android and Python work

## Run it

```bash
cd word-capture
./gradlew assembleDebug
```

## Notes

- The app is still rough. Expect bare-bones UI.
- `Capture Word` appears in the text selection menu in supported apps.
