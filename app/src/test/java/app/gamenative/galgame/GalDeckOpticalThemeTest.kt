package app.gamenative.galgame

import app.gamenative.data.GameSource
import com.winlator.container.Container
import com.winlator.container.ContainerData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GalDeckOpticalThemeTest {

    @Test
    fun paletteResolver_providesDistinctValidMoodsForEveryStudioAndBenchmark() {
        for (studio in GalgameStudio.entries) {
            val mood = GalDeckPaletteResolver.resolveMoodForStudio(studio)
            assertTrue("Studio ${studio.name} badge should not be blank", mood.studioBadge.isNotBlank())
            assertEquals(1f, mood.accent.alpha, 0.01f)
            assertTrue("Ambient top glow should remain subtle", mood.ambientTop.alpha in 0.10f..0.35f)
            assertTrue("Glass fill should stay translucent", mood.glassFill.alpha in 0.60f..0.90f)
        }

        val senrenMood = GalDeckPaletteResolver.resolveMoodForAppId("STEAM_1144400")
        val atriMood = GalDeckPaletteResolver.resolveMoodForAppId("STEAM_1230140")
        assertNotNull(senrenMood)
        assertNotNull(atriMood)
        assertNotEquals("Benchmark units should carry distinct ambient accents", senrenMood?.accent, atriMood?.accent)
        assertEquals("柚子社", senrenMood?.studioBadge)
        assertEquals("Frontwing", atriMood?.studioBadge)

        assertNull(GalDeckPaletteResolver.resolveMoodForAppId("STEAM_730"))
        assertNull(GalDeckPaletteResolver.resolveMoodForAppId("GOG_1144400"))
    }

    @Test
    fun tuner_appliesEngineSpecificWinComponentsForNewStudios() {
        val base = ContainerData(
            name = "VN Test",
            wincomponents = Container.DEFAULT_WINCOMPONENTS,
            dxwrapper = "dxvk",
        )

        val steinsTuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_STEINS_GATE,
            installDirPath = null,
            containerData = base,
        )
        assertTrue(steinsTuned.wincomponents.contains("directshow=1"))
        assertTrue(steinsTuned.wincomponents.contains("xaudio=1"))
        assertTrue(steinsTuned.wincomponents.contains("vcrun2013=1"))
        assertTrue(steinsTuned.wincomponents.contains("vcrun2022=1"))

        val madosoftTuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_HAMIDASHI_CREATIVE,
            installDirPath = null,
            containerData = base,
        )
        assertTrue(madosoftTuned.wincomponents.contains("directshow=1"))
        assertTrue(madosoftTuned.wincomponents.contains("wmdecoder=1"))
        assertTrue(madosoftTuned.touchscreenMode)

        val purpleTuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_CHRONO_CLOCK,
            installDirPath = null,
            containerData = base,
        )
        assertTrue(purpleTuned.wincomponents.contains("directshow=1"))
        assertTrue(purpleTuned.wincomponents.contains("vcrun2022=1"))

        val grisaiaTuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_GRISAIA_FRUIT,
            installDirPath = null,
            containerData = base,
        )
        assertTrue(grisaiaTuned.wincomponents.contains("directshow=1"))
        assertTrue(grisaiaTuned.wincomponents.contains("vcrun2010=1"))
    }
}
