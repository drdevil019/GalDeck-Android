# GalDeck Design System Specification (`DESIGN.md`)

> **Design DNA**: Dark-Obsidian Handheld Canvas × Sakura-Pink & Electric-Violet Optical Liquid Glass × Unobstructed CG-First Ergonomics.
>
> Synthesized from our curated GitHub UI references:
> - **Optical Glass & Motion**: `Kyant0/AndroidLiquidGlass` (AGSL refraction & Fresnel rim), `feice11/mochi-compose` (spring physics & continuous corners), `chrisbanes/haze` (API 26+ blurred surfaces), `RMvdesi/obsidian-prism` (optical translucency discipline).
> - **Dynamic Color & Layout**: `jordond/MaterialKolor` (tonal cover/studio mood tinting), `ximu3/vnite` (poster-wall density & status clarity), `GoldenPotato137/PotatoVN` (immersive hero & non-cluttered metadata strips), `RafaelGoulartB/Heronite` (handheld focus glow & hero banners).
> - **Craft & Anti-Slop Guardrails**: `pbakaus/impeccable`, `Meliwat/awesome-ios-design-md`, `kzhrknt/awesome-design-md-jp` (CJK/Japanese typography & cross-platform token parity).

---

## 1. Visual Hierarchy & Core Principles

1. **Artwork Is Sacred**: In-game CGs, character sprites, and Steam hero artwork always own the viewport. Chrome, HUD pills, and metadata containers remain translucent, collapsible, and edge-anchored.
2. **Layered Obsidian Depth (Never Flat Black)**: Separate depth via calibrated blue-black obsidian tiers (`#0F111A` → `#141724` → `#1C2032`) paired with `1dp` specular hairline borders rather than heavy opaque boxes or drop-shadow mud.
3. **Optical Liquid Glass With Graceful Tiering**:
   - **Tier A (Android 13+ / API 33+)**: Real AGSL `RuntimeShader` optical Fresnel rim, diagonal light sheen, and subtle chromatic edge highlight (`GalDeckOpticalGlass.kt`), plus `chrisbanes/haze` backdrop blur on library surfaces.
   - **Tier B (Android 8–12 / API 26–32 & Legacy GPUs)**: Multi-stop translucent frosted obsidian gradient + top-edge specular hairline (`#38FFFFFF` → `#12FFFFFF`), guaranteeing zero shader crashes on older Huawei Mali / Maleoon drivers.
4. **Anti-Slop Restraint**:
   - At most **2 compact visual badges** per library card (compatibility/status + GalDeck studio/engine pill).
   - No raw emoji buttons in production chrome—use Material Rounded vector glyphs with clear semantic contrast.
   - Maintain WCAG AA `>= 4.5:1` contrast for all body/title text on dark obsidian and glass panels.

---

## 2. Color Tokens (Jetpack Compose ↔ HarmonyOS ArkUI Parity)

| Token Name | Hex (ARGB/RGB) | Jetpack Compose (`Color.kt` / `GalDeckVisualTokens`) | HarmonyOS ArkUI (`Constants.ets`) | Role |
| :--- | :--- | :--- | :--- | :--- |
| **Obsidian Canvas** | `#0F111A` | `PluviaBackground` / `ObsidianBg` | `#0F111A` | Primary screen backdrop |
| **Midnight Panel** | `#141724` | `PluviaSurface` / `ObsidianSurface` | `#141724` | Top/bottom bars, docked panels |
| **Elevated Surface** | `#1C2032` | `PluviaSurfaceElevated` / `ObsidianElevated` | `#181C2B` | Cards, info tiles, dialogs |
| **Optical Glass Fill** | `#CC141828` | `ObsidianGlass` | `#CC141828` + `backdropBlur(20)` | Floating HUD & Hero action bar |
| **Specular Hairline** | `#38FFFFFF` | `SpecularTop` | `#38FFFFFF` | Top-left optical refraction edge |
| **Obsidian Border** | `#2B314A` | `PluviaBorder` | `#272D45` | Subtle card & tile outline |
| **Sakura Primary** | `#FF6B9E` | `PluviaPrimary` / `SakuraPink` | `#FF6B9E` | Primary brand accent, focus, active VN state |
| **Sakura Highlight** | `#FFB6C1` | `SakuraHighlight` | `#FFB6C1` | Optical rim glow, active HUD badges |
| **Electric Violet** | `#7C5CFF` | `PluviaPurple` / `ElectricViolet` | `#7C5CFF` | Secondary brand gradient stop, download CTA |
| **Starlight Cyan** | `#48BFE3` | `PluviaCyan` / `StarlightCyan` | `#48BFE3` | Tertiary accent, cloud sync & streaming |
| **Emerald Ready** | `#2EE59D` | `PluviaSuccess` / `StatusInstalled` | `#2EE59D` | Installed / verified / playable indicator |
| **Text Primary** | `#F5F7FF` | `PluviaForeground` | `#F5F7FF` | High-contrast titles & controls |
| **Text Muted** | `#9AA3C2` | `PluviaForegroundMuted` | `#9AA3C2` | Subtitles, metadata, secondary labels |

---

## 3. Dynamic Per-Studio & Benchmark Mood Tinting (`GalDeckPaletteResolver`)

Inspired by `MaterialKolor` and `Vnite`, focusing or opening a curated Galgame subtly shifts ambient backdrop bloom, card focus halo, detail banner rim, and in-game HUD accent to match the title's emotional atmosphere:

| Studio / Title Mood | Primary Accent | Soft Glow | Typical Works |
| :--- | :--- | :--- | :--- |
| **YUZUSOFT / 柚子社** | `#FF6B9E` (Sakura Blossom) | `#FFB6C1` | Senren\*Banka, Sabbat of the Witch, Café Stella |
| **Key / VISUAL ARTS** | `#48BFE3` (Starlight Azure) | `#93C5FD` | CLANNAD, Summer Pockets, Kanon, AIR, planetarian |
| **Frontwing × 枕社 / ATRI** | `#38BDF8` (Deep Ocean Starlight) | `#7DD3FC` | ATRI, GINKA, Grisaia, Wonderful Everyday |
| **PALETTE / 调色板** | `#9D7BFF` (Mystic Amethyst) | `#C4B5FD` | 9-nine- (Ep1–4 + NewEpisode), Mashiroiro Symphony |
| **Madosoft / 窗社** | `#F472B6` (Berry Rose) | `#FBCFE8` | Hamidashi Creative, Wagamama High Spec, Select Oblige |
| **SAGA PLANETS** | `#FBBF24` (Golden Amber) | `#FDE68A` | Kinkoi: Golden Loveriche, Hatsuyuki Sakura |
| **NEKO WORKs** | `#FB923C` (Caramel Peach) | `#FED7AA` | NEKOPARA Vol. 0–4 / Extra / After |
| **SMEE / ASa / HOOKSOFT** | `#FF85A1` (Sweet Coral) | `#FFC2D1` | Making\*Lovers, Fureraba, Koikari, Sankaku Ren'ai |
| **Purple Software / 紫社** | `#A855F7` (Royal Violet) | `#D8B4FE` | ChronoClock, Kunado Chronicles, Aoi Tori, Hapymaher |
| **Lose / Sprite / FAVORITE / Whirlpool** | `#34D399` (Emerald Breeze) | `#A7F3D0` | Maitetsu, Aokana, Hoshizora no Memoria, NEKO-NIN |
| **TYPE-MOON / 型月** | `#60A5FA` (Starry Cobalt) | `#BFDBFE` | Fate/stay night REMASTERED, Witch on the Holy Night |
| **MAGES. / 科学ADV** | `#22D3EE` (Divergence Cyan) | `#A5F3FC` | STEINS;GATE series, CHAOS;HEAD/CHILD, ROBOTICS;NOTES |
| **AQUAPLUS / Innocent Grey / Nitroplus** | `#F43F5E` (Crimson Rose) | `#FDA4AF` | WHITE ALBUM, Utawarerumono, The Shell, Song of Saya |

---

## 4. CJK & Japanese Typography Scale

- **Line-height discipline**: Japanese & Simplified Chinese titles/descriptions breathe cleanly with generous vertical rhythm (`>= 1.35x` for headings, `>= 1.45x` for body descriptions).
- **Tabular numerals (`fontFeatureSettings = "tnum"`)**: Applied to download percentages, playtime counters, and achievement counts to eliminate horizontal jitter during live updates.
- **Truncation safety**: Library card titles cap at `2` lines (capsule) or `1` line (landscape/list) with `TextOverflow.Ellipsis`; engine/studio pills enforce `softWrap = false` and `maxLines = 1`.

---

## 5. Motion Choreography & Touch Ergonomics

- **Spring Expansion (`GalgameTouchBarOverlay`)**:
  - Morph between collapsed `VN` optical pill and expanded action dock uses `spring(dampingRatio = 0.74f, stiffness = 420f)` — lively, tactile, never sluggish.
- **Tactile Press Feedback**:
  - Interactive optical chips animate `scale` to `0.92f` on press (`spring(dampingRatio = 0.65f, stiffness = 700f)`).
- **Ghost Mode (CG Preservation)**:
  - In-game HUD supports a one-tap **柔光/极简半透模式** (`alpha = 0.44f`) and full collapse to a corner pill, ensuring players never have to fight UI controls during emotional CG scenes.
- **Gamepad + Touch Dual Ergonomics**:
  - Preserve full D-pad/controller `focusRing` semantics on every modified library and detail surface while enhancing visual polish for direct-touch phones and tablets (e.g., Huawei Mate 80 Pro Max & MatePad Pro 2025).
