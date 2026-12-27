# Language showcase

`showcase/languages/` holds one tiny sample file per language that GitHub's linguist recognises
(~250 of them), each in its own directory so file-extension collisions (`.m`, `.pl`, `.v`, `.fs`, …)
never clash.

These samples are **decorative**: they are not compiled, imported or read by the launcher or by
`apply_aerix.py`. They exist so the repository's language card reflects the whole ecosystem the
project is written against rather than just "Kotlin 97.5% / Python 2.5%". The launcher's real source
is in `overlay/`; the real native layer is vendored in `native/upstream-jni/`.
