# BLACK DRAGON LAUNCHER

A standalone Android launcher project for the Redmi Note 13 4G, designed around a black-and-gold visual identity.

## Current prototype: 0.1.0

- Declares itself as an Android HOME launcher.
- Displays installed apps that expose a launcher activity.
- Loads the app list and icons once in a background worker, then filters the in-memory list while typing.
- Uses a restrained black-and-gold interface and rounded icon presentation.
- Avoids custom press-bounce animations.

## Build

This project is independent of the icon-pack project in the repository root.

Requirements:
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3

From this directory, run:

```bash
gradle assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## Planned work

This is an initial foundation, not the finished launcher. The following are not implemented yet:
- Home-screen placement, drag and drop, folders and dock persistence.
- Android AppWidgetHost integration and vertical widget stacks.
- Gesture customization and settings persistence.
- Icon-pack selection, adaptive icon normalization and detailed performance testing on the Redmi Note 13.
- Release signing and device validation.

No Zephyr source code or assets are included. The implementation is being written independently.


## Build status

The CI workflow uses the Android SDK preinstalled on GitHub-hosted runners and builds a debug APK artifact automatically on launcher changes.
