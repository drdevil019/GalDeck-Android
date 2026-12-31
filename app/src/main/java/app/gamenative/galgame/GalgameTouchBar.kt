package app.gamenative.galgame

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.container.Container
import com.winlator.xserver.Pointer
import com.winlator.xserver.XKeycode
import com.winlator.xserver.XServer

/**
 * Optical Liquid Glass Visual Novel quick-control HUD mounted over the XServer canvas
 * whenever a Galgame / Visual Novel container is active.
 *
 * Design highlights (aligned with `docs/DESIGN.md`):
 * - AGSL optical glass sheen on Android 13+ with crisp obsidian specular fallback on API 26–32.
 * - Studio-derived accent glow matching the active Galgame's mood.
 * - Spring morph expansion, tactile press scale, Ghost translucency mode for unobstructed CGs,
 *   and guaranteed Left-Ctrl release on dispose.
 */
@Composable
fun GalgameTouchBarOverlay(
    appId: String,
    container: Container,
    xServerProvider: () -> XServer?,
    visible: Boolean,
) {
    val isGalgameSession = remember(appId, container.id) {
        GalgameCatalog.isKnownGalgameContainerId(appId) ||
            container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_ENGINE).isNotEmpty()
    }
    if (!visible || !isGalgameSession) return

    val profile = remember(appId) { GalgameCatalog.findBySteamAppId(appId) }
    val mood = remember(appId, container.id) {
        if (profile != null) {
            GalDeckPaletteResolver.resolveMoodForProfile(profile)
        } else {
            val extraStudio = container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_STUDIO)
            val studio = runCatching { GalgameStudio.valueOf(extraStudio) }.getOrNull()
            if (studio != null) GalDeckPaletteResolver.resolveMoodForStudio(studio) else GalDeckPaletteResolver.defaultMood()
        }
    }

    val statusBadge = remember(appId, container.id, profile) {
        val eng = container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_ENGINE).ifEmpty {
            profile?.engine?.name.orEmpty()
        }
        val gpu = container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_GPU_TIER)
        val shortEng = runCatching { GalgameEngine.valueOf(eng).shortHudName }.getOrDefault("VN")
        val studioPrefix = profile?.studio?.shortBadge
        buildString {
            if (!studioPrefix.isNullOrEmpty() && studioPrefix != "VN") {
                append(studioPrefix)
                append("·")
            }
            append(shortEng)
            if (gpu.isNotEmpty()) {
                append("·")
                append(gpu)
            }
        }
    }

    var expanded by remember { mutableStateOf(false) }
    var skipHeld by remember { mutableStateOf(false) }
    var ghostMode by remember { mutableStateOf(false) }

    val hudAlpha by animateFloatAsState(
        targetValue = if (ghostMode) 0.44f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "galdeckHudAlpha",
    )

    // Guarantee Left-Ctrl is released if the overlay leaves composition while Skip is held.
    DisposableEffect(Unit) {
        onDispose {
            if (skipHeld) {
                xServerProvider()?.injectKeyRelease(XKeycode.KEY_CTRL_L)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp, end = 12.dp, start = 12.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f),
                )) togetherWith (fadeOut(tween(140)) + scaleOut(targetScale = 0.94f))
            },
            modifier = Modifier
                .alpha(hudAlpha)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = 420f,
                    ),
                ),
            label = "galdeckHudMorph",
        ) { isExpanded ->
            if (!isExpanded) {
                CollapsedOpticalPill(
                    skipHeld = skipHeld,
                    mood = mood,
                    onClick = { expanded = true },
                )
            } else {
                Row(
                    modifier = Modifier
                        .galDeckOpticalGlass(
                            shape = RoundedCornerShape(22.dp),
                            accentColor = mood.accent,
                            tintColor = GalDeckVisualTokens.ObsidianGlass,
                            borderWidth = 1.dp,
                            shimmerAlpha = if (ghostMode) 0.45f else 1f,
                        )
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (skipHeld) GalDeckVisualTokens.EmeraldReady else mood.accent),
                        )
                        Text(
                            text = statusBadge,
                            color = mood.accentSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }

                    GalDeckOpticalChip(
                        icon = Icons.Rounded.FastForward,
                        label = if (skipHeld) "快进中" else "快进",
                        active = skipHeld,
                        accent = mood.accent,
                        onClick = {
                            val server = xServerProvider() ?: return@GalDeckOpticalChip
                            if (skipHeld) {
                                server.injectKeyRelease(XKeycode.KEY_CTRL_L)
                                skipHeld = false
                            } else {
                                server.injectKeyPress(XKeycode.KEY_CTRL_L)
                                skipHeld = true
                            }
                        },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.PlayArrow,
                        label = "自动",
                        accent = mood.accent,
                        onClick = { tapKey(xServerProvider(), XKeycode.KEY_A) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.History,
                        label = "履历",
                        accent = mood.accent,
                        onClick = { tapPointerButton(xServerProvider(), Pointer.Button.BUTTON_SCROLL_UP) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.Menu,
                        label = "菜单",
                        accent = mood.accent,
                        onClick = { tapPointerButton(xServerProvider(), Pointer.Button.BUTTON_RIGHT) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.VisibilityOff,
                        label = "隐藏",
                        accent = mood.accent,
                        onClick = { tapKey(xServerProvider(), XKeycode.KEY_SPACE) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.Save,
                        label = "快存",
                        accent = mood.accent,
                        onClick = { tapKey(xServerProvider(), XKeycode.KEY_F5) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.Close,
                        label = "ESC",
                        accent = mood.accent,
                        onClick = { tapKey(xServerProvider(), XKeycode.KEY_ESC) },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.Opacity,
                        label = if (ghostMode) "常亮" else "柔光",
                        active = ghostMode,
                        accent = GalDeckVisualTokens.StarlightCyan,
                        onClick = { ghostMode = !ghostMode },
                    )
                    GalDeckOpticalChip(
                        icon = Icons.Rounded.ChevronRight,
                        label = "收起",
                        accent = mood.accent,
                        onClick = { expanded = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun CollapsedOpticalPill(
    skipHeld: Boolean,
    mood: GalDeckMoodPalette,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "collapsedPillScale",
    )
    val accent = if (skipHeld) GalDeckVisualTokens.EmeraldReady else mood.accent
    Row(
        modifier = Modifier
            .scale(scale)
            .galDeckOpticalGlass(
                shape = RoundedCornerShape(50),
                accentColor = accent,
                tintColor = if (skipHeld) accent.copy(alpha = 0.34f) else GalDeckVisualTokens.ObsidianGlass,
                borderWidth = 1.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 11.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (skipHeld) Icons.Rounded.FastForward else Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = if (skipHeld) Color.White else mood.accentSoft,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = if (skipHeld) "VN·快进" else "VN",
            color = GalDeckVisualTokens.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun GalDeckOpticalChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "hudChipScale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) accent.copy(alpha = 0.85f) else Color(0x8A20253A),
        animationSpec = tween(160),
        label = "hudChipBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) Color(0xCCFFFFFF) else accent.copy(alpha = 0.28f),
        animationSpec = tween(160),
        label = "hudChipBorder",
    )
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .scale(scale)
            .clip(shape)
            .background(
                if (active) {
                    Brush.horizontalGradient(
                        colors = listOf(accent.copy(alpha = 0.92f), accent.copy(alpha = 0.72f)),
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(bgColor.copy(alpha = 0.92f), Color(0x70161928)),
                    )
                },
            )
            .border(0.85.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) Color.White else GalDeckVisualTokens.TextPrimary.copy(alpha = 0.92f),
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

private fun tapKey(server: XServer?, keycode: XKeycode) {
    server ?: return
    server.injectKeyPress(keycode)
    server.injectKeyRelease(keycode)
}

private fun tapPointerButton(server: XServer?, button: Pointer.Button) {
    server ?: return
    server.injectPointerButtonPress(button)
    server.injectPointerButtonRelease(button)
}
