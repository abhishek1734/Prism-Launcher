# GlassLauncher — Design & Technical Specification (`DESIGN_SPEC.md`)

**Working Name:** `GlassLauncher`  
**Platform:** Android (Kotlin + Jetpack Compose)  
**SDK Targets:** `minSdk = 26` (Android 8.0), `targetSdk = 35` (latest stable SDK installed in environment; Android 15/16)  
**Milestone:** 1 of 7 — **Stop for review before writing Milestone 2 UI code.**

---

## 1. Reference Image Inventory & Coordinate Scaling

All pixel measurements are converted to `dp` using a **393 × 852 dp** reference viewport (`1 pt = 1 dp`).

| ID | File | Dimensions (px) | Subject | Conversion (`dp/px`) |
|----|------|-----------------|---------|----------------------|
| R1 | `832e7ce5...jpg` | 735 × 490 | Liquid Glass bottom nav pill (`Home / New / Radio / Library`) — heavy convex edge lensing & specular rim | Study crop (proportional) |
| R2 | `327f5a4e...jpg` | 1200 × 1500 | Liquid Glass weather widget (`28°C`, `MON–SUN` pills) — strong top-edge chromatic dispersion | Study crop (proportional) |
| R3 | `3ca33221...jpg` | 736 × 552 | Liquid Glass media player card — rounded artwork, scrubber, edge refraction | Study crop (proportional) |
| R4 | `3abdd9d3...jpg` | 1200 × 1200 | Dark Liquid Glass search/input surface corner close-up | Study crop (proportional) |
| R5 | `94eb0b63...jpg` | 520 × 628 | Control Center glass buttons + `Focus` pill over high-contrast foliage — chromatic red/blue lensing | Study crop (proportional) |
| R6 | `9d6d1006...jpg` | 734 × 892 | 2×2 frosted glass toggle pills (lighter blur, softer rim) | Study crop (proportional) |
| R7 | `e61012e9...jpg` | 736 × 1308 | **Full Control Center** (Now Playing card, 2×2 Connectivity cluster, 2 vertical sliders, 2×1 pills, 4×2 circle buttons) | `393 / 736 = 0.534` |
| R8 | `e81d35c5...jpg` | 736 × 1308 | **Full Control Center variant** (2×2 top pills, mid Now Playing, Focus pill + sliders + bottom row) | `393 / 736 = 0.534` |
| R9 | `aab769a3...jpg` | 736 × 1308 | **Full Control Center variant** (Focus pill + Connectivity cluster, Now Playing, sliders + stacked Launcher pills) | `393 / 736 = 0.534` |
| R10 | `image.png` | 1000 × 2000 | **Lock-screen-style clock preview** (tall thin glass numerals `11:28`, 3 circular complications, 2 bottom circular shortcuts) | `393 / 1000 = 0.393` |

### Responsive Width Scaling Formula (`360–412 dp` Android devices)
```kotlin
val REF_WIDTH_DP = 393f
fun scaleFactor(screenWidthDp: Float): Float =
    (screenWidthDp / REF_WIDTH_DP).coerceIn(0.916f, 1.048f)
```
- **360 dp:** `0.916×` (compact phones — prevents horizontal overflow while preserving 4-column proportions)
- **393 dp:** `1.000×` (reference baseline)
- **412 dp:** `1.048×` (tall/wide flagship phones)
- Spacing tokens scale linearly via `token * scale`; font sizes keep `sp` accessibility scaling clamped to `[0.9f, 1.25f]` where fixed grid alignment is required.

---

## 2. Extracted Design Tokens (at 393 × 852 dp)

### 2.1 Control Center (measured from R7, R8, R9 — `736 × 1308 px`)
- **4-column grid:** Total width `393 dp`
- **Horizontal outer margin:** `24 dp` (each side; active content width `= 345 dp`)
- **Grid gap (column & row):** `14 dp`
- **Single circle button diameter:** `(345 - 3 × 14) / 4 = 75.75 dp` → **`74 dp`** (rounded to even grid unit; slight margin breathing room)
- **2-column pill (e.g., Focus / Low Power):** width `162 dp` (`2 × 74 + 14`), height **`74 dp`**, full capsule (`radius = 37 dp`)
- **2×2 Connectivity cluster card:** `162 × 162 dp`, corner radius **`34 dp`**
  - Inner primary circles (Airplane, AirDrop/Hotspot, Wi-Fi): `62 dp`
  - Inner mini-cluster (Cellular, Bluetooth, etc.): 4 circles at `28 dp` with `6 dp` gap
- **Vertical Brightness & Volume sliders:** width **`74 dp`**, height **`162 dp`**, capsule corner radius **`37 dp`**
  - Active fill: solid white (`#FFFFFF` at 92–96%), centered glyph inside active/bottom region
- **Now Playing card (4×2 span):** width **`345 dp`**, height **`162 dp`**, corner radius **`32 dp`**
  - Album artwork: `96 × 96 dp` (inner padding `18 dp`, corner radius **`16 dp`**)
  - Output/audio route button: `36 dp` circle (`#FFFFFF` @ 16%)
  - Progress bar: height `5 dp`, capsule radius `2.5 dp`, track `#FFFFFF` @ 26%, fill `#FFFFFF` @ 90%
- **Right-edge vertical category rail** (visible in R7/R8/R9): 3 icons at `20 dp`, right inset `8 dp`, spacing `24 dp`

### 2.2 Weather & Media Glass Cards (measured proportionally from R2, R3)
- **Weather medium widget (4×2 home span):** `345 × 162 dp`, corner radius **`30 dp`**
  - Forecast day pills (`MON–SUN`): height `32 dp`, horizontal padding `10 dp`, active pill solid `#FFFFFF` with dark text (`#1B241E`)
  - High/Low chip pills: height `26 dp`, corner radius `13 dp`, fill `#000000` @ 28%
- **Media widget (4×2):** `345 × 162 dp`, corner radius **`32 dp`**
- **Search / input glass bar (R4):** height `56–64 dp` (compact pill `40 dp` on home screen, expanded `56 dp` in search overlay), corner radius **`28–32 dp`**

### 2.3 Lock-Screen-Style Clock & Complications Preview (measured from R10 — `1000 × 2000 px`)
- **Date line above clock:** centered, `18 sp`, weight `SemiBold`, letter-spacing `0.2 sp`, `#FFFFFF` @ 95%
- **Hero clock (`11:28`):** tall condensed thin/light glass numerals, height **`~236 dp`**, stroke-like translucent fill (`#FFFFFF` @ 78–86%) with soft top-lit gradient and `1 dp` inner specular rim
- **3 circular complication gauges:** diameter **`66 dp`**, gap `20 dp`, bottom margin above shortcuts `18 dp`
  - Ring stroke width `4.5 dp`, track `#FFFFFF` @ 30%, active arc `#FFFFFF` @ 95%
- **2 bottom circular shortcut buttons** (Flashlight, Camera): diameter **`54 dp`**, bottom inset `26 dp`, horizontal inset `32 dp`, dark/light adaptive glass circle

### 2.4 Home Screen Grid & Dock *(Assumptions — see Section 5)*
- **Columns × Rows (page 0 with 4×2 widget):** `4 × 4` app icons below the widget (or `4 × 6` on widget-free pages)
- **Horizontal margin:** `24 dp` (matches Control Center)
- **Icon size:** `60 × 60 dp` (`62 dp` on `412 dp` screens)
- **Column gap:** `(345 - 4 × 60) / 3 = 35 dp`
- **Row gap:** `24 dp` (includes `11.5 sp` label + `5 dp` spacing below icon)
- **Floating Dock:**
  - Width: `361 dp` (`16 dp` outer margin each side — slightly wider than icon grid for floating visual anchor)
  - Height: **`94 dp`** (`16 dp` top/bottom padding + `62 dp` icon)
  - Outer corner radius: **`36 dp`** (concentric with icon radius: `15 dp icon + 16 dp padding ≈ 31–36 dp`)
  - Bottom inset (above gesture bar): `14 dp`
- **Home Screen Search Pill (above dock):** height `32 dp`, min-width `88 dp`, capsule radius `16 dp`, bottom gap to dock `14 dp`
- **Page indicator dots:** `6 dp` active / `5 dp` inactive, spacing `7 dp`

### 2.5 Typography (Open Font: `Inter`, zero Apple fonts)
| Role | Size | Weight | Tracking | Notes |
|------|------|--------|----------|-------|
| Lock Clock (Hero) | `180–210 sp` | `Thin / ExtraLight` | `-2.0 sp` | Condensed display style (`fontFeatureSettings = "tnum"`) |
| Widget Temp (`28°`) | `54 sp` | `Regular / Medium` | `-1.5 sp` | Tabular numerals |
| Control Card Title | `16 sp` | `SemiBold` | `-0.2 sp` | Single line, ellipsis |
| Control Card Subtitle | `13.5 sp` | `Regular` | `-0.1 sp` | `#FFFFFF` @ 70% |
| Pill / Button Label | `13 sp` | `Medium` | `-0.1 sp` | 1–2 lines max |
| App Icon Label | `11.5 sp` | `Medium` | `0.0 sp` | Soft shadow (`alpha 0.60`, `blur 3 dp`, `offsetY 1 dp`) |
| Micro / Timestamp | `11 sp` | `Medium` | `+0.1 sp` | `#FFFFFF` @ 72%, tabular numerals |

### 2.6 Liquid Glass Layer Tokens
| Property | Light Variant | Dark Variant | Tinted / Clear Variant |
|----------|---------------|--------------|------------------------|
| Backdrop Blur | `24 dp` | `26 dp` | `18 dp` |
| Saturation Boost | `1.65×` | `1.55×` | `1.75×` |
| Tint Fill | `#FFFFFF` @ `18–26%` | `#12141A` @ `38–52%` | User accent @ `18%` + `#FFFFFF` @ `8%` |
| Specular Rim Width | `1.2 dp` | `1.0 dp` | `1.25 dp` |
| Rim Gradient Stops | TL `#FFFFFF` `78%` → mid `14%` → BR `56%` | TL `#FFFFFF` `54%` → mid `10%` → BR `38%` | TL `#FFFFFF` `82%` → mid `12%` → BR `64%` |
| Inner Highlight | `0.8 dp` top edge `#FFFFFF` @ `28%` | `0.6 dp` top edge `#FFFFFF` @ `18%` | `1.0 dp` top edge `#FFFFFF` @ `34%` |
| Edge Refraction (AGSL API 33+) | `disp = 14 px`, `chrom = 0.012` | `disp = 12 px`, `chrom = 0.009` | `disp = 16 px`, `chrom = 0.015` |
| Soft Drop Shadow | `radius = 24 dp`, `offsetY = 8 dp`, `#000000` @ `16%` | `radius = 24 dp`, `offsetY = 8 dp`, `#000000` @ `28%` | `radius = 20 dp`, `offsetY = 6 dp`, `#000000` @ `14%` |
| Press Interaction | Scale `0.95f` (pills/cards) / `1.06f` (circles), spring `dampingRatio = 0.65f, stiffness = 450f`, rim alpha `+0.25f`, lens squash `disp × 1.35f` | Same | Same |

---

## 3. Continuous Corners (`SmoothRoundedCornerShape`)

Plain `RoundedCornerShape` uses circular arcs with curvature discontinuities at the straight-to-curve junction. We will implement a reusable `SmoothRoundedCornerShape(radius: Dp, smoothing: Float = 0.6f)` using cubic Bézier corner curves approximating a continuous superellipse (squircle):
- Applied to: **app icons** (`radius = iconSize * 0.24f`), **dock**, **widgets**, **folders**, **Control Center connectivity cluster**, **Now Playing card**.
- Circles (Control Center buttons, sliders, complications, search pill) remain true `CircleShape` / `RoundedCornerShape(percent = 50)`.

---

## 4. Liquid Glass Pipeline — Library Evaluation & Choice

| Approach | Pros | Cons | Decision |
|----------|------|------|----------|
| **`chrisbanes/Haze`** | Mature, active, Compose Multiplatform, good API for backdrop blur + tint | Does **not** ship convex edge lensing/refraction or chromatic aberration out of the box; still needs custom AGSL layer | Not primary |
| **`Kyant0/AndroidLiquidGlass`** | Purpose-built for Android Liquid Glass with AGSL lensing & refraction | Younger dependency; less predictable maintenance & harder to enforce our strict ≤3 live-blur cap and static wallpaper cache | Reference only |
| **Custom `GlassSurface` (AGSL `RuntimeShader` + Cached Wallpaper Backdrop)** | Full control over: (1) static pre-blurred wallpaper sampling with offset math (**zero live blur** on resting home screen!), (2) hard cap `<= 3` live-blur surfaces, (3) reusable singleton `RuntimeShader` & `RenderEffect`, (4) exact refraction + chromatic rim matching R1–R5, (5) clean API 26–32 fallback | ~250 LOC of shader + bitmap helper code to maintain | **Chosen** |

**API Fallback Matrix:**
- **API 33+ (Android 13+):** Full `RuntimeShader` (AGSL) convex lensing + subtle chromatic dispersion + `RenderEffect.createBlurEffect` on cached/live backdrop.
- **API 31–32 (Android 12/12L):** `RenderEffect.createBlurEffect` (no AGSL refraction) + gradient specular rim.
- **API 26–30 (Android 8–11) & Low Tier:** Pre-blurred static wallpaper slice (or flat translucent fill on Low tier) + specular rim border.

---

## 5. Performance Architecture & Quality Tiers

- **Static Wallpaper Cache:** On wallpaper change, pre-compute **one** blurred (`24 dp`) + saturated (`1.65×`) bitmap off the main thread. All resting home widgets, icons, and dock sample their screen-aligned sub-rect from it via offset math (**zero live blur per frame**).
- **Live Blur Hard Cap:** Max `<= 3` simultaneous live-blur surfaces (only active during dragging, scrolling, or Control Center slide-in).
- **Icon Pipeline:** `LauncherApps` API off main thread → pre-rasterize shaped/tinted icon into a single `144×144` bitmap → `LruCache` → never re-mask per frame.
- **Zero-Recomposition Animations:** Drive drags, jiggle, press scale, and Control Center slide strictly inside `graphicsLayer {}` / `Animatable`.
- **Quality Tiers (`JankStats` runtime monitor):**
  - `HIGH`: API 33+, ≥ 6 GB RAM, full AGSL lensing + live blur cap 3.
  - `MEDIUM`: API 31–32 or 4–6 GB RAM, cached blur + no chromatic dispersion, live blur cap 1.
  - `LOW`: API 26–30, < 4 GB RAM, or auto-downgraded when `> 5%` frames are janky — flat translucent fills, no shaders.
- **Benchmarks & Testing:** Baseline Profile + R8 release minification + Macrobenchmark (`home swipe`, `app-library open`, `Control Center open`, `drag icon`, `widget scroll`). Targets: `p95 < 12 ms` (60 Hz) / `< 8 ms` (120 Hz), cold start `< 500 ms`. Unit tests for grid math + Roborazzi/Paparazzi screenshot tests at `393 dp` width.

---

## 6. Unmeasured Items & Assumptions

None of the 10 attached images show a **full Home Screen app grid** with icons and dock in context. Therefore, the following tokens are derived proportionally from the Control Center grid (R7–R9) and standard 393×852 pt proportions:
1. Home screen icon size (`60 dp`), column gap (`35 dp`), row gap (`24 dp`), and dock height (`94 dp`).
2. Home screen grid density (`4 × 4` below a 4×2 widget, `4 × 6` on widget-free pages).
3. App Library 2×2 folder card dimensions (assumed `166 × 166 dp`, matching Control Center 2×2 Connectivity cluster proportions).
4. Swipe-down Spotlight search spacing and result grid (4 columns, `60 dp` icons).
5. R1–R6 are cropped design studies with no device frame; their refraction/rim strengths are matched visually rather than by exact pixel width.

---

## 7. Android Platform Constraints & Closest Alternatives

| Feature | Android Limitation | Closest Alternative Implemented |
|---------|-------------------|--------------------------------|
| **True OS Lock Screen (R10)** | Modern Android does not allow 3rd-party launchers to replace the system lock screen securely | In-launcher **lock-screen-style clock & complications preview** / wallpaper style |
| **Control Center System Toggles** | Wi-Fi, Cellular, Airplane, Bluetooth cannot be silently toggled by normal apps on Android 10+ | Open the native Android Settings Panel (`Settings.Panel.ACTION_INTERNET_CONNECTIVITY`, etc.) or show live state with one-tap panel |
| **Focus / Do Not Disturb** | Requires `ACCESS_NOTIFICATION_POLICY` permission | Request permission gracefully; fall back to opening DND settings |
| **System Brightness Slider** | Requires `WRITE_SETTINGS` permission | Prompt once; adjust window brightness immediately as fallback |
| **Now Playing Media Card** | Requires `NotificationListenerService` to read active `MediaSession` | Implement real `MediaSessionManager` binding with permission onboarding; clean idle placeholder otherwise |
| **Status Bar / Gesture Pill** | Controlled by Android System UI | Edge-to-edge transparent system bars with matching light/dark icon polarity |

---

## 8. Milestone Checklist

- [x] **Milestone 1:** `DESIGN_SPEC.md` *(current — awaiting your review & approval)*
- [ ] **Milestone 2:** `SmoothRoundedCornerShape` + `GlassSurface(shape, style)` + variant test screen
- [ ] **Milestone 3:** Home grid + dock + cached wallpaper pipeline + pre-rasterized icon shaping/theming
- [ ] **Milestone 4:** `AppWidgetHost` widgets + folders + jiggle/drag editing
- [ ] **Milestone 5:** App Library + swipe-down search
- [ ] **Milestone 6:** Control Center panel + lock-screen-style clock/complications preview
- [ ] **Milestone 7:** Quality tiers + `JankStats` + Baseline Profile + R8 + Macrobenchmark + API < 33 fallbacks

**Please review this `DESIGN_SPEC.md` and let me know if you want any measurements, tokens, or architectural choices adjusted before I start Milestone 2.**
