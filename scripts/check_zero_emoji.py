#!/usr/bin/env python3
"""Zero-emoji policy verifier for AVENCODE.

Fails with exit code 1 if any emoji codepoint is found in Kotlin, XML, JS/MJS,
JSON, or Gradle source files under app/src/.
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCAN_DIRS = [os.path.join(ROOT, "app", "src")]
EXTS = {".kt", ".java", ".xml", ".mjs", ".js", ".json", ".kts"}
EMOJI_RE = re.compile(
    r"["
    r"\U0001F000-\U0001FAFF"
    r"\U00002600-\U000027BF"
    r"\U0000FE0F"
    r"]"
)

def main() -> int:
    violations = []
    for scan_dir in SCAN_DIRS:
        if not os.path.isdir(scan_dir):
            continue
        for dirpath, _, filenames in os.walk(scan_dir):
            for name in filenames:
                if os.path.splitext(name)[1].lower() not in EXTS:
                    continue
                path = os.path.join(dirpath, name)
                try:
                    with open(path, "r", encoding="utf-8", errors="ignore") as fh:
                        for lineno, line in enumerate(fh, 1):
                            hits = EMOJI_RE.findall(line)
                            if hits:
                                rel = os.path.relpath(path, ROOT)
                                uniq = " ".join(f"U+{ord(c):04X}" for c in sorted(set(hits)))
                                violations.append(f"{rel}:{lineno}: {uniq}")
                except OSError as exc:
                    print(f"WARN: could not read {path}: {exc}", file=sys.stderr)

    if violations:
        print(f"FAIL: Found {len(violations)} emoji line violation(s):")
        for v in violations[:50]:
            print(f"  {v}")
        return 1

    print("PASS: Zero emojis detected in app/src/.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
