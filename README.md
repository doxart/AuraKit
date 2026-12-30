# AuraKit

**Open-source Frost Glass UI system for Jetpack Compose Multiplatform (Android & iOS).**

[![Maven Central](https://img.shields.io/badge/Maven%20Central-0.0.1--alpha09-6360F1?style=flat-square)](https://central.sonatype.com/artifact/net.doxart/aurakit)
[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS-0D0E14?style=flat-square)](https://kit.doxart.net/compose)
[![License](https://img.shields.io/badge/License-Apache%202.0-059669?style=flat-square)](https://www.apache.org/licenses/LICENSE-2.0)
[![Docs](https://img.shields.io/badge/Docs-kit.doxart.net-6F6CF6?style=flat-square)](https://kit.doxart.net/docs)

AuraKit brings unified Frost Glass optics, specular subtle-3D controls, spring-driven `auraTouchBounce` tactile physics, expandable bottom bars, and two-phase morphing sheets to **Android (API 24+)** and **iOS (`arm64` / `simulatorArm64`)** from 100% shared Kotlin Multiplatform code.

Its Light and Obsidian Dark palettes (`AuraLightColors` & `AuraDarkColors`) are aligned with **[AuraKit Web](https://github.com/doxart/AuraKit-Web)** (`@doxart/aurakit-web`) so Android, iOS, and Web apps share a single visual language.

---

## Getting Started

### 1. Add the dependency

AuraKit is published on **Maven Central**. Add it to your shared `commonMain` source set in `build.gradle.kts`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("net.doxart:aurakit:0.0.1-alpha09")
        }
    }
}
```

### 2. Wrap your app in `AuraTheme`

`AuraTheme` automatically adapts between Light (`#F6F5F4` / `#FFFFFF` / `#6360F1`) and Obsidian Dark (`#0D0E14` / `#151929` / `#9292FF`) Frost Glass themes and provides the sheet morph controller out of the box:

```kotlin
import androidx.compose.runtime.*
import com.doxart.aurakit.components.appbar.AuraPopTopBar
import com.doxart.aurakit.components.button.AuraBarIconButton
import com.doxart.aurakit.components.navigation.AuraBottomBarItem
import com.doxart.aurakit.components.navigation.AuraExpandableBottomBar
import com.doxart.aurakit.components.navigation.rememberAuraBottomBarState
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

@Composable
fun App() {
    AuraTheme {
        val barState = rememberAuraBottomBarState()
        var selectedTab by remember { mutableIntStateOf(0) }

        AuraPopTopBar(
            title = "AuraKit",
            leading = {
                AuraBarIconButton(icon = AuraIcons.Close, onClick = {})
            },
            trailing = {
                AuraBarIconButton(icon = AuraIcons.Check, isPrimary = true, onClick = {})
            }
        )

        AuraExpandableBottomBar(
            state = barState,
            items = listOf(
                AuraBottomBarItem(label = "Home", icon = AuraIcons.Home),
                AuraBottomBarItem(label = "Explore", icon = AuraIcons.Search)
            ),
            selectedIndex = selectedTab,
            onItemSelected = { selectedTab = it }
        )
    }
}
```

---

## Unified Theme Tokens

Both `AuraKit` (Android & iOS) and [`AuraKit-Web`](https://github.com/doxart/AuraKit-Web) share the same Frost Glass base palette:

| Token | Light (`AuraLightColors`) | Dark (`AuraDarkColors`) |
| --- | --- | --- |
| Background | `#F6F5F4` | `#0D0E14` |
| Surface | `#FFFFFF` | `#151929` |
| Surface Elevated | `#FFFFFF` | `#232942` |
| Outline | `#DFDDD8` | `#2E3654` |
| Text Primary | `#0D0D10` | `#FFFFFF` |
| Primary Accent | `#6360F1` | `#9292FF` |
| Secondary Accent | `#6F6CF6` | `#7DD3FC` |

---

## Documentation & Ecosystem

Full component catalogs, API references, two-phase morph sheet guides, live interactive showcases, and AI coding agent skills live on the official portal:

- **Portal & Live Showcase:** [https://kit.doxart.net](https://kit.doxart.net)
- **Complete Documentation:** [https://kit.doxart.net/docs](https://kit.doxart.net/docs)
- **Compose Setup & Components Guide:** [https://kit.doxart.net/docs/compose-setup](https://kit.doxart.net/docs/compose-setup)
- **AI Agent Skills (`SKILL.md`):** [https://kit.doxart.net/skills.md](https://kit.doxart.net/skills.md)
- **Web Sister Library (`@doxart/aurakit-web`):** [https://github.com/doxart/AuraKit-Web](https://github.com/doxart/AuraKit-Web)

---

## License

Licensed under the **Apache License 2.0**. Built and maintained by [Doxart](https://doxart.net).
