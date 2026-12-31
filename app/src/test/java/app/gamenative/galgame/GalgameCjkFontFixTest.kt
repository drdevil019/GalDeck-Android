package app.gamenative.galgame

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.winlator.container.Container
import com.winlator.core.WineRegistryEditor
import io.mockk.mockk
import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GalgameCjkFontFixTest {

    @Test
    fun apply_stagesCjkFontAndWritesWineRegistryWithoutClobberingUserOverrides() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val container = mockk<Container>(relaxed = true)
        val fakeFontDir = createTempDirectory(prefix = "galdeck-sysfonts").toFile()
        val fakePrefix = createTempDirectory(prefix = "galdeck-wineprefix").toFile()

        try {
            File(fakeFontDir, "NotoSansCJK-Regular.ttc").writeBytes(byteArrayOf(0, 1, 2, 3, 4, 5))
            val systemReg = File(fakePrefix, "system.reg")
            systemReg.writeText(
                """
                WINE REGISTRY Version 2
                ;; All keys relative to \\Machine

                [Software\\Microsoft\\Windows NT\\CurrentVersion\\FontSubstitutes] 1700000000
                "SimSun"="CustomUserSongti"

                """.trimIndent(),
            )

            val fix = GalgameCjkFontFix(
                systemFontDirs = listOf(fakeFontDir),
                winePrefixResolver = { _, _ -> listOf(fakePrefix) },
            )

            val ok = fix.apply(
                context = context,
                gameId = GalgameCatalog.STEAM_APP_ID_SENREN_BANKA,
                installPath = fakePrefix.absolutePath,
                installPathWindows = "A:\\",
                container = container,
            )
            assertTrue(ok)

            val stagedFont = File(fakePrefix, "drive_c/windows/Fonts/NotoSansCJK-Regular.ttc")
            assertTrue("Expected staged CJK font in Wine Fonts directory", stagedFont.exists())

            WineRegistryEditor(systemReg).use { editor ->
                assertEquals(
                    "NotoSansCJK-Regular.ttc",
                    editor.getStringValue(GalgameCjkFontFix.KEY_NT_FONTS, "Noto Sans CJK SC (TrueType)", null),
                )
                assertEquals(
                    "Noto Sans CJK SC",
                    editor.getStringValue(GalgameCjkFontFix.KEY_FONT_SUBSTITUTES, "MS Gothic", null),
                )
                assertEquals(
                    "Noto Sans CJK SC",
                    editor.getStringValue(GalgameCjkFontFix.KEY_FONT_SUBSTITUTES, "Microsoft YaHei", null),
                )
                // Existing user override must be preserved.
                assertEquals(
                    "CustomUserSongti",
                    editor.getStringValue(GalgameCjkFontFix.KEY_FONT_SUBSTITUTES, "SimSun", null),
                )
                assertEquals(
                    "NotoSansCJK-Regular.ttc,Noto Sans CJK SC",
                    editor.getStringValue(GalgameCjkFontFix.KEY_FONT_SYSTEM_LINK, "Tahoma", null),
                )
            }
        } finally {
            fakeFontDir.deleteRecursively()
            fakePrefix.deleteRecursively()
        }
    }
}
