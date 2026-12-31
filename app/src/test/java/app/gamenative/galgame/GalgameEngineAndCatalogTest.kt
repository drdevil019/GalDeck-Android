package app.gamenative.galgame

import app.gamenative.data.GameSource
import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GalgameEngineAndCatalogTest {

    @Test
    fun baselineUnit_senrenBanka_isResolvedWithExpectedKrkrZProfile() {
        val profile = GalgameCatalog.findBySteamAppId("STEAM_1144400")
        assertNotNull(profile)
        requireNotNull(profile)
        assertEquals(GalgameCatalog.STEAM_APP_ID_SENREN_BANKA, profile.steamAppId)
        assertEquals(VerificationTier.BASELINE_UNIT, profile.verificationTier)
        assertEquals(GalgameEngine.KIRIKIRI_Z, profile.engine)
        assertEquals("1280x720", profile.screenSize)
        assertEquals("zh_CN.utf8", profile.preferredLocale)
        assertEquals("schinese", profile.preferredSteamLanguage)
        assertTrue(profile.enableTouchscreenMode)
        assertTrue(profile.enableGstreamerWorkaround)
        assertEquals("2", profile.extraEnvVars["BOX64_DYNAREC_SAFEFLAGS"])
        assertEquals("1", profile.extraEnvVars["BOX64_DYNAREC_STRONGMEM"])
    }

    @Test
    fun validationUnit_atri_isResolvedWithExpectedKrkrZProfile() {
        val profile = GalgameCatalog.findBySteamAppId("1230140")
        assertNotNull(profile)
        requireNotNull(profile)
        assertEquals(GalgameCatalog.STEAM_APP_ID_ATRI, profile.steamAppId)
        assertEquals(VerificationTier.FEASIBILITY_VALIDATION, profile.verificationTier)
        assertEquals(GalgameEngine.KIRIKIRI_Z, profile.engine)
        assertEquals("1280x720", profile.screenSize)
        assertTrue(profile.enableTouchscreenMode)
        assertTrue(profile.enableGstreamerWorkaround)
    }

    @Test
    fun detector_identifiesKrkrZ_fromXp3AndPsbPlugin() {
        val dir = createTempDirectory(prefix = "galdeck-krkrz").toFile()
        try {
            File(dir, "data.xp3").writeText("XP3")
            val pluginDir = File(dir, "plugin").apply { mkdirs() }
            File(pluginDir, "PSBFile.dll").writeText("MZ")
            assertEquals(GalgameEngine.KIRIKIRI_Z, GalgameEngineDetector.detectFromInstallDir(dir.absolutePath))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun detector_identifiesArtemis_Siglus_RenPy_andIgnoresNonVn() {
        val artemisDir = createTempDirectory(prefix = "galdeck-artemis").toFile()
        val siglusDir = createTempDirectory(prefix = "galdeck-siglus").toFile()
        val renpyDir = createTempDirectory(prefix = "galdeck-renpy").toFile()
        val nonVnDir = createTempDirectory(prefix = "galdeck-other").toFile()
        try {
            File(artemisDir, "root.pfs").writeText("pf8")
            File(siglusDir, "SiglusEngine.exe").writeText("MZ")
            File(renpyDir, "game").apply { mkdirs() }.let { File(it, "archive.rpa").writeText("RPA-3.0") }
            File(nonVnDir, "readme.txt").writeText("hello")

            assertEquals(GalgameEngine.ARTEMIS, GalgameEngineDetector.detectFromInstallDir(artemisDir.absolutePath))
            assertEquals(GalgameEngine.SIGLUS, GalgameEngineDetector.detectFromInstallDir(siglusDir.absolutePath))
            assertEquals(GalgameEngine.RENPY, GalgameEngineDetector.detectFromInstallDir(renpyDir.absolutePath))
            assertNull(GalgameEngineDetector.detectFromInstallDir(nonVnDir.absolutePath))

            val autoProfile = GalgameCatalog.resolveProfile(GameSource.STEAM, "9999999", artemisDir.absolutePath)
            assertNotNull(autoProfile)
            assertEquals(GalgameEngine.ARTEMIS, autoProfile?.engine)
        } finally {
            artemisDir.deleteRecursively()
            siglusDir.deleteRecursively()
            renpyDir.deleteRecursively()
            nonVnDir.deleteRecursively()
        }
    }
}
