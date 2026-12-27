# Vendored native sources (reference copy)

This directory is a verbatim copy of the `ZalithLauncher/src/main/jni` tree from
[`ZalithLauncher/ZalithLauncher2`](https://github.com/ZalithLauncher/ZalithLauncher2) @ `main`
(GPL-3.0, same licence as this repository).

**Nothing here is compiled by the Aerix overlay build.** The Aerix build only compiles the Kotlin
overlay in `overlay/` on top of the upstream sources it applies itself; these files are kept in the
tree so the native layer (EGL/GL bridges, SDL hooks, jSound, JRE launcher) is readable next to the
Kotlin the overlay patches.

The generated Khronos headers from `jni/GL/` (`glext.h`, `gl.h`, `osmesa.h`, ~920 KiB of
machine-written enums) are intentionally not vendored.
