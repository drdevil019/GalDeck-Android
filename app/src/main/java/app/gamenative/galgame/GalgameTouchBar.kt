package app.gamenative.galgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.container.Container
import com.winlator.xserver.Pointer
import com.winlator.xserver.XKeycode
import com.winlator.xserver.XServer

/**
 * Compact, collapsible Visual Novel quick-control HUD mounted over the XServer canvas
 * whenever a Galgame / Visual Novel container is active.
 *
 * Provides one-tap access to standard VN controls (Skip Ctrl hold, Auto-Read, Backlog wheel,
 * Right-Click menu/hide dialogue, Space, Esc) without obstructing CG artwork.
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

    val statusBadge = remember(appId, container.id) {
        val eng = container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_ENGINE).ifEmpty {
            GalgameCatalog.findBySteamAppId(appId)?.engine?.name.orEmpty()
        }
        val gpu = container.getExtra(GalgameContainerTuner.EXTRA_GALDECK_GPU_TIER)
        val shortEng = when (eng) {
            GalgameEngine.KIRIKIRI_Z.name -> "KrkrZ"
            GalgameEngine.KIRIKIRI_2.name -> "Krkr2"
            GalgameEngine.ARTEMIS.name -> "Artemis"
            GalgameEngine.SIGLUS.name -> "Siglus"
            GalgameEngine.RENPY.name -> "Ren'Py"
            else -> "VN"
        }
        if (gpu.isNotEmpty()) "$shortEng·$gpu" else shortEng
    }

    var expanded by remember { mutableStateOf(false) }
    var skipHeld by remember { mutableStateOf(false) }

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
            .padding(top = 12.dp, end = 12.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        if (!expanded) {
            GalDeckChip(
                label = if (skipHeld) "VN·快进" else "VN",
                active = skipHeld,
                onClick = { expanded = true },
            )
        } else {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xB8141422))
                    .border(1.dp, Color(0x55FF8FB1), RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = statusBadge,
                    color = Color(0xFFFFB6C1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                GalDeckChip(
                    label = if (skipHeld) "快进中" else "快进",
                    active = skipHeld,
                    onClick = {
                        val server = xServerProvider() ?: return@GalDeckChip
                        if (skipHeld) {
                            server.injectKeyRelease(XKeycode.KEY_CTRL_L)
                            skipHeld = false
                        } else {
                            server.injectKeyPress(XKeycode.KEY_CTRL_L)
                            skipHeld = true
                        }
                    },
                )
                GalDeckChip(
                    label = "自动",
                    onClick = { tapKey(xServerProvider(), XKeycode.KEY_A) },
                )
                GalDeckChip(
                    label = "履历",
                    onClick = { tapPointerButton(xServerProvider(), Pointer.Button.BUTTON_SCROLL_UP) },
                )
                GalDeckChip(
                    label = "右键/菜单",
                    onClick = { tapPointerButton(xServerProvider(), Pointer.Button.BUTTON_RIGHT) },
                )
                GalDeckChip(
                    label = "隐藏",
                    onClick = { tapKey(xServerProvider(), XKeycode.KEY_SPACE) },
                )
                GalDeckChip(
                    label = "ESC",
                    onClick = { tapKey(xServerProvider(), XKeycode.KEY_ESC) },
                )
                GalDeckChip(
                    label = "收起",
                    onClick = { expanded = false },
                )
            }
        }
    }
}

@Composable
private fun GalDeckChip(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val bgColor = if (active) Color(0xD9E94560) else Color(0x99252538)
    val borderColor = if (active) Color(0xFFFFB6C1) else Color(0x44FFFFFF)
    Text(
        text = label,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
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
