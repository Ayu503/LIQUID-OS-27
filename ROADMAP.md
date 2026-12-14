# LIQUID OS 27 — Roadmap to 1.0 Beta

This roadmap treats **1.0 as the first public beta milestone**, not a claim that every Android system surface can be replaced. Each milestone should build on a working, installable APK and be checked on Android 9 hardware.

## v0.1 — Home-screen prototype

Goal: prove the visual foundation and basic launcher flow.

- Android HOME activity and default-launcher eligibility.
- Wallpaper-backed translucent glass surfaces.
- Minimalist clock and date.
- First-party weather placeholder until a data source is implemented.
- Battery information card.
- Favourite dock with launchable apps.
- App grid and basic all-apps list.
- Lightweight native Android drawing; no heavy blur dependency.

Acceptance checks:
- Builds as a debug APK.
- Installs and opens on Android 9.
- Can launch installed apps.
- Does not require root, ADB, or a computer for normal use.
- Does not claim true live refraction yet.

## v0.2 — Launcher fundamentals

- Proper app drawer with search and alphabetical browsing.
- Home-screen page model and configurable grid.
- Add/remove/rearrange shortcuts.
- Folder basics.
- Persistent preferences and first-run setup.
- Gesture settings using supported launcher interactions.
- Reliable default-launcher onboarding.

## v0.3 — Design system and adaptive glass engine

- Shared typography, spacing, corner, icon, and motion tokens.
- Wallpaper colour extraction and adaptive tint.
- Reusable glass surfaces.
- Contrast-aware text and controls.
- Cached backdrop effects and reduced-effects mode.
- Benchmarking on 3 GB RAM / Snapdragon 665 class hardware.
- Clearly distinguish simulated translucency from any verified live backdrop sampling.

## v0.4 — First-party widget collection

Build LIQUID OS widgets with minimal content and no unnecessary opaque backgrounds:

- Clock and date.
- Weather.
- Calendar / upcoming events.
- Battery.
- Music controls.
- Photos.
- Notes.
- Device information.

Support small, medium, and large sizes where practical. Third-party Android widgets remain in their original appearance; do not force them into the LIQUID design.

## v0.5 — Companion panels

- Custom Control Center with supported shortcuts and sliders.
- Volume companion panel.
- Notification presentation through explicitly granted notification access, if enabled.
- Settings and customization hub.
- Accessibility shortcuts and gesture configuration.
- Respect Android/Vivo restrictions on protected system panels.

## v0.6 — Lock-screen companion and polish

- Lock-screen-inspired clock and widget designs where supported.
- Shortcuts that work without bypassing secure Android authentication.
- Wallpaper and sound settings guidance.
- Accessibility, text scaling, contrast, and reduced motion.
- Animation and memory optimizations.

## v0.7 — Integration and reliability

- Consistent transitions between launcher and companion screens.
- Permission education and graceful denial handling.
- State restoration after process death.
- Battery and background-use review.
- Device compatibility checks for Android 9 and newer supported versions.
- Crash and layout fixes.

## v0.8 — Feature-complete preview

- Complete first-party widget set.
- Customization options.
- Gesture and shortcut settings.
- Control Center and volume companion.
- Notification companion where supported.
- Known-limitations page and onboarding.

## v0.9 — Release candidate

- Freeze major features.
- Test install, update, default launcher, app launch, widgets, rotation, low memory, and permissions.
- Test on real Android 9 hardware.
- Fix critical bugs and performance regressions.
- Prepare clear privacy and permissions explanations.

## v1.0 — Public beta

- First coherent beta release.
- Signed release APK and version notes.
- Known issues and supported-device list.
- Backup/export of launcher preferences if implemented.
- Feedback and bug-report route.
- No claim of system-wide replacement or iOS-identical privileged panels.

## Project-wide rules

1. Android 9 compatibility is a first-class requirement.
2. Target low-end devices, including 3 GB RAM.
3. No root or ADB dependency for normal use.
4. Keep dependencies and background services minimal.
5. Make advanced effects optional and performance-aware.
6. Ask for permissions only when a feature needs them.
7. Preserve Android security and user control.
8. First-party widgets are designed in LIQUID style; third-party widgets are not forcibly restyled.
9. Every milestone should build and be verified before moving on.
