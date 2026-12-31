package app.gamenative.galgame

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Shared Dark-Obsidian × Sakura-Pink optical handheld tokens (mirrors `docs/DESIGN.md`).
 */
object GalDeckVisualTokens {
    val ObsidianBg = Color(0xFF0F111A)
    val ObsidianSurface = Color(0xFF141724)
    val ObsidianElevated = Color(0xFF1C2032)
    val ObsidianGlass = Color(0xCC141828)
    val ObsidianBorder = Color(0xFF2B314A)

    val SakuraPink = Color(0xFFFF6B9E)
    val SakuraHighlight = Color(0xFFFFB6C1)
    val ElectricViolet = Color(0xFF7C5CFF)
    val StarlightCyan = Color(0xFF48BFE3)
    val EmeraldReady = Color(0xFF2EE59D)

    val SpecularTop = Color(0x40FFFFFF)
    val SpecularBottom = Color(0x14FFFFFF)

    val TextPrimary = Color(0xFFF5F7FF)
    val TextMuted = Color(0xFF9AA3C2)
}

/**
 * Studio- and benchmark-derived ambient mood palette used across the library backdrop,
 * studio/engine pill badges, detail preset banner, and in-game optical VN HUD.
 */
@Immutable
data class GalDeckMoodPalette(
    val studioBadge: String,
    val accent: Color,
    val accentSoft: Color,
    val ambientTop: Color,
    val ambientBottom: Color,
    val glassFill: Color,
    val borderRim: Color,
)

/**
 * Resolves harmonious dark-mode optical accent palettes from a curated [GalgameProfile] or
 * [GalgameStudio], keeping contrast crisp against deep obsidian surfaces.
 */
object GalDeckPaletteResolver {
    fun resolveMoodForStudio(studio: GalgameStudio): GalDeckMoodPalette {
        val accent = Color(studio.accentColorArgb)
        val accentSoft = lerp(accent, Color.White, 0.34f)
        val ambientTop = accent.copy(alpha = 0.22f)
        val ambientBottom = lerp(accent, GalDeckVisualTokens.ElectricViolet, 0.45f).copy(alpha = 0.16f)
        val glassFill = lerp(GalDeckVisualTokens.ObsidianGlass, accent, 0.10f).copy(alpha = 0.80f)
        val borderRim = lerp(accentSoft, Color.White, 0.20f).copy(alpha = 0.42f)
        return GalDeckMoodPalette(
            studioBadge = studio.shortBadge,
            accent = accent,
            accentSoft = accentSoft,
            ambientTop = ambientTop,
            ambientBottom = ambientBottom,
            glassFill = glassFill,
            borderRim = borderRim,
        )
    }

    fun resolveMoodForProfile(profile: GalgameProfile): GalDeckMoodPalette {
        val base = resolveMoodForStudio(profile.studio)
        // Signature benchmark hero tints (Senren*Banka sakura crimson, ATRI deep-sea starlight).
        return when (profile.steamAppId) {
            GalgameCatalog.STEAM_APP_ID_SENREN_BANKA -> base.copy(
                accent = GalDeckVisualTokens.SakuraPink,
                accentSoft = GalDeckVisualTokens.SakuraHighlight,
                ambientTop = GalDeckVisualTokens.SakuraPink.copy(alpha = 0.26f),
                ambientBottom = Color(0xFF9F1239).copy(alpha = 0.18f),
            )
            GalgameCatalog.STEAM_APP_ID_ATRI -> base.copy(
                accent = Color(0xFF38BDF8),
                accentSoft = Color(0xFFBAE6FD),
                ambientTop = Color(0xFF38BDF8).copy(alpha = 0.25f),
                ambientBottom = Color(0xFF1E3A8A).copy(alpha = 0.22f),
            )
            else -> base
        }
    }

    fun resolveMoodForAppId(appId: String?): GalDeckMoodPalette? {
        val profile = GalgameCatalog.findBySteamAppId(appId) ?: return null
        return resolveMoodForProfile(profile)
    }

    fun defaultMood(): GalDeckMoodPalette = resolveMoodForStudio(GalgameStudio.YUZUSOFT)
}

/**
 * AGSL optical liquid-glass sheen & Fresnel rim shader for Android 13+ (API 33+).
 * Renders premultiplied alpha output to keep Compose blending crisp over CG artwork.
 */
private const val AGSL_OPTICAL_GLASS_SHADER = """
uniform float2 resolution;
uniform float4 tintColor;
uniform float4 accentColor;
uniform float shimmerAlpha;

half4 main(float2 fragCoord) {
    float2 safeRes = max(resolution, float2(1.0, 1.0));
    float2 uv = fragCoord / safeRes;
    float diag = smoothstep(0.0, 0.90, 1.0 - (uv.x * 0.55 + uv.y * 0.85));
    float topRim = exp(-uv.y * 7.5);
    float bottomRim = exp(-(1.0 - uv.y) * 9.5);
    float leftEdge = exp(-uv.x * 6.5) * 0.35;
    half3 base = half3(tintColor.rgb);
    half3 accent = half3(accentColor.rgb);
    half3 col = mix(base, accent, half(clamp(diag * 0.15 + leftEdge * 0.16, 0.0, 0.28)));
    col += half3(1.0, 0.98, 1.0) * half(topRim * 0.15 * shimmerAlpha);
    col += accent * half(bottomRim * 0.14 * shimmerAlpha);
    half alpha = half(clamp(tintColor.a + topRim * 0.05, 0.0, 0.95));
    return half4(col * alpha, alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createOpticalGlassBrush(
    width: Float,
    height: Float,
    tintColor: Color,
    accentColor: Color,
    shimmerAlpha: Float,
): Brush? = runCatching {
    val shader = RuntimeShader(AGSL_OPTICAL_GLASS_SHADER)
    shader.setFloatUniform("resolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
    shader.setFloatUniform("tintColor", tintColor.red, tintColor.green, tintColor.blue, tintColor.alpha)
    shader.setFloatUniform("accentColor", accentColor.red, accentColor.green, accentColor.blue, accentColor.alpha)
    shader.setFloatUniform("shimmerAlpha", shimmerAlpha)
    ShaderBrush(shader)
}.getOrNull()

/**
 * Optical liquid-glass surface modifier:
 * - On Android 13+ (API 33+): renders a real AGSL Fresnel/specular sheen shader (gracefully
 *   catching any GPU driver compilation edge case).
 * - When [hazeState] is provided on Compose library/detail screens: layers real `chrisbanes/haze`
 *   backdrop blur behind the optical tint.
 * - On Android 8–12 (API 26–32) or over external XServer SurfaceViews: renders a calibrated
 *   multi-stop translucent obsidian gradient with top-left specular hairline rim.
 */
fun Modifier.galDeckOpticalGlass(
    shape: Shape = RoundedCornerShape(18.dp),
    accentColor: Color = GalDeckVisualTokens.SakuraPink,
    tintColor: Color = GalDeckVisualTokens.ObsidianGlass,
    borderWidth: Dp = 1.dp,
    shimmerAlpha: Float = 1f,
    hazeState: HazeState? = null,
    blurRadius: Dp = 18.dp,
): Modifier {
    val withOptionalHaze = if (hazeState != null) {
        this.clip(shape).hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = Color.Transparent,
                tint = HazeTint(tintColor.copy(alpha = (tintColor.alpha * 0.72f).coerceIn(0.25f, 0.85f))),
                blurRadius = blurRadius,
                noiseFactor = 0f,
                fallbackTint = HazeTint(tintColor),
            ),
        )
    } else {
        this.clip(shape)
    }

    val specularBorder = Brush.linearGradient(
        colors = listOf(
            lerp(GalDeckVisualTokens.SpecularTop, accentColor.copy(alpha = 0.65f), 0.38f),
            accentColor.copy(alpha = 0.22f),
            GalDeckVisualTokens.SpecularBottom,
        ),
    )

    return withOptionalHaze
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val agslBrush = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                createOpticalGlassBrush(size.width, size.height, tintColor, accentColor, shimmerAlpha)
            } else {
                null
            }
            val fallbackBrush = Brush.linearGradient(
                colors = listOf(
                    lerp(tintColor, accentColor, 0.12f).copy(alpha = (tintColor.alpha + 0.04f).coerceAtMost(0.95f)),
                    tintColor,
                    lerp(tintColor, Color(0xFF0A0C14), 0.28f).copy(alpha = tintColor.alpha),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            onDrawBehind {
                drawOutline(outline = outline, brush = agslBrush ?: fallbackBrush)
            }
        }
        .border(borderWidth, specularBorder, shape)
}

/**
 * Compact optical pill showing a curated Galgame's studio & engine (e.g. `柚子社 · KrkrZ`,
 * `Key · Siglus`, `窗社 · Artemis`, `MAGES · SciADV`) on library grid and list cards.
 */
@Composable
fun GalDeckStudioBadge(
    profile: GalgameProfile,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val mood = remember(profile.steamAppId, profile.studio) {
        GalDeckPaletteResolver.resolveMoodForProfile(profile)
    }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(mood.glassFill.copy(alpha = 0.84f))
            .border(0.8.dp, mood.borderRim, shape)
            .padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 2.5.dp else 4.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 5.dp else 6.dp)
                .clip(CircleShape)
                .background(mood.accent),
        )
        Text(
            text = "${mood.studioBadge} · ${profile.engine.shortHudName}",
            color = mood.accentSoft,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * PotatoVN-inspired optical glass preset banner displayed on the game detail screen whenever
 * viewing a curated Galgame, surfacing auto-tuned Wine/CJK/media/touch capabilities cleanly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalDeckDetailPresetBanner(
    appId: String,
    modifier: Modifier = Modifier,
) {
    val profile = remember(appId) { GalgameCatalog.findBySteamAppId(appId) } ?: return
    val mood = remember(profile.steamAppId, profile.studio) {
        GalDeckPaletteResolver.resolveMoodForProfile(profile)
    }
    val shape = RoundedCornerShape(16.dp)
    val tierLabel = when (profile.verificationTier) {
        VerificationTier.BASELINE_UNIT -> "Unit 0 基准验收"
        VerificationTier.FEASIBILITY_VALIDATION -> "Unit 1 跨作验证"
        VerificationTier.STUDIO_FULL_COVERAGE -> "厂牌全覆盖"
        VerificationTier.SUPPORTED_VN -> "VN 专项预设"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .galDeckOpticalGlass(
                shape = shape,
                accentColor = mood.accent,
                tintColor = GalDeckVisualTokens.ObsidianGlass,
                borderWidth = 1.dp,
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = mood.accent,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "GalDeck 专属 VN 调优已就绪",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = GalDeckVisualTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${profile.studio.displayName} · ${profile.engine.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GalDeckVisualTokens.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = mood.accent.copy(alpha = 0.18f),
                border = BorderStroke(0.8.dp, mood.accent.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = tierLabel,
                    color = mood.accentSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            GalDeckCapabilityPill(
                icon = Icons.Rounded.Memory,
                label = if (profile.engine.preferWineD3dForLegacyDDraw) "WineD3D + DDraw" else "GPU 安全 DXVK",
                accent = mood.accent,
            )
            GalDeckCapabilityPill(
                icon = Icons.Rounded.Translate,
                label = "CJK 字体挂载",
                accent = mood.accent,
            )
            if (profile.enableGstreamerWorkaround) {
                GalDeckCapabilityPill(
                    icon = Icons.Rounded.Movie,
                    label = "GStreamer 播片",
                    accent = mood.accent,
                )
            }
            if (profile.enableTouchscreenMode) {
                GalDeckCapabilityPill(
                    icon = Icons.Rounded.TouchApp,
                    label = "直触手势 + 光学 HUD",
                    accent = mood.accent,
                )
            }
        }

        if (profile.notes.isNotBlank()) {
            Text(
                text = profile.notes,
                style = MaterialTheme.typography.bodySmall,
                color = GalDeckVisualTokens.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun GalDeckCapabilityPill(
    icon: ImageVector,
    label: String,
    accent: Color,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(Color(0x661C2032))
            .border(0.75.dp, accent.copy(alpha = 0.28f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = label,
            color = GalDeckVisualTokens.TextPrimary.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}
