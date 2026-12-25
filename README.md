# AVENCODE

Standalone Antigravity CLI Chatbot & Linux Coding Studio for Android (`com.avencode.android`), ported cleanly from the real, device-verified Venom Ai Tasks Tab + Live Activity + PRoot architecture.

## Highlights
- **Real ARM64 Linux PRoot Engine (~400 MB):** Full Debian Bookworm ARM64 RootFS with Node.js 22, npm, Python 3, Git, ripgrep, jq, sqlite3, and real Antigravity CLI (`agy`). Includes live download/extract telemetry, mirror fallback, and zero-redownload Soft-Repair.
- **Persistent External Auth Vault:** Bind-mounts `filesDir/agy_auth_vault` strictly to `/root/.config`, `/root/.local/state`, `/root/.antigravity`, and `/root/.agy` (never `/root/.local/share` wholesale).
- **Real Linux PTY Google OAuth:** Spawns `agy login` inside a real `python3` `pty.openpty()` TTY, opens the OAuth URL in Chrome Custom Tabs, extracts `?code=...`, and pipes the code directly into the active PKCE session.
- **Bridge Identity & Port Isolation:** Verifies `/v1/ping` identity (`venom-agy-bridge` + `authLoginSupported: true`) and automatically falls back from `:8787` to `:8797` if occupied.
- **Live Activity, Approvals & ShadowGit Undo:** Real NDJSON `/v1/chat/stream` + `transcript.jsonl` tailing with secret masking, collapsible step pills, inline diffs, `PreToolUse` command approval hooks, detached process-group Stop, `ShadowGit` 1-tap rollback, and SQLite WAL persistence.
- **Obsidian Studio UI:** Jetpack Compose + Material 3 with Dark Obsidian Studio default and matched crisp Light Mode, explicit `LocalContentColor` everywhere, and zero emojis.

## Build
```bash
python3 scripts/check_zero_emoji.py
gradle testDebugUnitTest assembleDebug --build-cache --parallel -x lintDebug
```

## CI/CD
Push to `main` or dispatch `.github/workflows/android-debug.yml` to verify zero-emoji policy, bundle ARM64 `libproot.so`, run unit tests, build `app-debug.apk`, and upload it as an artifact.
