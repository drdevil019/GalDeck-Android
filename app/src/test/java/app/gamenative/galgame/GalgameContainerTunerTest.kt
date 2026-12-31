package app.gamenative.galgame

import app.gamenative.data.GameSource
import app.gamenative.data.TouchGestureConfig
import app.gamenative.gamefixes.STEAM_Fix_1144400
import app.gamenative.gamefixes.STEAM_Fix_1230140
import com.winlator.box86_64.Box86_64Preset
import com.winlator.container.Container
import com.winlator.container.ContainerData
import com.winlator.core.envvars.EnvVars
import com.winlator.fexcore.FEXCorePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GalgameContainerTunerTest {

    @Test
    fun applyDefaultsIfGalgame_tunesSenrenBankaAndPreservesUserEnvOverrides() {
        val base = ContainerData(
            name = "Senren*Banka",
            screenSize = "1920x1080",
            envVars = "DXVK_HUD=fps",
            language = "english",
            touchscreenMode = false,
            wow64Mode = false,
        )

        val tuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_SENREN_BANKA,
            installDirPath = null,
            containerData = base,
        )

        assertEquals("1280x720", tuned.screenSize)
        assertEquals("schinese", tuned.language)
        assertTrue(tuned.wow64Mode)
        assertTrue(tuned.touchscreenMode)
        assertEquals(Container.STEAM_TYPE_HEADLESS, tuned.steamType)
        assertEquals(Box86_64Preset.COMPATIBILITY, tuned.box64Preset)
        assertEquals(FEXCorePreset.INTERMEDIATE, tuned.fexcorePreset)

        val parsedEnv = EnvVars(tuned.envVars)
        assertEquals("fps", parsedEnv.get("DXVK_HUD"))
        assertEquals("2", parsedEnv.get("BOX64_DYNAREC_SAFEFLAGS"))
        assertEquals("1", parsedEnv.get("BOX64_DYNAREC_STRONGMEM"))

        val gestures = TouchGestureConfig.fromJson(tuned.gestureConfig)
        assertTrue(gestures.tapEnabled)
        assertEquals(TouchGestureConfig.ACTION_LEFT_CLICK, gestures.tapAction)
        assertTrue(gestures.twoFingerTapEnabled)
        assertEquals(TouchGestureConfig.ACTION_RIGHT_CLICK, gestures.twoFingerTapAction)
        assertTrue(gestures.longPressEnabled)
        assertEquals(TouchGestureConfig.ACTION_RIGHT_CLICK, gestures.longPressAction)
    }

    @Test
    fun applyDefaultsIfGalgame_appliesHuaweiMaleoon910SafeDxvkAndStrictShaderMath() {
        val maleoon910 = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Maleoon 910",
            manufacturer = "HUAWEI",
        )
        val base = ContainerData(
            name = "ATRI",
            screenSize = "1920x1080",
            dxwrapper = "dxvk",
            dxwrapperConfig = "version=3.2.1-gn2-1",
            strictShaderMath = false,
        )

        val tuned = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = GalgameCatalog.STEAM_APP_ID_ATRI,
            installDirPath = null,
            containerData = base,
            gpuProfile = maleoon910,
        )

        assertTrue(tuned.dxwrapperConfig.contains("version=async-1.10.3"))
        assertTrue(tuned.dxwrapperConfig.contains("asyncCache=0"))
        assertTrue(tuned.strictShaderMath)
        assertTrue(tuned.csmt)
        assertEquals("fbo", tuned.offScreenRenderingMode)
        val env = EnvVars(tuned.envVars)
        assertEquals("zh_CN.UTF-8", env.get("LANG"))
        assertEquals("zh_CN.utf8", env.get("LC_ALL"))
        assertEquals("0", env.get("DXVK_STATE_CACHE"))
    }

    @Test
    fun applyDefaultsIfGalgame_leavesNonGalgameUntouched() {
        val base = ContainerData(
            name = "Some 3D Game",
            screenSize = "1920x1080",
            touchscreenMode = false,
        )
        val result = GalgameContainerTuner.applyDefaultsIfGalgame(
            gameSource = GameSource.STEAM,
            gameId = "730",
            installDirPath = null,
            containerData = base,
        )
        assertEquals("1920x1080", result.screenSize)
        assertFalse(result.touchscreenMode)
    }

    @Test
    fun curatedSteamFixes_haveExpectedKeys() {
        assertEquals(GameSource.STEAM, STEAM_Fix_1144400.gameSource)
        assertEquals("1144400", STEAM_Fix_1144400.gameId)
        assertEquals(GameSource.STEAM, STEAM_Fix_1230140.gameSource)
        assertEquals("1230140", STEAM_Fix_1230140.gameId)
    }
}
