# AVENCODE Agent Rules & Architecture Contract

## Core Rules
1. **Zero fake/stub code:** Never replace `VenomLinuxEnvManager`, `VenomBridgeService`, `venom_agy_bridge.mjs`, `AgyAuthPersistenceMirror`, or `AgyLiveActivityRuntime` with mock implementations.
2. **External Auth Vault invariant:** Bind-mount ONLY `/root/.config`, `/root/.local/state`, `/root/.antigravity`, and `/root/.agy`. NEVER bind-mount `/root/.local/share` wholesale (breaks `agy` runtime symlinks).
3. **Bridge identity invariant:** Keep `/v1/ping` returning `service: "venom-agy-bridge"` and `authLoginSupported: true` with port isolation fallback `8787 -> 8797`.
4. **Zero-emoji policy:** Run `python3 scripts/check_zero_emoji.py` before committing. No emojis anywhere under `app/src/`.
5. **Contrast invariant:** Every custom surface and the root `AvencodeTheme` must provide `LocalContentColor` explicitly so dark/light text is always legible.
6. **Foreground Service compliance:** `AgyTaskForegroundService` uses `FOREGROUND_SERVICE_TYPE_DATA_SYNC` and catches Android 14+ background-start exceptions gracefully.

## Key Modules
- `app/src/main/assets/venom_agy_bridge.mjs` — Real Node.js HTTP/NDJSON bridge with `python3 pty.openpty()` OAuth, `PreToolUse` approval hooks, and process-group Stop.
- `terminal/VenomLinuxEnvManager.kt` — ~400 MB RootFS downloader with mirror fallback, POSIX/PAX extractor, and zero-redownload Soft-Repair.
- `terminal/VenomBridgeService.kt` — PRoot launcher, vault bind-mounts, `/v1/ping` watchdog, port isolation.
- `taskagent/AgyAuthPersistenceMirror.kt` — Dual-layer EncryptedSharedPreferences + persistent vault auth mirror & 4-state reconnect state machine.
- `taskagent/liveactivity/` — SQLite WAL event DB, `AgyShadowGitUndo`, `AgyTaskForegroundService`, `AgyLiveActivityRuntime`, `AgyLiveTimelineUi`.
- `ui/screens/` — `AvencodeSetupScreen`, `TasksTabContent`, `TaskAgentSettingsScreen`, and Agy components.
