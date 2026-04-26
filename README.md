# ReadEra to Anki

Small repo with two pieces:

- an Android word-capture app
- a Python pipeline that turns ReadEra backups into Anki decks

## Android app

- Captures selected text from other apps through `PROCESS_TEXT`
- Stores words locally in SQLite
- Shows saved captures on the main screen
- Requests all-files access on Android 11+ for local database access

## Python pipeline

- Reads the latest ReadEra backup from `readera-backups/`
- Extracts citations for a chosen book title
- Calls Gemini to simplify definitions and generate examples
- Writes an Anki package into `result/`

## Layout

- `word-capture/` - Android app source
- `src/` - Python pipeline modules
- `process.py` - Python entrypoint
- `flake.nix` - Nix dev shells for Android and Python work

## Run Android

```bash
cd word-capture
./gradlew assembleDebug
```

## Run Python

```bash
python process.py "Book Title"
```

Needs `GEMINI_API_KEY` in the environment and a ReadEra backup in `readera-backups/`.

## Notes

- The app is still rough. Expect bare-bones UI.
- `Capture Word` appears in the text selection menu in supported apps.
- Python output goes to `result/*.apkg`.
