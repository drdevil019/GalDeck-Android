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
        assertEquals(GalgameStudio.YUZUSOFT, profile.studio)
        assertEquals(VerificationTier.BASELINE_UNIT, profile.verificationTier)
        assertEquals(GalgameEngine.KIRIKIRI_Z, profile.engine)
        assertEquals("1280x720", profile.screenSize)
        assertEquals("zh_CN.utf8", profile.preferredLocale)
        assertEquals("schinese", profile.preferredSteamLanguage)
        assertTrue(profile.enableTouchscreenMode)
        assertTrue(profile.enableGstreamerWorkaround)
        assertEquals("2", profile.extraEnvVars["BOX64_DYNAREC_SAFEFLAGS"])
        assertEquals("1", profile.extraEnvVars["BOX64_DYNAREC_STRONGMEM"])
        assertEquals("1", profile.extraEnvVars["PROTON_MEDIA_USE_GST"])
    }

    @Test
    fun validationUnit_atri_isResolvedWithExpectedKrkrZProfile() {
        val profile = GalgameCatalog.findBySteamAppId("1230140")
        assertNotNull(profile)
        requireNotNull(profile)
        assertEquals(GalgameCatalog.STEAM_APP_ID_ATRI, profile.steamAppId)
        assertEquals(GalgameStudio.FRONTWING_MAKURA, profile.studio)
        assertEquals(VerificationTier.FEASIBILITY_VALIDATION, profile.verificationTier)
        assertEquals(GalgameEngine.KIRIKIRI_Z, profile.engine)
        assertEquals("1280x720", profile.screenSize)
        assertTrue(profile.enableTouchscreenMode)
        assertTrue(profile.enableGstreamerWorkaround)
    }

    @Test
    fun yuzusoftCatalog_coversAllSixSteamReleasesWithKrkrZ() {
        val expectedIds = setOf(
            GalgameCatalog.STEAM_APP_ID_SABBAT_OF_THE_WITCH, // 888790
            GalgameCatalog.STEAM_APP_ID_SENREN_BANKA, // 1144400
            GalgameCatalog.STEAM_APP_ID_RIDDLE_JOKER, // 1277930
            GalgameCatalog.STEAM_APP_ID_DRACU_RIOT, // 1340140
            GalgameCatalog.STEAM_APP_ID_PARQUET, // 1662840
            GalgameCatalog.STEAM_APP_ID_CAFE_STELLA, // 1829980
        )
        val yuzuProfiles = GalgameCatalog.profilesByStudio(GalgameStudio.YUZUSOFT)
        assertEquals(expectedIds, yuzuProfiles.mapNotNull { it.steamAppId }.toSet())
        for (p in yuzuProfiles) {
            assertEquals("Yuzusoft title ${p.title} should map to KIRIKIRI_Z", GalgameEngine.KIRIKIRI_Z, p.engine)
            assertEquals("1", p.engine.requiredWinComponents["directshow"])
            assertEquals("1", p.engine.requiredWinComponents["wmdecoder"])
            assertEquals("1", p.extraEnvVars["PROTON_MEDIA_USE_GST"])
        }
    }

    @Test
    fun keyCatalog_coversAllNineteenSteamReleasesAcrossSiglusLucaAndRealLive() {
        val expectedIds = setOf(
            GalgameCatalog.STEAM_APP_ID_PLANETARIAN_ORIGINAL, // 316720
            GalgameCatalog.STEAM_APP_ID_CLANNAD, // 324160
            GalgameCatalog.STEAM_APP_ID_CLANNAD_SIDE_STORIES, // 420100
            GalgameCatalog.STEAM_APP_ID_HARMONIA, // 421660
            GalgameCatalog.STEAM_APP_ID_TOMOYO_AFTER, // 462990
            GalgameCatalog.STEAM_APP_ID_PLANETARIAN_HD, // 623080
            GalgameCatalog.STEAM_APP_ID_LITTLE_BUSTERS, // 635940
            GalgameCatalog.STEAM_APP_ID_SUMMER_POCKETS, // 897220
            GalgameCatalog.STEAM_APP_ID_REWRITE_PLUS, // 1680000
            GalgameCatalog.STEAM_APP_ID_LOOPERS, // 1811500
            GalgameCatalog.STEAM_APP_ID_REWRITE_HARVEST_FESTA, // 1856600
            GalgameCatalog.STEAM_APP_ID_STELLA_OF_THE_END, // 2510770
            GalgameCatalog.STEAM_APP_ID_HARMONIA_FULL_HD, // 2699690
            GalgameCatalog.STEAM_APP_ID_KANON, // 2850310
            GalgameCatalog.STEAM_APP_ID_AIR, // 2983250
            GalgameCatalog.STEAM_APP_ID_LUNARIA, // 2983260
            GalgameCatalog.STEAM_APP_ID_PLANETARIAN_SNOW_GLOBE, // 2983350
            GalgameCatalog.STEAM_APP_ID_SUMMER_POCKETS_RB, // 3418570
            GalgameCatalog.STEAM_APP_ID_KOUSAI_TOSHI, // 4838120
        )
        val keyProfiles = GalgameCatalog.profilesByStudio(GalgameStudio.KEY_VISUAL_ARTS)
        assertEquals(expectedIds, keyProfiles.mapNotNull { it.steamAppId }.toSet())

        assertEquals(GalgameEngine.SIGLUS, GalgameCatalog.findBySteamAppId("324160")?.engine)
        assertEquals(GalgameEngine.SIGLUS, GalgameCatalog.findBySteamAppId("897220")?.engine)
        assertEquals(GalgameEngine.LUCA_SYSTEM, GalgameCatalog.findBySteamAppId("3418570")?.engine)
        assertEquals(GalgameEngine.LUCA_SYSTEM, GalgameCatalog.findBySteamAppId("2850310")?.engine)
        assertEquals(GalgameEngine.LUCA_SYSTEM, GalgameCatalog.findBySteamAppId("2983250")?.engine)
        assertEquals(GalgameEngine.REALLIVE, GalgameCatalog.findBySteamAppId("316720")?.engine)

        val keyedFixes = GalgameCatalog.buildKeyedSteamFixes().associateBy { it.gameId }
        for (id in expectedIds) {
            assertTrue("Expected GameFixesRegistry entry for Key AppID $id", keyedFixes.containsKey(id))
        }
    }

    @Test
    fun detector_identifiesKrkrZ_Siglus_LucaSystem_RealLive_Artemis_RenPy_andIgnoresNonVn() {
        val krkrzDir = createTempDirectory(prefix = "galdeck-krkrz").toFile()
        val siglusDir = createTempDirectory(prefix = "galdeck-siglus").toFile()
        val lucaDir = createTempDirectory(prefix = "galdeck-luca").toFile()
        val realLiveDir = createTempDirectory(prefix = "galdeck-reallive").toFile()
        val artemisDir = createTempDirectory(prefix = "galdeck-artemis").toFile()
        val renpyDir = createTempDirectory(prefix = "galdeck-renpy").toFile()
        val nonVnDir = createTempDirectory(prefix = "galdeck-other").toFile()
        try {
            File(krkrzDir, "data.xp3").writeText("XP3")
            File(krkrzDir, "plugin").apply { mkdirs() }.let { File(it, "PSBFile.dll").writeText("MZ") }

            File(siglusDir, "SiglusEngine.exe").writeText("MZ")
            File(siglusDir, "Scene.pck").writeText("PCK")

            File(lucaDir, "files").apply { mkdirs() }.let {
                File(it, "SCRIPT.PAK").writeText("PAK")
                File(it, "SYSTEM.PAK").writeText("PAK")
            }

            File(realLiveDir, "RealLive.exe").writeText("MZ")
            File(realLiveDir, "SEEN.TXT").writeText("SEEN")

            File(artemisDir, "root.pfs").writeText("pf8")
            File(renpyDir, "game").apply { mkdirs() }.let { File(it, "archive.rpa").writeText("RPA-3.0") }
            File(nonVnDir, "readme.txt").writeText("hello")

            assertEquals(GalgameEngine.KIRIKIRI_Z, GalgameEngineDetector.detectFromInstallDir(krkrzDir.absolutePath))
            assertEquals(GalgameEngine.SIGLUS, GalgameEngineDetector.detectFromInstallDir(siglusDir.absolutePath))
            assertEquals(GalgameEngine.LUCA_SYSTEM, GalgameEngineDetector.detectFromInstallDir(lucaDir.absolutePath))
            assertEquals(GalgameEngine.REALLIVE, GalgameEngineDetector.detectFromInstallDir(realLiveDir.absolutePath))
            assertEquals(GalgameEngine.ARTEMIS, GalgameEngineDetector.detectFromInstallDir(artemisDir.absolutePath))
            assertEquals(GalgameEngine.RENPY, GalgameEngineDetector.detectFromInstallDir(renpyDir.absolutePath))
            assertNull(GalgameEngineDetector.detectFromInstallDir(nonVnDir.absolutePath))

            // Verify unknown custom Key LucaSystem title auto-infers Key studio & LucaSystem engine.
            val autoLuca = GalgameCatalog.resolveProfile(GameSource.CUSTOM_GAME, "custom-anemoi", lucaDir.absolutePath)
            assertNotNull(autoLuca)
            assertEquals(GalgameEngine.LUCA_SYSTEM, autoLuca?.engine)
            assertEquals(GalgameStudio.KEY_VISUAL_ARTS, autoLuca?.studio)
        } finally {
            listOf(krkrzDir, siglusDir, lucaDir, realLiveDir, artemisDir, renpyDir, nonVnDir).forEach {
                it.deleteRecursively()
            }
        }
    }
}
