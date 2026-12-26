# Aerix Launcher plus

An Android launcher build around [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2)
(GPL-3.0), rebranded and reskinned to the supplied desktop launcher reference:
a full-bleed Minecraft scene, dark frosted-glass cards, a narrow vertical
instance rail on the left, the reference metadata header with the emerald
**LAUNCH** split button, and the thirteen-tab bottom navigation pill.

Package id: `as.aerixplus.net` · App name: `Aerix Launcher plus`

## What is in this repository

This repo does not vendor ZalithLauncher2. `apply_aerix.py` clones nothing by
itself — it copies the `overlay/` tree onto a clean ZL2 checkout and applies the
rebrand patches (application id, launcher name, colour theme). CI does that
automatically.

```
apply_aerix.py                      # rebrand + overlay applier
overlay/ZalithLauncher/src/main/... # files copied over the ZL2 checkout
  java/com/movtery/zalithlauncher/ui/aerix/
    AerixCore.kt      # scale canvas, design tokens, header, side rail, bottom bar, splash
    AerixData.kt      # real launcher data adapters (instances, mods, worlds, screenshots…)
    AerixDashboard.kt # reference dashboard, card for card
    AerixScreens.kt   # instances, worlds, addons, gallery, store, accounts, wardrobe,
                      # multiplayer, storage, logs, settings, controls, booster,
                      # instance settings, export
  java/.../ui/screens/main/MainScreen.kt    # shell + navigation host
  java/.../ui/theme/AerixPalette.kt         # sampled colours from the reference
  res/drawable-nodpi/aerix_scene.jpg        # backdrop scene
  res/drawable/aerix_ic_*.xml               # rail / tab glyphs
```

## Screen set

| Route | Reference screen |
| --- | --- |
| Home | 01 dashboard (mods, saves, resource packs, shaders, screenshots) |
| Instances | 02 instance list + add version |
| Inventory / Mods | 03 mods grid |
| Resource Packs | 04 resource packs |
| Shaders (`Rust` tab) | 05 shader packs |
| Worlds | 06 saves |
| Wallpapers / Screenshots | 07 gallery |
| Discover | 08 store |
| Multiplayer | 09 server list |
| Settings | 10 settings list |
| Accounts | 11 account manager |
| Skins | 12 wardrobe |
| Instance settings | 13 overview + quick actions |
| Export | 14 pack export |
| Storage | 15 file manager |
| Splash | 16 start gate |

Every screen renders inside the same shell: backdrop scene, header, left rail and
bottom pill, and all dimensions scale from a 910 × 505 design canvas so the
proportions hold on any landscape phone or tablet.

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

## Licence

GPL-3.0, inherited from Zalith Launcher 2. See `LICENSE`.
