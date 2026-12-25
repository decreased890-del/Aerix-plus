# Aerix Plus (Zalith Launcher 2 Source Build)

All legacy Aerix Plus launcher code has been removed from this branch.

This repository now serves as a clean, **artifacts-only** GitHub Actions build wrapper for the latest open-source **[Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2)** (GPL-3.0).

## Outputs (Workflow Artifacts Only — No Releases / No Prereleases)

Every push and manual workflow run clones the latest `ZalithLauncher/ZalithLauncher2` source (default: `main`, or any branch/tag via `zl2_ref`) and builds 3 native standalone APKs:

| Target | Artifact Name |
| --- | --- |
| 64-bit ARM (`arm64-v8a`) | `zalith-launcher-2-arm64-v8a-64bit-debug` |
| 32-bit ARM (`armeabi-v7a`) | `zalith-launcher-2-armeabi-v7a-32bit-debug` |
| Universal (all ABIs) | `zalith-launcher-2-universal-debug` |

Installing and opening any APK launches Zalith Launcher 2 directly — no wrapper, no extra installer prompt.

## How to Build

1. Go to **Actions → Build Latest Zalith Launcher 2 (Artifacts Only)**.
2. Click **Run workflow** (optionally pass `zl2_ref`, e.g. `2.9.3` or `main`).
3. Download the matching APK artifact from the completed run.

No GitHub Releases or prereleases are created by this workflow.

## License & Attribution

Zalith Launcher 2 is developed by [ZalithLauncher](https://github.com/ZalithLauncher/ZalithLauncher2) and licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [`LICENSE`](./LICENSE).
