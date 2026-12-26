# Aerix Launcher plus

Built directly from **[Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2)** source (GPL-3.0) with the **Aerix Launcher plus** rebrand and a **Modrinth-for-Android** dark-charcoal (`#16181C` / `#23262D` / `#32363E`) + emerald (`#1BD96A`) UI overlay — preserving Zalith Launcher 2's `MaterialExpressiveTheme`, `MotionScheme.expressive()`, and `MiuixOverscrollFactory` smoothness.

## Key Details

- **App Name:** `Aerix Launcher plus` (both debug & release builds)
- **Package ID:** `as.aerixplus.net` (both debug & release builds)
- **Icon / Brand:** Custom **A+ AERIX PLUS** adaptive, monochrome, round, legacy mipmap, and splash icons
- **Pinned Upstream Base:** `ZalithLauncher/ZalithLauncher2` @ `be191e5d7c318ce0d8bb99ece44e6d91d7dadd79` (overridable via `zl2_ref`)
- **Overlay Script:** `python3 apply_aerix.py <path-to-zl2>` applies all assets, UI overrides, package/app-name rebrands, and theme defaults

## Outputs (Workflow Artifacts Only — No Releases / No Prereleases)

Every push and manual workflow run builds 3 native standalone APKs and uploads them as GitHub Actions artifacts only:

| Target | Artifact Name |
| --- | --- |
| 64-bit ARM (`arm64-v8a`) | `aerix-launcher-plus-arm64-v8a-64bit-debug` |
| 32-bit ARM (`armeabi-v7a`) | `aerix-launcher-plus-armeabi-v7a-32bit-debug` |
| Universal (all ABIs) | `aerix-launcher-plus-universal-debug` |

No GitHub Releases or prereleases are created by this workflow.

## License & Attribution

Zalith Launcher 2 is developed by [ZalithLauncher](https://github.com/ZalithLauncher/ZalithLauncher2) and licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [`LICENSE`](./LICENSE).
