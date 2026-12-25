# AVENCODE (24x7 Cloud Edition)

Standalone Antigravity CLI Chatbot & Coding Studio for Android (`com.avencode.android`), powered by a **100% 24x7 Online Cloud HTTPS** backend.

- **Zero local server on Android**
- **Zero `127.0.0.1` / loopback calls**
- **Zero 400 MB RootFS downloads on your phone**
- **Zero port collisions or HTTP 401 conflicts with Venom Ai**

## Architecture
- `server/avencode_cloud_bridge.mjs` — Pure Node.js cloud bridge wrapping the real Antigravity CLI (`agy`) over `0.0.0.0:$PORT` with `Authorization: Bearer $AVENCODE_CLOUD_TOKEN`, unauthenticated `GET /v1/health`, real `python3 pty.openpty()` Google OAuth, `PreToolUse` approval hooks, NDJSON `/v1/chat/stream`, `/v1/stop` process-group kill, and optional `AGY_AUTH_BUNDLE_B64` auth restore across redeploys.
- `server/Dockerfile` — `node:20-bookworm-slim` with `python3`, `git`, `curl`, and real `agy` CLI.
- `render.yaml` — 1-click Render Docker Web Service blueprint (`healthCheckPath: /v1/health`).
- `app/` — Pure online Jetpack Compose + Material 3 Android app with `CloudServerConfig` (`EncryptedSharedPreferences`), instant `/v1/health` setup screen, clean single-CTA Google Sign-In card, friendly HTTP 401 messages, Live Activity timeline, diffs, Approvals, Undo, SQLite WAL persistence, and Obsidian Studio Dark/Light theme.

## Deploy Backend to Render (1-Click)
1. Push this repository to GitHub.
2. Open [Render Dashboard](https://dashboard.render.com) -> **New** -> **Blueprint**.
3. Select `mdshahiid09-bit/avencode` (auto-reads `render.yaml`).
4. Click **Apply**. Render generates a secure `AVENCODE_CLOUD_TOKEN` and deploys `https://<your-service>.onrender.com`.
5. Copy your **Service URL** and **`AVENCODE_CLOUD_TOKEN`** from Render Environment settings.
6. Optional free-tier keep-alive: point any uptime monitor (e.g. UptimeRobot) at `GET https://<your-service>.onrender.com/v1/health` every 10 minutes.
7. Optional persistent Google login across redeploys: after signing in once in the app, call `POST /v1/auth/export-bundle` with your Bearer token and paste `bundleBase64` into Render's `AGY_AUTH_BUNDLE_B64` env var.

## Android App Verification
```bash
python3 scripts/check_zero_emoji.py
node --check server/avencode_cloud_bridge.mjs
grep -rnE "127\.0\.0\.1|8787|8797" app/src/
gradle testDebugUnitTest assembleDebug --build-cache --parallel -x lintDebug
```
