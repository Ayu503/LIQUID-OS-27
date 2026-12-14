# LIQUID OS 27 — Roadmap to 1.0 Beta

This roadmap treats **1.0 as the first public beta milestone**, not a claim that every Android system surface can be replaced. Each milestone should build on a working, installable APK and be checked on Android 9 hardware.

## v0.1 — Home-screen prototype

- Android HOME activity and default-launcher eligibility.
- Wallpaper-backed translucent glass surfaces.
- Minimalist clock and date.
- Weather placeholder and battery information card.
- Favourite dock, launchable app grid, and basic app list.

Status: prototype built and installed by the project owner.

## v0.2 — Launcher fundamentals

- Full-screen app drawer with live search and alphabetical browsing.
- App icons and labels loaded from installed Android launchable activities.
- Tap an app to launch it.
- Long-press an app in the drawer to add it to favourites.
- Long-press a dock favourite to remove it.
- Persistent favourite list and configurable 3-, 4-, or 5-column app grid.
- Both HOME and regular launcher intent filters, so the app can be opened from the app drawer too.
- No root, ADB, or special permissions required.

Implementation note: this milestone does not yet include drag-and-drop home placement or movable folders. Those need a proper persisted home-screen layout model and are planned for a later launcher iteration.

## v0.3 — Design system and adaptive glass engine

- [x] Sample a tiny wallpaper bitmap at launcher creation and estimate its average colour.
- [x] Adapt glass tint and choose a light/dark text palette from estimated wallpaper luminance.
- [x] Reusable Canvas-drawn glass surfaces with gradients, edge borders, and a top highlight.
- [x] Reduced-glass option in launcher layout settings.
- [ ] Shared typography, spacing, corner, icon, and motion tokens across all screens.
- [ ] Test and benchmark on 3 GB RAM / Snapdragon 665 class hardware.
- [ ] Further contrast tuning against varied real wallpapers.

Rendering remains lightweight wallpaper-backed translucency with an estimated palette; it is not live backdrop refraction.

## v0.4 — First-party widget collection

### Update 3 — Lightweight optical depth
- [x] Add layered shading and a restrained specular bloom to the reusable glass surface.
- [x] Add inner bevel and curved upper reflection to suggest optical thickness.
- [x] Keep the effect Android 9-compatible without adding a rendering dependency or continuous background work.
- [ ] Verify appearance and scrolling responsiveness on the Vivo U10.
- [ ] Benchmark whether the extra drawing layers need tuning for 3 GB RAM hardware.

### Update 2 — Adaptive Glass rendering fix
- [x] Register each GlassSurface so the Adaptive Glass toggle can invalidate the actual visible surfaces.
- [x] Clear old GlassSurface references when rebuilding the home view.
- [x] Strengthen the wallpaper-derived tint while retaining a reduced-effects mode.
- [ ] Verify visible tint changes with multiple wallpapers on the Vivo U10.

### Update 1 — Custom settings and responsive glass controls
- [x] Replace the stock launcher-layout AlertDialog with a custom LIQUID settings panel.
- [x] Add custom 3/4/5-column selection controls.
- [x] Apply Adaptive Glass changes by invalidating existing glass surfaces instead of rebuilding the entire home screen.
- [x] Persist the glass preference immediately.
- [ ] Verify the settings interaction and responsiveness on the Vivo U10.



Design direction: iOS-inspired minimalism with selective Material-inspired expressive details, implemented with Android 9-compatible components rather than requiring Android 12+ dynamic colour APIs.

- [x] Keep the existing live TextClock and date display as the first clock/date widget.
- [x] Replace the static battery label with a live first-party battery card: percentage, charging/full/on-battery state, battery glyph, and temperature when Android reports it.
- [ ] Device information card: memory, storage, Android version, and available device details.
- [ ] Attractive local notes widget with create/edit and persistent storage.
- [ ] Calendar agenda with optional calendar permission.
- [ ] Actual weather with manual city selection and an online data source.
- [ ] Proper first-party widget placement, sizing, and persistence architecture.
- [ ] Evaluate Android AppWidgetHost for third-party widgets; preserve their original appearance.

The current battery and clock/date components are rendered inside the launcher home screen. They are not yet independently placeable Android home-screen widgets. Build and test each stage on Android 9 hardware before expanding the collection.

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
