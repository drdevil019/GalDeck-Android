"""Prepare a pinned HarmonyOS project and verify its unsigned release output."""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import shutil
import subprocess
import zipfile
from pathlib import Path, PurePosixPath

ROOT = Path(__file__).resolve().parents[1]
REPO = ROOT.parent
UPSTREAM = "8972c7e20347c7960ca26b116a222f9854c82537"
TAG = "rc-2.2.7"
RUNTIME_SHA256 = "2cba18aca21ed79d6b1baae5abfc64ebba688614f00856b19f8a6e214747a2df"
BUNDLE = "com.galdeck.harmony"
VERSION = "0.4.0"
RUNTIME = "resources/rawfile/"
NATIVE = "libs/arm64-v8a/"
JIT = "ohos.permission.kernel.ALLOW_WRITABLE_CODE_MEMORY"
EXCLUDED = {"coffee_config.json", "value_added_config.json", "membership_campaigns.json"}


def sha256(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def save(path: Path, data) -> None:
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def read(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def require(condition: bool, message: str) -> None:
    if not condition:
        raise ValueError(message)


def engine_files(archive: zipfile.ZipFile):
    for item in archive.infolist():
        path = item.filename
        if item.is_dir() or not path.startswith((NATIVE, RUNTIME)):
            continue
        require("\\" not in path and ".." not in PurePosixPath(path).parts and ":" not in path, path)
        if path.removeprefix(RUNTIME) not in EXCLUDED:
            yield item


def extract_sources(upstream: Path, out: Path) -> None:
    # Read only committed UI sources, never a developer's signing config or build caches.
    files = ["AppScope", "hvigor", "hvigorfile.ts", "oh-package.json5",
             "entry/hvigorfile.ts", "entry/oh-package.json5", "entry/oh-package-lock.json5",
             "entry/src/main/cpp/types", "entry/src/main/ets", "entry/src/main/module.json5",
             "entry/src/main/resources/base", "entry/src/main/resources/dark",
             "entry/src/main/resources/en"]
    data = subprocess.check_output(["git", "-C", str(upstream), "-c", "core.autocrlf=false",
                                    "archive", "--format=zip", UPSTREAM, "--", *files])
    with zipfile.ZipFile(io.BytesIO(data)) as src:
        src.extractall(out)
    # git apply ignores paths outside the current repo subdirectory. Anchor the
    # patch at the project even if the caller generated it inside a checkout.
    top = subprocess.run(["git", "rev-parse", "--show-toplevel"], cwd=out,
                         capture_output=True, text=True)
    base = Path(top.stdout.strip()).resolve() if top.returncode == 0 else out.resolve()
    prefix = out.resolve().relative_to(base).as_posix()
    cmd = ["git", "-c", "core.autocrlf=false", "apply", "--whitespace=error"]
    if prefix != ".":
        cmd.append("--directory=" + prefix)
    subprocess.run([*cmd, str(ROOT / "galdeck.patch")], cwd=base, check=True)
    require("GalDeckScreen" in (out / "entry/src/main/ets/components/DesktopLayer.ets").read_text(
        encoding="utf-8"), "GalDeck overlay was not applied")
    shutil.copytree(ROOT / "ets", out / "entry/src/main/ets", dirs_exist_ok=True)


def configure(project: Path) -> None:
    main = project / "entry/src/main"
    preset = read(ROOT / "galdeck-ohos-preset.json")
    app_file = project / "AppScope/app.json5"
    app = read(app_file)
    app["app"].update(bundleName=BUNDLE, vendor="GalDeck", versionName=VERSION, versionCode=400)
    save(app_file, app)
    manifest = read(main / "module.json5")
    module = manifest["module"]
    module["deviceTypes"] = ["phone", "tablet"]
    module.pop("metadata", None)
    module["requestPermissions"] = [p for p in module["requestPermissions"]
                                    if p["name"] != "ohos.permission.READ_PASTEBOARD"]
    module["abilities"][0]["skills"] = [module["abilities"][0]["skills"][0]]
    save(main / "module.json5", manifest)
    # The public runtime already contains the ARM64 host, Wine, FEX and media plugins.
    # Do not relink or strip its qualified libraries, or compile the Android NDK tree.
    save(project / "entry/build-profile.json5", {
        "apiType": "stageMode",
        "buildOption": {
            "resOptions": {"copyCodeResource": {"enable": False}},
            "nativeLib": {"debugSymbol": {"strip": False}},
        },
        "targets": [{"name": "default"}]
    })
    save(project / "build-profile.json5", {
        "app": {"signingConfigs": [], "products": [{
            "name": "default", "targetSdkVersion": "6.1.0(23)",
            "compatibleSdkVersion": "6.1.0(23)", "runtimeOS": "HarmonyOS",
            "buildOption": {"strictMode": {"caseSensitiveCheck": True, "useNormalizedOHMUrl": True}}
        }], "buildModeSet": [{"name": "debug"}, {"name": "release"}]},
        "modules": [{"name": "entry", "srcPath": "./entry",
                     "targets": [{"name": "default", "applyToProducts": ["default"]}]}]
    })
    package = read(project / "oh-package.json5")
    package.pop("devDependencies", None)
    save(project / "oh-package.json5", package)
    for file in (main / "ets").rglob("*.ets"):
        old = file.read_text(encoding="utf-8")
        new = old.replace("com.vintage.pomelopro", BUNDLE).replace("com.vintagepomelo.action.", BUNDLE + ".action.")
        new = new.replace("旧柚Pro", "GalDeck").replace("旧柚 Pro", "GalDeck")
        if old != new:
            file.write_text(new, encoding="utf-8")
    for scope in [project / "AppScope", main]:
        for file in scope.glob("resources/*/element/string.json"):
            data = read(file)
            for item in data["string"]:
                if item["name"] in {"app_name", "EntryAbility_label"}:
                    item["value"] = "GalDeck"
                if item["name"] in {"module_desc", "EntryAbility_desc"}:
                    item["value"] = "GalDeck · Windows 视觉小说"
            save(file, data)
        for layer in ("foreground", "background"):
            icon = REPO / f"app/src/main/res/mipmap-xxxhdpi/ic_launcher_{layer}.png"
            shutil.copyfile(icon, scope / f"resources/base/media/{layer}.png")
    shutil.copyfile(main / "resources/base/media/foreground.png", main / "resources/base/media/startIcon.png")
    color_file = main / "resources/dark/element/color.json"
    colors = read(color_file)
    palette = preset["designTokens"]
    tokens = {"start_window_background": "obsidianBg", "page_background": "obsidianBg",
              "sidebar_background": "obsidianSurface", "card_background": "obsidianElevated",
              "card_border": "obsidianBorder", "text_primary": "textPrimary", "text_secondary": "textMuted",
              "accent": "sakuraPrimary"}
    for item in colors["color"]:
        if item["name"] in tokens:
            item["value"] = palette[tokens[item["name"]]]
    save(color_file, colors)

    # Keep the original GalDeck catalog as the source of truth for library badges.
    catalog = (REPO / "app/src/main/java/app/gamenative/galgame/GalgameCatalog.kt").read_text(encoding="utf-8")
    ids = sorted(set(re.findall(r'const val STEAM_APP_ID_\w+ = "(\d+)"', catalog)))
    require({"1144400", "1230140"}.issubset(ids) and len(ids) == preset["studioCoverage"]["totalVerifiedSteamTitles"],
            "GalDeck catalog extraction failed")
    (main / "ets/model/GalDeckCatalog.ets").write_text(
        "export const GALDECK_TITLES: Set<string> = new Set<string>(" + json.dumps(ids) + ");\n",
        encoding="utf-8")
    for filename in EXCLUDED:
        save(main / "resources/rawfile" / filename, {})


def prepare(upstream: Path, runtime: Path, project: Path) -> None:
    require(sha256(runtime) == RUNTIME_SHA256, f"Expected the original unsigned {TAG} ARM64 HAP")
    project.mkdir(parents=True, exist_ok=True)
    require(not any(project.iterdir()), "Use a new empty project directory (existing files are preserved)")
    extract_sources(upstream, project)
    with zipfile.ZipFile(runtime) as archive:
        for item in engine_files(archive):
            base = project / "entry" if item.filename.startswith(NATIVE) else project / "entry/src/main"
            archive.extract(item, base)
    configure(project)
    print(f"Prepared GalDeck {VERSION} in {project}")


def verify(runtime: Path, hap: Path) -> None:
    require(sha256(runtime) == RUNTIME_SHA256, "Wrong runtime")
    with zipfile.ZipFile(runtime) as original, zipfile.ZipFile(hap) as output:
        require(output.testzip() is None, "Damaged HAP")
        require(len(output.namelist()) == len(set(output.namelist())), "Duplicate HAP entries")
        require(next(p for p in output.namelist() if p.endswith(("module.json", "config.json"))) == "module.json",
                "Run the pinned upstream scripts/normalize_unsigned_hap.py before verification")
        metadata = json.loads(output.read("module.json"))
        app, module = metadata["app"], metadata["module"]
        require(app["bundleName"] == BUNDLE and app["versionName"] == VERSION, "Unexpected app")
        require(app["buildMode"] == "release" and "phone" in module["deviceTypes"], "Unexpected build")
        permissions = {p["name"] for p in module["requestPermissions"]}
        require(JIT in permissions and "ohos.permission.READ_PASTEBOARD" not in permissions, "Check permissions")
        abc = output.read("ets/modules.abc")
        require(abc != original.read("ets/modules.abc") and b"galdeck.aspect" in abc, "Missing GalDeck ArkTS build")
        require(not any(p.lower().endswith((".apk", ".aab", ".dex")) for p in output.namelist()), "Android payload")
        require({p for p in output.namelist() if p.startswith("libs/")} ==
                {p for p in original.namelist() if p.startswith("libs/")}, "Native library set mismatch")
        for item in engine_files(original):
            name = item.filename
            with original.open(name) as src, output.open(name) as dst:
                require(hashlib.file_digest(src, "sha256").digest() ==
                        hashlib.file_digest(dst, "sha256").digest(), "Runtime changed: " + name)
            if name.startswith(NATIVE):
                require(output.getinfo(name).compress_type == zipfile.ZIP_STORED, "Compressed library: " + name)
    print(f"Verified {BUNDLE} {VERSION} | {hap.stat().st_size} bytes | SHA256 {sha256(hap)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--runtime", type=Path, required=True)
    parser.add_argument("--source", type=Path)
    parser.add_argument("--project", type=Path)
    parser.add_argument("--verify", type=Path, metavar="HAP")
    args = parser.parse_args()
    if args.verify:
        verify(args.runtime, args.verify)
    elif args.source and args.project:
        prepare(args.source, args.runtime, args.project)
    else:
        parser.error("Use --source and --project to prepare, or --verify for the finished HAP")
