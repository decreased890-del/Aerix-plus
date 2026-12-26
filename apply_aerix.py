#!/usr/bin/env python3
"""
Apply Aerix Launcher plus rebrand and Modrinth-for-Android UI overlay
onto a clean ZalithLauncher/ZalithLauncher2 source checkout.

Usage:
    python3 apply_aerix.py /path/to/ZalithLauncher2
"""

from __future__ import annotations

import pathlib
import re
import shutil
import sys


REPO_ROOT = pathlib.Path(__file__).resolve().parent
OVERLAY_DIR = REPO_ROOT / "overlay"

APP_NAME = "Aerix Launcher plus"
APP_IDENTIFIER = "AerixLauncher"
APP_SHORT_NAME = "A+"
APP_PACKAGE_ID = "as.aerixplus.net"
APP_REPO_URL = "https://github.com/decreased890-del/Aerix-plus"


def replace_exact(path: pathlib.Path, old: str, new: str, label: str) -> None:
    text = path.read_text(encoding="utf-8")
    count = text.count(old)
    if count != 1:
        raise RuntimeError(
            f"[{label}] Expected exactly 1 match in {path}, found {count}."
        )
    path.write_text(text.replace(old, new, 1), encoding="utf-8")
    print(f"  patched: {label}")


def replace_regex(path: pathlib.Path, pattern: str, repl: str, label: str, flags: int = 0) -> None:
    text = path.read_text(encoding="utf-8")
    new_text, count = re.subn(pattern, repl, text, count=1, flags=flags)
    if count != 1:
        raise RuntimeError(
            f"[{label}] Regex expected 1 match in {path}, found {count}."
        )
    path.write_text(new_text, encoding="utf-8")
    print(f"  patched: {label}")


def remove_conflicting_icons(zl2_root: pathlib.Path) -> None:
    res = zl2_root / "ZalithLauncher/src/main/res"
    to_remove = [
        res / "drawable/ic_launcher_foreground.xml",
        res / "drawable/ic_launcher_monochrome.xml",
    ]
    for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
        to_remove.append(res / f"mipmap-{density}/ic_launcher.webp")
        to_remove.append(res / f"mipmap-{density}/ic_launcher_round.webp")

    removed = 0
    for target in to_remove:
        if target.exists():
            target.unlink()
            removed += 1
    print(f"  removed {removed} conflicting upstream icon files")


def copy_overlay(zl2_root: pathlib.Path) -> None:
    if not OVERLAY_DIR.is_dir():
        raise RuntimeError(f"Overlay directory not found: {OVERLAY_DIR}")

    copied = 0
    for src in sorted(OVERLAY_DIR.rglob("*")):
        if src.is_file():
            rel = src.relative_to(OVERLAY_DIR)
            dst = zl2_root / rel
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)
            copied += 1
    print(f"  copied {copied} overlay files into {zl2_root}")


def patch_gradle_files(zl2_root: pathlib.Path) -> None:
    build_gradle = zl2_root / "ZalithLauncher/build.gradle.kts"
    replace_exact(
        build_gradle,
        '        applicationId = zalithPackageName\n        applicationIdSuffix = ".v2"',
        f'        applicationId = "{APP_PACKAGE_ID}"',
        "build.gradle.kts applicationId -> as.aerixplus.net (drop .v2)",
    )
    replace_exact(
        build_gradle,
        '        debug {\n            isMinifyEnabled = false\n            applicationIdSuffix = ".debug"',
        '        debug {\n            isMinifyEnabled = false',
        "build.gradle.kts debug buildType (drop .debug suffix)",
    )

    gradle_props = zl2_root / "ZalithLauncher/gradle.properties"
    replace_regex(
        gradle_props,
        r"(?m)^launcher_name=.*$",
        f"launcher_name={APP_IDENTIFIER}",
        "gradle.properties launcher_name",
    )
    replace_regex(
        gradle_props,
        r"(?m)^launcher_app_name=.*$",
        f"launcher_app_name={APP_NAME}",
        "gradle.properties launcher_app_name",
    )
    replace_regex(
        gradle_props,
        r"(?m)^launcher_short_name=.*$",
        f"launcher_short_name={APP_SHORT_NAME}",
        "gradle.properties launcher_short_name",
    )
    replace_regex(
        gradle_props,
        r"(?m)^url_home=.*$",
        f"url_home={APP_REPO_URL}",
        "gradle.properties url_home",
    )


def patch_internal_name(zl2_root: pathlib.Path) -> None:
    internal_kt = zl2_root / "ZalithLauncher/src/main/java/com/movtery/zalithlauncher/Internal.kt"
    encoded_bytes = ", ".join(str(b) for b in APP_NAME.encode("utf-8"))
    replace_regex(
        internal_kt,
        r"(?m)^private val encoded = byteArrayOf\([^)]+\)$",
        f"private val encoded = byteArrayOf({encoded_bytes})",
        "Internal.kt launcherName() -> Aerix Launcher plus",
    )


def main() -> int:
    if len(sys.argv) != 2:
        print(f"Usage: {sys.argv[0]} <path-to-ZalithLauncher2>", file=sys.stderr)
        return 2

    zl2_root = pathlib.Path(sys.argv[1]).resolve()
    if not (zl2_root / "ZalithLauncher/build.gradle.kts").is_file():
        print(f"ERROR: Not a ZalithLauncher2 checkout: {zl2_root}", file=sys.stderr)
        return 1

    print(f"Applying Aerix Launcher plus overlay to {zl2_root} ...")
    remove_conflicting_icons(zl2_root)
    copy_overlay(zl2_root)
    patch_gradle_files(zl2_root)
    patch_internal_name(zl2_root)
    print("Done: Aerix Launcher plus rebrand applied on top of the stock Zalith Launcher 2 UI.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
