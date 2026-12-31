#!/usr/bin/env python3
"""
GalDeck HarmonyOS NEXT Overlay Helper (Phase 2).

Prepares a local checkout of `yifengling0/VintagePomeloPro` or `winehua/WineHua`
for Huawei MatePad Pro 2025 (Maleoon 920) & Mate 80 Pro Max (Maleoon 935):
  1. Verifies `build-profile.json5` uses quoted HarmonyOS SDK version strings.
  2. Optionally prunes `ohos.permission.READ_PASTEBOARD` from `module.json5` when
     that restricted ACL is not included in the user's Mate 80 debug `.p7b` profile.
  3. Generates `galdeck-cjk-fonts.reg` for importing into the Wine prefix so
     Senren*Banka (1144400) and ATRI (1230140) render CJK text without tofu boxes.
"""

from __future__ import annotations

import argparse
import json
import pathlib
import re
import sys

PRESET_PATH = pathlib.Path(__file__).resolve().parent.parent / "galdeck-ohos-preset.json"


def generate_cjk_reg(preset: dict) -> str:
    cfg = preset["wineCjkFontSubstitutes"]
    face = cfg["targetFace"]
    font_file = cfg["targetFile"]
    lines = [
        "Windows Registry Editor Version 5.00",
        "",
        "[HKEY_LOCAL_MACHINE\\Software\\Microsoft\\Windows NT\\CurrentVersion\\Fonts]",
        f'"{face} (TrueType)"="{font_file}"',
        "",
        "[HKEY_LOCAL_MACHINE\\Software\\Microsoft\\Windows NT\\CurrentVersion\\FontSubstitutes]",
    ]
    for alias in cfg["aliases"]:
        lines.append(f'"{alias}"="{face}"')
    lines.extend(
        [
            "",
            "[HKEY_LOCAL_MACHINE\\Software\\Microsoft\\Windows NT\\CurrentVersion\\FontLink\\SystemLink]",
            f'"Tahoma"="{font_file},{face}"',
            f'"Segoe UI"="{font_file},{face}"',
            f'"Microsoft Sans Serif"="{font_file},{face}"',
            f'"MS Gothic"="{font_file},{face}"',
            f'"SimSun"="{font_file},{face}"',
            "",
        ]
    )
    return "\n".join(lines)


def audit_build_profile(repo_dir: pathlib.Path) -> list[str]:
    warnings: list[str] = []
    bp = repo_dir / "build-profile.json5"
    if not bp.is_file():
        warnings.append(
            "build-profile.json5 not found yet (copy build-profile.json5.example and attach your debug .p7b/.cer/.p12)."
        )
        return warnings

    text = bp.read_text(encoding="utf-8", errors="replace")
    if re.search(r"targetSdkVersion\s*:\s*\d+", text):
        warnings.append(
            'build-profile.json5 has an unquoted numeric targetSdkVersion; HarmonyOS requires a quoted string like "6.1.0(23)".'
        )
    if '"runtimeOS"' in text and '"OpenHarmony"' in text:
        warnings.append(
            'runtimeOS is set to "OpenHarmony"; Mate 80 Pro Max / MatePad Pro 2025 require "HarmonyOS".'
        )
    return warnings


def prune_read_pasteboard(repo_dir: pathlib.Path, dry_run: bool) -> str:
    mod_path = repo_dir / "entry" / "src" / "main" / "module.json5"
    if not mod_path.is_file():
        return f"Skipped: {mod_path} not found."
    text = mod_path.read_text(encoding="utf-8")
    if "ohos.permission.READ_PASTEBOARD" not in text:
        return "READ_PASTEBOARD already absent from module.json5."
    # Remove the single JSON object block requesting READ_PASTEBOARD
    updated, count = re.subn(
        r"\s*\{[^{}]*ohos\.permission\.READ_PASTEBOARD[^{}]*\},?",
        "",
        text,
        flags=re.DOTALL,
    )
    if count == 0:
        return "Warning: READ_PASTEBOARD found but block pattern did not match; inspect module.json5 manually."
    if not dry_run:
        mod_path.write_text(updated, encoding="utf-8")
        return f"Pruned ohos.permission.READ_PASTEBOARD from {mod_path}."
    return f"[dry-run] Would prune ohos.permission.READ_PASTEBOARD from {mod_path}."


def main() -> int:
    parser = argparse.ArgumentParser(description="Prepare GalDeck overlay for VintagePomeloPro / WineHua.")
    parser.add_argument("--repo", type=pathlib.Path, help="Path to local VintagePomeloPro or WineHua checkout.")
    parser.add_argument("--out-reg", type=pathlib.Path, default=pathlib.Path("galdeck-cjk-fonts.reg"), help="Output Wine .reg path.")
    parser.add_argument("--prune-pasteboard", action="store_true", help="Remove READ_PASTEBOARD from entry/src/main/module.json5.")
    parser.add_argument("--dry-run", action="store_true", help="Preview changes without modifying target checkout.")
    args = parser.parse_args()

    preset = json.loads(PRESET_PATH.read_text(encoding="utf-8"))
    reg_content = generate_cjk_reg(preset)
    if not args.dry_run:
        args.out_reg.write_text(reg_content, encoding="utf-8")
        print(f"[OK] Wrote CJK font registry patch: {args.out_reg}")
    else:
        print(f"[dry-run] Would write CJK font registry patch ({len(reg_content)} bytes) to {args.out_reg}")

    if args.repo:
        for warn in audit_build_profile(args.repo):
            print(f"[WARN] {warn}")
        if args.prune_pasteboard:
            print(f"[INFO] {prune_read_pasteboard(args.repo, args.dry_run)}")

    print("\n--- Quick Build Reference ---")
    print("  1) VintagePomeloPro (Mate 80 Pro Max / MatePad Pro 2025, ARM64 Wine + FEX):")
    print("       make NATIVE_ARCH=arm64-v8a hap-unsigned   # or: bash scripts/package.sh app-unsigned")
    print("  2) WineHua (Fallback, x86_64 musl Wine + Box64, slim phone package):")
    print("       make NATIVE_ARCH=arm64-v8a BUILD_WINE_MONO=0")
    print("  3) Verify Mate 80 Pro Max cold-boot logs:")
    print("       mode=phone-fork | [WX-MPROTECT] ... jit_rc=0 first=OK | wineboot durable completion verified")
    return 0


if __name__ == "__main__":
    sys.exit(main())
