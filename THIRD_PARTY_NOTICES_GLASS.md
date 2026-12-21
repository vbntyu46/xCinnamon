# Third-party code in the Liquid Glass redesign

* `core/ui/glass/liquid/LiquidMotion.kt`, `LiquidBottomTabs.kt`, and `LiquidButton` in
  `LiquidGlass.kt` are adapted from **ZeroUI** — https://github.com/Xocio/ZeroUI —
  Copyright 2026 Xocio, Apache License 2.0. ZeroUI's glass code is itself based on
  **Kyant0/AndroidLiquidGlass** — https://github.com/Kyant0/AndroidLiquidGlass — Apache License 2.0.
  Changes: package names, generics, theme lookups, fallback paths for Android < 13.
* Libraries: `io.github.kyant0:backdrop:2.0.0`, `io.github.kyant0:shapes:1.2.0` (Apache-2.0),
  `top.yukonga.miuix.kmp:*:0.9.5-rc01` (Apache-2.0).
* The interface style switch (`core/ui/style/`, `LocalUiStyle`, `isMaterial()`, components that
  dispatch between a Miuix and a Material 3 implementation) follows the architecture of
  **ZeroUI** — https://github.com/Xocio/ZeroUI — Copyright 2026 Xocio, Apache License 2.0.
