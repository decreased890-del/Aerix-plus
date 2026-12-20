# AERIX Launcher — landscape design build

A pixel-scaled, fully interactive build of the AERIX launcher redesign. Every screen from the
design set is implemented in landscape (1568 × 882 design canvas, scaled to fit any window), in the
launcher's dark graphite + warm cream language.

Open `prototype/index.html` in a browser, or serve the folder:

```sh
cd prototype && python3 -m http.server 3000
# http://localhost:3000
```

No build step, no dependencies — plain HTML, CSS and vanilla JS.

## Reviewing the set

- Press **I** (or the *Screens* pill, bottom right) to open the screen index — all 40 routes in one grid.
- Press **← / →** to step through the screens in the order of the design set.
- **Esc** closes a dialog, or leaves the index.
- Every rail item, tab, card, list row, switch, slider, select and dialog button responds.

## Screens

| # | Route | Source design |
|---|-------|---------------|
| 1 | `#home` | dashboard-redesign |
| 2 | `#accounts` | redesign-accounts |
| 3 | `#quickSettings` | redesign-dialog-quick-settings |
| 4 | `#modFilters` | redesign-dialog-mod-filters |
| 5 | `#speed` | redesign-dialog-mouse-speed |
| 6 | `#deleteconfirm` | redesign-dialog-delete-confirm |
| 7 | `#versions` | redesign-dialog-list-picker |
| 8 | `#controlButton` | redesign-dialog-control-button |
| 9 | `#cropper` | redesign-dialog-cropper |
| 10 | `#create` | redesign-create-instance |
| 11 | `#colorpicker` | redesign-dialog-color-picker |
| 12 | `#library` | redesign-content-library |
| 13 | `#controls` | redesign-controls-settings |
| 14 | `#controlPreset` | redesign-dialog-version-controls |
| 15 | `#elyby` | redesign-elyby-login |
| 16 | `#gamepad` | redesign-gamepad-mapping |
| 17 | `#sidePanel` | redesign-dialog-side-panel |
| 18 | `#filebrowser` | redesign-file-browser |
| 19 | `#forge` | redesign-forge-installer |
| 20 | `#experimental` | redesign-experimental-general |
| 21 | `#video` | redesign-video-settings |
| 22 | `#worlds` | redesign-worlds |
| 23 | `#modloader` | redesign-modloader-installer |
| 24 | `#modpacks` | redesign-modpack-browser |
| 25 | `#editor` | redesign-profile-editor |
| 26 | `#resourcepacks` | redesign-resource-packs |
| 27 | `#settings` | redesign-settings |
| 28 | `#java` | redesign-java-settings |
| 29 | `#local` | redesign-local-login |
| 30 | `#microsoft` | redesign-microsoft-login |
| 31 | `#oauth` | redesign-microsoft-oauth |
| 32 | `#general` | redesign-misc-settings |
| 33 | `#mods` | redesign-mod-browser |
| 34 | `#modversions` | redesign-mod-versions |
| 35 | `#installprogress` | redesign-install-progress |
| 36 | `#installversion` | redesign-install-version |

Settings sub-pages (`appearance`, `instances`, `downloads`, `advanced`) round the set out to
40 routes.

## Design tokens

| Token | Value | Use |
|-------|-------|-----|
| `--bg` | `#0A0A0B` | app background |
| `--surface` / `--card` | `#111112` / `#141415` | cards, dialogs |
| `--line` / `--line-2` | `#232325` / `#2E2E31` | hairlines, inputs |
| `--text` / `--muted` / `--dim` | `#F1EDE6` / `#9C978E` / `#6B6862` | type ramp |
| `--cream` | `#EDE3D2` | primary actions, active states |
| `--ink` | `#141312` | text on cream |
| radius | 8–12 px cards, 18 px dialogs, pill buttons | |
| tracking | labels `.22–.44em`, titles `.02–.3em` | the AERIX signature |

Type: system UI sans for interface and numerals, a serif face for world titles (the one editorial
accent in the set). Micro-labels are uppercase with wide tracking; body copy never is.

## Structure

```
prototype/
├── index.html            shell + script order
├── styles.css            tokens, shell, atoms, per-screen rules
├── assets/               cinematic voxel art used for thumbnails and worlds
└── js/
    ├── icons.js          inline line-icon set + AERIX mark/wordmark
    ├── data.js           mock instances, versions, mods, modpacks, worlds, packs
    ├── components.js     shell, rail, top bar, buttons, selects, sliders, switches
    ├── screens.js        home, library, worlds
    ├── screens-content.js  mods, modpacks, packs, file browser, installers
    ├── screens-settings.js settings hub + video/java/controls/experimental/general
    ├── screens-flows.js  accounts, login, create/edit instance, forge, gamepad
    ├── dialogs.js        all modal dialogs
    └── app.js            state, router, interactions, screen index
```

## Notes for the Android port

The web build is the visual reference; behaviour names map cleanly to the existing Java app:

- `rail` → `activity_mojo_ui.xml` (replace the current top bar with the vertical rail)
- `home` → `fragment_launcher.xml` + `MainMenuFragment`
- `library`, `worlds` → new hosting fragment over `Instances` / `getGameDirectory()/saves`
- `mods`, `modpacks`, `modversions` → `SearchModFragment`, `ModVersionListFragment`
- `create`, `editor`, `modloader`, `installversion`, `forge` → `ProfileTypeSelectFragment`,
  `InstanceEditorFragment`, `FabriclikeInstallFragment`, `ForgelikeInstallFragment`
- `settings` + sub-pages → `prefs/screens/*` preference screens
- dialogs → `dialog_quick_setting`, `dialog_mod_filters`, `dialog_live_mouse_speed_editor`,
  `dialog_cropper`, `dialog_color_selector`, `dialog_per_version_control`, `dialog_control_button_setting`
- tokens in `styles.css` map 1:1 onto `res/values/colors.xml` (`aerix_*`) and `styles.xml` — only the
  cream accent, radii and tracking values need updating to match this set exactly.
