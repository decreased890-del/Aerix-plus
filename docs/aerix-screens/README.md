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
| `gen/00-home.jpg` | `LauncherScreen` + `AerixDashboard` | Reference for the shell: widgets, nav pill, the one Play capsule |
| `gen/01-download.jpg` | `content/DownloadScreen.kt` | Game channel/loader chips, version grid, Install/Installed pills |
| `gen/02-addons.jpg` | `content/download/SearchModScreen.kt`, `DownloadModScreen.kt` | Search + filters, mod cards with install state |
| `gen/03-version-settings.jpg` | `content/VersionSettingsScreen.kt` | Instance header, renderer chips, RAM slider, toggles |
| `gen/04-instances.jpg` | `content/VersionsManageScreen.kt` | Loader count chips, instance grid, RAM badges |
| `gen/05-accounts.jpg` | `content/AccountManageScreen.kt` (+ wardrobe) | Account card, status pills, add-account rows |
| `gen/06-settings.jpg` | `content/SettingsScreen.kt` | Palette swatches, grouped settings grid |
| `gen/07-controls.jpg` | control settings / layout editor | Control preview with joystick + hotbar, sliders |
| `gen/08-logs.jpg` | `content/LogViewScreen.kt` | Level filters, colour-coded log console, copy bar |
| `gen/09-files.jpg` | `content/FileSelectorScreen.kt` | Breadcrumb, folder/file rows with sizes |
| `gen/10-addon-info.jpg` | `content/addoninfo/AddonInfoScreen.kt` | Hero banner, chips, about card, install CTA |
| `gen/11-export.jpg` | `content/VersionExportScreen.kt` | Instance summary, include toggles, archive target |
| `gen/12-multiplayer.jpg` | `content/MultiplayerScreen.kt` | Address field + Join, server rows, featured card |
| `gen/13-library.jpg` | instance content (mods / packs / worlds) | Content tabs, on/off pills |
| `gen/14-install-progress.jpg` | install queue / `DownloadGameScreen` | Overall progress, per-step status list |
| `gen/15-modpacks.jpg` | `download/DownloadModPackScreen.kt` | Modpack cards with banners and install state |
| `gen/16-about.jpg` | `content/LicenseScreen.kt` + about | App identity, legal & credits rows |
| `gen/17-crash-report.jpg` | crash / `LogViewScreen` tail | Error summary, stack trace, memory hint |
| `gen/18-wardrobe.jpg` | `account/WardrobeSkinContent.kt`, `WardrobeCapeContent.kt` | 3D skin preview, skin/cape grid, selection ring |
| `gen/19-java-manager.jpg` | Java runtime manager | Default runtime card, installed runtimes, add runtime |
| `gen/20-worlds.jpg` | worlds list of an instance | World banners, game-mode pills |
| `gen/21-resourcepacks.jpg` | resource pack manager | Active pack card, available packs with eye toggles |
| `gen/22-shaders.jpg` | shader pack manager | Shader preview, installed packs |
| `gen/23-webview.jpg` | `content/WebViewScreen.kt` | In-app browser chrome and viewport |
| `gen/24-favorites.jpg` | `download/addon/favorites/FavoritesScreen.kt` | Saved mods/packs grid with install state |
| `gen/25-select-version.jpg` | `download/game/SelectGameVersionScreen.kt` | Loader choice, version radios, continue bar |
| `gen/26-storage.jpg` | storage page | Usage bar, per-folder breakdown |
| `gen/27-screenshots.jpg` | screenshots page | Gallery grid with selection |
| `gen/33-renderer-settings.jpg` | renderer settings (Krypton/Wrapper) | Global renderer card, driver toggles, plugin compatibility |
| `gen/34-game-settings.jpg` | per-instance game settings | Window/perf toggles, render distance, GUI scale chips |
| `gen/35-controls-list.jpg` | controls key map | Key tiles, action rows, per-row edit pills |
| `gen/36-gamepad.jpg` | gamepad mapping | Connected device card, button→action rows, rebind |
| `gen/37-accounts-list.jpg` | upstream account manager | Account rows with skin heads, radio select, add account |

## AI tab

Built in `AerixAi.kt` (commit `e17ee28`): `AerixRoute.AI` / `AI_SETTINGS` / `AI_HISTORY`, the sixth
rail slot (`AerixTab.AI`), and a keyless OpenAI-compatible client with a local fallback. These are the
mockups the implementation follows:

| Image | Screen | Shows |
| --- | --- | --- |
| `gen/28-ai-assistant.jpg` | Aerix AI chat | Assistant/user bubbles, inline action card ("Install Sodium?" → Install / Not now), suggestion chips, mic + send input bar |
| `gen/29-ai-settings.jpg` | AI settings | Provider, model, API key (masked, eye toggle), endpoint; toggles for streaming, letting the AI run actions, confirm-before-install, sending crash logs; creativity/reply-length sliders; clear history |
| `gen/30-ai-history.jpg` | AI history | Search, conversation rows with relative dates, floating new-chat button |
| `gen/31-ai-setup.jpg` | First-run setup | Bring-your-own AI: provider tiles (OpenAI / OpenRouter / Local Ollama), API key + model fields, connection test, save/skip |
| `gen/32-ai-tab-home.jpg` | Home with the AI entry | Sixth rail slot plus an "Aerix AI" dashboard widget with quick chips |

Design rules that keep it consistent: AI is the sixth round slot in the same rail (four-point
sparkle glyph), it never gets the Play capsule, chat bubbles reuse the glass panel gradient (assistant)
and the accent gradient (user), and destructive actions ("install", "delete", "raise RAM") always come
back as an inline confirm card rather than running immediately.

`gen/overview.jpg` is a contact sheet of every screen. Covering this list means every page that the
Aerix shell still delegates to stock Compose now has a themed reference.

`generate_aerix_screens.py` is an earlier, fully vector renderer of the same pages (portrait, no AI
imagery). It is kept because it is reproducible offline: `python3 generate_aerix_screens.py`.
The `gen/` images are the ones to use as the design reference.
