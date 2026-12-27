# Aerix Plus launcher home (Nemesis layout, copied 1:1)

Source: `saifanhussain678-droid/FIRE-LAUNCHER-` @ `98cc96a`, `docs/nemesis-launcher.html`.
Every visible thing is the original page, byte-for-byte, except the name:

* `<title>` and the loading screen now say **Aerix Plus**; the white title box reads
  `AERIX / PLUS` (tagline `BLOCK · BY · BLOCK` kept).
* The shield emblem in the title box draws an **A** glyph instead of `N`
  (same pixels, size, colours and position).
* Nothing else visual changed: CSS is identical to the source file.

## What is in the page

* **Background is an animated image, not a video.** The cherry-grove screenshot
  (`bg.jpg`, 1672×941) is animated by a WebGL fragment shader using `bg_mask.png`
  (red channel = cherry canopy sway, green = grass wave, blue = ground sunlight),
  plus falling pixel petals spawned from the canopy mask, a vignette, slow zoom/pan
  and pointer tilt-parallax of the whole 3D stage. Unpacked copies live in
  `aerix-plus-assets/` (`bg.jpg`, `bg_mask.png`, `textures/`, `fonts/`).
* White frosted boxes (`rgba(255,255,255,.82)`, 2px `#d4d4d4` border, red corner
  squares top-left/bottom-right), account box top-left, music/settings box top-right,
  one straight bottom dock tilted `rotateX(16deg)`, right title/photo box tilted
  `rotateY(-14deg)` with PLAY + version row under it.
* 12×12 pixel icons (gear/block/puzzle/shirt/globe/note/sun/picture/terminal/folder/
  user) drawn with the original outline + gradient algorithm, 16×16 Minecraft
  item/block textures, and the Monocraft subset font (OFL 1.1; glyphs for
  "AERIX PLUS LAUNCHER" are included).
* Flip screens (Settings/Versions/Mods/Skins/Servers/Music/Shaders/Photos/Console/
  Files/Accounts) with the original `rotateY` flip animation, sliders and toggles.

## In the Android app (everything working)

The identical file is shipped at `aerix/aerix-plus-launcher.html` in the app assets
and hosted by `AerixNemesisHome.kt` (WebView) as the home screen. Two tiny,
invisible additions make it live without changing the look:

* `window.AerixBridge` (only injected by the app): PLAY launches the selected
  instance; dock/account/version taps open the real launcher screens
  (Settings, Versions/Library, Mods, Skins/accounts, Servers, Shaders, Photos,
  Console/logs, Files, Accounts). Music keeps its built-in flip screen, exactly
  as in a browser.
* `window.AerixSetStatus({accountName, accountSub, versionLabel})` overwrites the
  mock `Cloud_OP · Online · Microsoft` and `Fabric 1.21.4` labels with the real
  signed-in account and selected instance.

Open `aerix-plus-launcher.html` in any browser to preview the standalone page
(no bridge ⇒ original mock data and flip screens, 100% as sourced).

## Credits / licences (as in the source file)

Item textures: Pixel Perfection Chorus Edition + VoxeLibre cherry textures
(CC BY-SA 4.0). Font: Monocraft (OFL 1.1). Background screenshot and mask:
from the FIRE-LAUNCHER- repository above.
