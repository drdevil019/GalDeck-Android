package app.gamenative.galgame

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GalgameHardwareAdvisorTest {

    @Test
    fun classify_mate80ProMax_maleoon935_avoidsDxvk3() {
        val profile = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Maleoon 935",
            manufacturer = "HUAWEI",
            model = "SGT-AL10",
            hardware = "kirin9030",
        )
        assertEquals(GalgameGpuTier.HUAWEI_MALEOON_935, profile.tier)
        assertEquals("1.11.1-sarek", profile.recommendedDxvkVersion)
        assertEquals("0", profile.asyncCache)
        assertEquals("0", profile.extraEnvVars["DXVK_STATE_CACHE"])
        assertTrue(GalgameHardwareAdvisor.isNonAdrenoUnsafeForDxvk3(profile.tier))
    }

    @Test
    fun classify_matePadPro2025_maleoon920_usesSafeSarek() {
        val profile = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Maleoon 920",
            manufacturer = "HUAWEI",
            model = "WGR-W09",
            hardware = "kirint92",
        )
        assertEquals(GalgameGpuTier.HUAWEI_MALEOON_920, profile.tier)
        assertEquals("1.11.1-sarek", profile.recommendedDxvkVersion)
        assertEquals("0", profile.asyncCache)
    }

    @Test
    fun classify_kirin9000s_maleoon910_locksLegacyDxvk1103() {
        val profile = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Maleoon 910",
            manufacturer = "HUAWEI",
            model = "ALN-AL00",
            hardware = "kirin9000s",
        )
        assertEquals(GalgameGpuTier.HUAWEI_MALEOON_910, profile.tier)
        assertEquals("async-1.10.3", profile.recommendedDxvkVersion)
        assertFalse(profile.tier.supportsDxvkModern)
        assertEquals("0", profile.asyncCache)
    }

    @Test
    fun classify_kirin990_maliG76_usesKirinMaliLegacyPreset() {
        val profile = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Mali-G76",
            manufacturer = "HUAWEI",
            model = "ELS-AN00",
            hardware = "kirin990",
        )
        assertEquals(GalgameGpuTier.KIRIN_MALI, profile.tier)
        assertEquals("async-1.10.3", profile.recommendedDxvkVersion)
        assertEquals("0", profile.asyncCache)
    }

    @Test
    fun classify_adreno_keepsModernAnd6xxSplit() {
        val adreno8 = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Adreno (TM) 750",
            manufacturer = "Qualcomm",
            isAdreno6xx = false,
        )
        val adreno6 = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Adreno (TM) 660",
            manufacturer = "Qualcomm",
            isAdreno6xx = true,
        )
        assertEquals(GalgameGpuTier.ADRENO, adreno8.tier)
        assertEquals("2.4.1-gplasync", adreno8.recommendedDxvkVersion)
        assertEquals("1.11.1-sarek", adreno6.recommendedDxvkVersion)
        assertFalse(GalgameHardwareAdvisor.isNonAdrenoUnsafeForDxvk3(adreno8.tier))
    }

    @Test
    fun buildSafeDxvkConfig_pinsVersionAndPreservesOtherKeys() {
        val maleoon910 = GalgameHardwareAdvisor.classifyFromMetadata(
            renderer = "Maleoon 910",
            manufacturer = "HUAWEI",
        )
        val cfg = GalgameHardwareAdvisor.buildSafeDxvkConfig(maleoon910, "framerate=60,version=3.2.1-gn2-1")
        assertTrue(cfg.contains("version=async-1.10.3"))
        assertTrue(cfg.contains("async=1"))
        assertTrue(cfg.contains("asyncCache=0"))
        assertTrue(cfg.contains("framerate=60"))
    }
}
