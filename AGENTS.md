# AVENCODE Agent Rules & Cloud Architecture Contract

## Non-Negotiable Rules
1. **100% Online Cloud HTTPS:** Zero `127.0.0.1`, `8787`, or `8797` references anywhere in `app/src/`.
2. **Bearer Auth Everywhere:** Every `/v1/*` request except `GET /v1/health` requires `Authorization: Bearer <AVENCODE_CLOUD_TOKEN>` (verified via `crypto.timingSafeEqual` on the server and injected via `CloudServerConfig.cloudAuthInterceptor()` on Android).
3. **Zero Raw JSON Errors:** Map HTTP 401/403/5xx through `CloudServerConfig.friendlyErrorMessage()` so raw JSON blobs never appear in UI.
4. **Zero-Emoji Policy:** Always pass `python3 scripts/check_zero_emoji.py`.
5. **Contrast Invariant:** Explicitly provide `LocalContentColor` in `AvencodeTheme` and custom surfaces for crisp Obsidian Studio Dark and Light readability.
6. **Clean Side-by-Side Identity:** `applicationId = com.avencode.android`, `FileProvider` authority = `${applicationId}.fileprovider`.
