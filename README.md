# LIQUID OS 27

A lightweight, iOS-inspired Android launcher and companion interface for Android 9 and newer.

## Core vision

LIQUID OS 27 aims to bring a cohesive, adaptive Liquid Glass-inspired experience to low-end Android devices. The project prioritizes a clean, minimal home screen, first-party widgets, translucent surfaces, consistent typography, and smooth interactions without requiring root, ADB, or a computer for normal installation and use.

This is an Android launcher and companion app—not a replacement Android operating system or firmware.

## Design requirements

- **Adaptive Liquid Glass:** surfaces should respond visually to wallpaper colours and surrounding content, using lightweight gradients, translucency, highlights, and depth.
- **Minimal first-party widgets:** build our own clock, date, weather, calendar, battery, music, photos, notes, and device-information widgets. Keep widget content clean and remove unnecessary opaque backgrounds so the essential information remains prominent.
- **Third-party widgets:** support normal Android widgets where possible, without forcing them into an iOS-like appearance.
- **Unified iOS-inspired language:** consistent typography, spacing, rounded geometry, iconography, transitions, and light/dark presentation across the launcher and companion panels.
- **Low-end performance:** target 3 GB RAM devices such as the Vivo U10; avoid expensive always-on blur, excessive background services, and unnecessary dependencies.
- **Android 9 compatibility:** minimum SDK 23; target SDK 28 for the initial prototype.
- **No ADB/root dependency:** everyday setup and use should rely on normal Android settings, launcher selection, shortcuts, gestures, and explicitly granted permissions.

## Important rendering reality

Android 9 does not provide ordinary third-party launchers with a universal, low-cost API for true system-wide live backdrop refraction identical to iOS. The first prototype therefore uses the system wallpaper behind lightweight translucent surfaces, gradients, and edge highlights. More advanced wallpaper-aware rendering and cached effects can be explored after measuring performance on real hardware. The project must not claim true live refraction until it is implemented and verified.

## Current status

Version 0.1 is the foundation: an Android launcher activity, wallpaper-backed glass-card prototype, basic app launching, and a GitHub Actions debug-APK workflow. The visual system and widgets are prototypes and will be developed incrementally.

## Package

`com.ayush.liquidos27`


## v0.4 Update 3

The reusable glass surface now includes lightweight layered shading, a restrained specular bloom, an inner bevel, and a curved upper reflection. The implementation remains Android 9-compatible and uses no new rendering dependency or continuous blur service. These details suggest optical thickness; they are not true live backdrop refraction. Test the APK on the Vivo U10 before treating the visual and performance changes as verified.
