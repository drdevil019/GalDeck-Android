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
    }

    @Test
    fun expandedStudioCatalog_coversAllFourteenCohortsAndRegistersKeyedFixes() {
        val all = GalgameCatalog.allCuratedProfiles()
        assertEquals(127, all.size)
        assertEquals(all.size, all.mapNotNull { it.steamAppId }.toSet().size)

        // Verify every studio cohort is populated with verified titles.
        for (studio in GalgameStudio.entries) {
            assertTrue(
                "Studio ${studio.name} should have at least 3 curated Steam titles",
                GalgameCatalog.profilesByStudio(studio).size >= 3,
            )
        }

        // Spot-check signature titles & engine mappings across the newly expanded cohorts.
        assertEquals(GalgameEngine.KIRIKIRI_Z, GalgameCatalog.findBySteamAppId("976390")?.engine) // 9-nine- Ep1
        assertEquals(GalgameStudio.PALETTE, GalgameCatalog.findBySteamAppId("2737970")?.studio) // Mashiroiro HD
        assertEquals(GalgameEngine.ARTEMIS, GalgameCatalog.findBySteamAppId("1604380")?.engine) // Hamidashi Creative
        assertEquals(GalgameEngine.CATSYSTEM2, GalgameCatalog.findBySteamAppId("345610")?.engine) // Fruit of Grisaia
        assertEquals(GalgameEngine.BGI_ETHORNELL, GalgameCatalog.findBySteamAppId("658620")?.engine) // Subahibi
        assertEquals(GalgameEngine.CMVS, GalgameCatalog.findBySteamAppId("539660")?.engine) // ChronoClock
        assertEquals(GalgameEngine.YU_RIS, GalgameCatalog.findBySteamAppId("407310")?.engine) // NEKO-NIN exHeart
        assertEquals(GalgameEngine.MAGES_ENGINE, GalgameCatalog.findBySteamAppId("412830")?.engine) // STEINS;GATE
        assertEquals(GalgameEngine.UNITY_VN, GalgameCatalog.findBySteamAppId("1044620")?.engine) // Aokana
        assertEquals(GalgameStudio.TYPE_MOON, GalgameCatalog.findBySteamAppId("2396980")?.studio) // Fate/stay night RE
        assertEquals(GalgameStudio.SAGA_PLANETS, GalgameCatalog.findBySteamAppId("1277940")?.studio) // Kinkoi
        assertEquals(GalgameStudio.NEKO_WORKS, GalgameCatalog.findBySteamAppId("3655150")?.studio) // NEKOPARA After

        val keyedFixes = GalgameCatalog.buildKeyedSteamFixes().associateBy { it.gameId }
        assertEquals(all.size, keyedFixes.size)
        for (p in all) {
            assertTrue("Missing keyed GameFix for ${p.steamAppId}", keyedFixes.containsKey(p.steamAppId))
        }
    }

    @Test
    fun detector_identifiesAllMajorVnEngineSignaturesAndIgnoresNonVn() {
        val dirs = mutableListOf<File>()
        fun mkDir(prefix: String): File = createTempDirectory(prefix = prefix).toFile().also { dirs.add(it) }

        val krkrzDir = mkDir("galdeck-krkrz")
        val siglusDir = mkDir("galdeck-siglus")
        val lucaDir = mkDir("galdeck-luca")
        val realLiveDir = mkDir("galdeck-reallive")
        val artemisDir = mkDir("galdeck-artemis")
        val catSysDir = mkDir("galdeck-cs2")
        val bgiDir = mkDir("galdeck-bgi")
        val cmvsDir = mkDir("galdeck-cmvs")
        val yurisDir = mkDir("galdeck-yuris")
        val magesDir = mkDir("galdeck-mages")
        val renpyDir = mkDir("galdeck-renpy")
        val nonVnDir = mkDir("galdeck-other")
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
            File(catSysDir, "scene.int").writeText("KIF")
            File(bgiDir, "BGI.exe").writeText("MZ")
            File(cmvsDir, "data").apply { mkdirs() }.let { File(it, "pack.cpz").writeText("CPZ") }
            File(yurisDir, "pac.ypf").writeText("YPF")
            File(magesDir, "c0data.mpk").writeText("MPK")
            File(renpyDir, "game").apply { mkdirs() }.let { File(it, "archive.rpa").writeText("RPA-3.0") }
            File(nonVnDir, "readme.txt").writeText("hello")

            assertEquals(GalgameEngine.KIRIKIRI_Z, GalgameEngineDetector.detectFromInstallDir(krkrzDir.absolutePath))
            assertEquals(GalgameEngine.SIGLUS, GalgameEngineDetector.detectFromInstallDir(siglusDir.absolutePath))
            assertEquals(GalgameEngine.LUCA_SYSTEM, GalgameEngineDetector.detectFromInstallDir(lucaDir.absolutePath))
            assertEquals(GalgameEngine.REALLIVE, GalgameEngineDetector.detectFromInstallDir(realLiveDir.absolutePath))
            assertEquals(GalgameEngine.ARTEMIS, GalgameEngineDetector.detectFromInstallDir(artemisDir.absolutePath))
            assertEquals(GalgameEngine.CATSYSTEM2, GalgameEngineDetector.detectFromInstallDir(catSysDir.absolutePath))
            assertEquals(GalgameEngine.BGI_ETHORNELL, GalgameEngineDetector.detectFromInstallDir(bgiDir.absolutePath))
            assertEquals(GalgameEngine.CMVS, GalgameEngineDetector.detectFromInstallDir(cmvsDir.absolutePath))
            assertEquals(GalgameEngine.YU_RIS, GalgameEngineDetector.detectFromInstallDir(yurisDir.absolutePath))
            assertEquals(GalgameEngine.MAGES_ENGINE, GalgameEngineDetector.detectFromInstallDir(magesDir.absolutePath))
            assertEquals(GalgameEngine.RENPY, GalgameEngineDetector.detectFromInstallDir(renpyDir.absolutePath))
            assertNull(GalgameEngineDetector.detectFromInstallDir(nonVnDir.absolutePath))

            val autoLuca = GalgameCatalog.resolveProfile(GameSource.CUSTOM_GAME, "custom-anemoi", lucaDir.absolutePath)
            assertNotNull(autoLuca)
            assertEquals(GalgameEngine.LUCA_SYSTEM, autoLuca?.engine)
            assertEquals(GalgameStudio.KEY_VISUAL_ARTS, autoLuca?.studio)

            val autoCmvs = GalgameCatalog.resolveProfile(GameSource.CUSTOM_GAME, "custom-amatsutsumi", cmvsDir.absolutePath)
            assertEquals(GalgameEngine.CMVS, autoCmvs?.engine)
            assertEquals(GalgameStudio.PURPLE_SOFTWARE, autoCmvs?.studio)

            val autoMages = GalgameCatalog.resolveProfile(GameSource.CUSTOM_GAME, "custom-sciadv", magesDir.absolutePath)
            assertEquals(GalgameEngine.MAGES_ENGINE, autoMages?.engine)
            assertEquals(GalgameStudio.MAGES_SCIADV, autoMages?.studio)
        } finally {
            dirs.forEach { it.deleteRecursively() }
        }
    }
}
