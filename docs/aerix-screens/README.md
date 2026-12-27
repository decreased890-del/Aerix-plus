# Aerix screens — stock ZalithLauncher 2 pages in the dashboard's glass theme

Every page below is still drawn by upstream Compose code (stock Material look) while the shell around
it is Aerix. These 16:9 landscape **mobile** mockups show each one rebuilt with the same visual system
the dashboard uses, so the port has a target to match:

| Token | Value (palette `violet`, `AerixTheme.kt`) |
| --- | --- |
| Backdrop | `#180F2C` → `#261747` over a blurred wallpaper, `AerixBackdrop` |
| Panel | `GlassPanel`: white 18% → 7% vertical gradient, 1px white 40% → 6% border, 28dp corners |
| Accent | `#8B5CFF` → `#B785FF` gradient (`primary` → `primaryAlt`) |
| Type | Inter 400/500/600/700, 9–16sp ramp, muted `#BFB2DE` |
| Chrome | `AerixTopBar` (glass chip: back + title, capsules right), `AerixRail` (5 round slots), Play capsule |

Mobile rules applied here (and worth applying to the port):

* Android status bar (time, wifi, signal, battery) stays visible — content is edge to edge under it.
* One bottom navigation pill of five round slots, thumb sized; the active slot is the violet gradient.
* **The Play capsule exists only on Home.** Interior pages get the nav pill and nothing else.
* Everything is a tap target of at least 48dp, no hover, no scrollbars, no desktop side rails.

## Screens

| Image | Stock screen (upstream) | Shows |
| --- | --- | --- |
| `gen/00-home.png` | `LauncherScreen` + `AerixDashboard` | Reference for the shell: widgets, nav pill, the one Play capsule |
| `gen/01-download.png` | `content/DownloadScreen.kt` | Game channel/loader chips, version grid, Install/Installed pills |
| `gen/02-addons.png` | `content/download/SearchModScreen.kt`, `DownloadModScreen.kt` | Search + filters, mod cards with install state |
| `gen/03-version-settings.png` | `content/VersionSettingsScreen.kt` | Instance header, renderer chips, RAM slider, toggles |
| `gen/04-instances.png` | `content/VersionsManageScreen.kt` | Loader count chips, instance grid, RAM badges |
| `gen/05-accounts.png` | `content/AccountManageScreen.kt` (+ wardrobe) | Account card, status pills, add-account rows |
| `gen/06-settings.png` | `content/SettingsScreen.kt` | Palette swatches, grouped settings grid |
| `gen/07-controls.png` | control settings / layout editor | Control preview with joystick + hotbar, sliders |
| `gen/08-logs.png` | `content/LogViewScreen.kt` | Level filters, colour-coded log console, copy bar |
| `gen/09-files.png` | `content/FileSelectorScreen.kt` | Breadcrumb, folder/file rows with sizes |

Still to render in this set (next pass): `10-addon-info` (`addoninfo/AddonInfoScreen.kt`),
`11-export` (`VersionExportScreen.kt`), `12-multiplayer` (`MultiplayerScreen.kt`),
`13-library` (instance content / mods list).

`generate_aerix_screens.py` is an earlier, fully vector renderer of the same pages (portrait, no AI
imagery). It is kept because it is reproducible offline: `python3 generate_aerix_screens.py`.
The `gen/` images are the ones to use as the design reference.
