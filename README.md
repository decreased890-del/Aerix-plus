# Aerix Launcher plus

An Android launcher build around [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2)
(GPL-3.0), rebranded and reskinned with a **radial light shell**: a warm
off-white / pale-mint field, hairline-outlined circles, one emerald accent, one
amber selection ring, and a giant play disc at the centre of every launch.

Package id: `as.aerixplus.net` · App name: `Aerix Launcher plus`

## What is in this repository

This repo does not vendor ZalithLauncher2. `apply_aerix.py` copies the `overlay/`
tree onto a clean ZL2 checkout and applies the rebrand patches (application id,
launcher name, light Material theme). CI does that automatically.

```
apply_aerix.py                      # rebrand + overlay applier
overlay/ZalithLauncher/src/main/...
  java/com/movtery/zalithlauncher/ui/radial/
    RadialTheme.kt    # palette + 910 x 505 design scale
    RadialCore.kt     # background, chrome, circles, panels, dock, sheet, splash
    RadialHome.kt     # instance arc + play disc + staggered spring entrance
    RadialPages.kt    # the ten content pages
    RadialData.kt     # read-only adapters over instances, folders, logs
    RadialSound.kt    # SoundPool cues (tap / whoosh / launch)
  java/.../ui/screens/main/MainScreen.kt   # shell, routes, transitions
  java/.../ui/theme/AerixPalette.kt        # Material token bridge (light)
  res/drawable-nodpi/radial_field.png      # background field
  res/drawable/radial_ic_*.xml             # hand-authored glyphs
  res/raw/radial_*.wav                     # synthesised UI cues
```

## The shell

**Home** — five instance bubbles on an arc above a 128-unit emerald play disc.
Bubbles have real instance art, the selected one carries an animated amber ring
and a floating name card; tapping a side bubble selects that instance, tapping
the centre one opens its options, the disc launches. Everything arrives with a
staggered spring (70 ms apart) and the disc has a slow breathing halo.

**Pages** — Mods, Resource packs, Worlds, Screenshots (ring gallery),
Discover, Wardrobe, Multiplayer, Settings, Storage (real disk donut), Instance
options, Logs. All are circles-on-a-field: bubbles for content, rounded white
panels for rows, a fixed five-item circular dock at the bottom, wordmark and a
`⋯` overflow sheet in the top right.

**Motion** — spring press feedback on every circular target, animated selection
rings and dock pills, directional slide+fade page transitions (forward slides
from the right, back from the left), and a fading splash gate on cold start.

**Sound** — three short cues synthesised into the APK: a soft tap on every
control, an airy whoosh on every page change, and a two-note chime on launch.
Switchable in Settings → Interface sounds.

Real data is used wherever the launcher has it: instance icons and metadata,
mods / resource packs / worlds / screenshots straight from the instance folder,
servers from `servers.dat`, accounts and player faces from the account manager,
disk usage from `StatFs`, and `latest.log` for the log page. Actions that need
the original launcher's depth (download store, per-instance settings, account
management, server list, full settings) open the upstream screens, which stay
inside the same window.

## Building

Push to any branch — `.github/workflows/android.yml` builds three debug APKs
(`arm64-v8a`, `armeabi-v7a`, universal), uploads them as artifacts and publishes a
prerelease with all three APKs attached. Compiler diagnostics from a failed build
are posted as a commit comment.

Local build:

```bash
git clone https://github.com/ZalithLauncher/ZalithLauncher2.git zl2
python3 apply_aerix.py zl2
cd zl2 && ./gradlew ZalithLauncher:assembleDebug -Darch=all
```

The generated design explorations live in `concepts/` (not tracked in git).

## Licence

GPL-3.0, inherited from Zalith Launcher 2. See `LICENSE`.
