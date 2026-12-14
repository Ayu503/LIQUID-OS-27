# LIQUID OS 27 — Design System

## Visual north star

A calm, minimal, iOS-inspired interface built around adaptive Liquid Glass. The screen should show only useful information: typography, icons, controls, and widget content should remain visually prominent while unnecessary opaque widget backgrounds and decorative clutter are removed.

## Adaptive glass principles

1. Let the current wallpaper provide the visual foundation.
2. Use translucent tinted surfaces rather than solid opaque cards.
3. Use restrained highlights, fine borders, soft gradients, and rounded geometry to suggest depth.
4. Adapt tint and contrast to the wallpaper while keeping text readable.
5. Avoid permanent full-screen blur and expensive per-frame image processing on low-end hardware.
6. Prefer hardware-accelerated drawing, cached wallpaper-derived effects, and graceful reduced-effects modes.

## v0.3 implementation

- At launcher creation, draw the current wallpaper into a tiny 16×16 bitmap and estimate its average colour.
- Use that colour to tint reusable glass surfaces and choose a light or dark text palette from estimated luminance.
- Draw translucent gradients, a fine border, and a restrained top highlight with Canvas; no third-party library or continuous blur loop is used.
- Offer a reduced-glass setting from the launcher layout menu.
- The wallpaper estimate is refreshed when the launcher activity is recreated; it is not a live per-frame colour sampler.

## Rendering honesty

The first Android 9 prototype displays the system wallpaper behind the launcher and draws lightweight translucent surfaces. This is not yet true live background refraction or full-scene sampling. A later glass engine may sample the wallpaper, derive a palette, and cache a softened backdrop. Any real-time effect must be benchmarked on the Vivo U10 before it becomes the default.

## First-party widget family

- Clock and date
- Weather
- Calendar / upcoming events
- Battery
- Music
- Photos
- Notes
- Device information

Widget content should be minimal and wallpaper-aware. Avoid unnecessary opaque widget backgrounds; retain only the glass treatment needed for legibility. Third-party Android widgets remain as their developers designed them.

## System-wide companion surfaces

Planned: custom Control Center, volume companion panel, notification presentation, customization settings, gesture/shortcut hub, and lock-screen companion. Android and Vivo retain ownership of privileged system surfaces and secure authentication; these companions must use supported APIs and shortcuts rather than pretending to replace protected system UI.

## Performance tiers

- Adaptive (default): lightweight translucent layers, gradients, borders, and wallpaper-derived tint.
- Enhanced (optional): additional cached softness and highlights only when performance testing supports it.
- Reduced effects: less transparency and simpler drawing if frame pacing or memory pressure becomes poor.

## Accessibility and usability

Maintain readable contrast, sensible touch targets, scalable text, and reduced-motion options. Visual similarity must never make controls harder to read or use.


## v0.4 Update 1 — Custom settings

- Replaced the stock layout-settings AlertDialog with a custom rounded LIQUID panel.
- Added custom grid-column options and an Adaptive Glass control.
- Glass toggles update the existing GlassSurface views with `invalidate()` instead of calling `renderHome()`, avoiding a full launcher hierarchy rebuild for a visual-only preference.
- The custom panel is an initial implementation; device testing is required before treating the interaction as polished.


## v0.4 Update 2 — Adaptive Glass rendering fix

- Register each created glass surface so preference changes invalidate the visible surfaces rather than an empty list.
- Clear references to old surfaces when the home view is rebuilt, preventing stale view references.
- Preserve more of the sampled wallpaper colour and increase the adaptive tint opacity; reduced mode remains much subtler.
- The 16×16 sample remains a coarse average-colour estimate, not a spatially varying refraction map. This is a lightweight approximation.


## v0.4 Update 3 — Lightweight optical depth

- Add a layered wallpaper-tinted base with restrained lower-edge shading.
- Add a broad, low-opacity radial specular bloom, a fine inner bevel, and a curved upper reflection to suggest a convex glass surface.
- Keep the rendering Canvas-based and Android 9-compatible; no new library, continuous blur, background service, or per-frame image sampling is introduced.
- Reduced Glass skips the additional optical-depth layers.
- These are lighting and curvature cues, not true backdrop refraction. Device performance and visual quality still require verification on the Vivo U10.
