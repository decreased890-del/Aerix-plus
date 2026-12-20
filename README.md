## Design build (landscape)

`prototype/` holds the complete AERIX launcher redesign as a dependency-free, interactive
landscape prototype — all 36 screens from the design set plus settings sub-pages, dialogs and
flows, built on the same dark-graphite / cream token set the Android resources use.

```sh
cd prototype && python3 -m http.server 3000
```

Open `http://localhost:3000`, press **I** for the screen index, and **← / →** to step through the
set. See [prototype/README.md](prototype/README.md) for the screen map, tokens and the mapping onto
the existing Java fragments and preference screens.

## APK

The GitHub Actions workflow (`.github/workflows/android.yml`) builds debug APKs and publishes them
to the `apk-latest` prerelease on this branch:

https://github.com/decreased890-del/Aerix-plus/releases/tag/apk-latest
