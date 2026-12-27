# Aerix screens — approved Sunset direction (build target)

**Approved final direction:** `v9-final-sunset/` — 36 landscape mobile mockups (00–35) plus
`overview.jpg` contact sheet. The Compose shell now builds exactly this (`AerixTheme.kt` palette
`sunset`, default for every install; `AerixHome.kt` dashboard; `AerixGlass.kt` chrome):

| Token | Value (palette `sunset`, `AerixTheme.kt`) |
| --- | --- |
| Backdrop | `#FFF4E6` → `#FFE7CF` cream/peach over a blurred wallpaper, `AerixBackdrop` (no black dim wash on light palettes) |
| Panel | `GlassPanel`: near-opaque white `#FFFEFB` → `#FFF6EA`, 1px primary 20% → 7% border, 28dp corners, soft warm shadow |
| Accent | `#E85D1F` → `#FF9E3D` gradient (`primary` → `primaryAlt`), white `onPrimary` |
| Ink | Text `#3B2416`, muted `#9A7B66` on white/cream (no text halo on light themes) |
| Chrome | `AerixTopBar` (chip: back + title), `SunsetBottomBar` cream bar with icon+label tabs and raised orange centre Play circle |
| Motion | `AerixMotion` springs everywhere: press 0.42 damping / 780 stiffness (0.955x squash), page settle 0.72 / 380 — smooth and bouncy, Zalith 2 feel |

Dashboard anatomy (`00-dashboard-approved.jpg`, implemented in `SunsetDashboard`): Aerix cube
logo + wordmark top-left, pixel avatar + time-based greeting + version pill top-centre,
search/edit/settings round buttons top-right; floating `HorizontalPager` carousel (170dp content
padding so side cards peek, centre card full scale with orange **Launch** pill, side cards dimmed
and scaled down, spring page settle, settling a page selects that instance); stats row
(Playtime / Mods / Storage — mods and storage are real folder counts, playtime is a placeholder
until upstream exposes playtime); bottom bar Home / Instances / raised centre Play / Mods / More.

Mobile rules applied here (and in the port):

* Android status bar (time, wifi, signal, battery) stays visible — content is edge to edge under it.
* Landscape-first: every screen is designed wide (16:9) for phones held sideways.
* One bottom navigation bar, thumb sized; the active tab is burnt orange. Pages that opt out of
  Play (`showPlay = false`, the AI screens) get the same bar without the centre button.
* Everything is a tap target of at least 44dp, no hover, no scrollbars, no desktop side rails.

The older tables below describe the earlier violet-glass `gen/` reference set, kept for coverage
of every upstream page. The visual target for the port is `v9-final-sunset/`, not `gen/`.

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
