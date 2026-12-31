package app.gamenative.galgame

import android.content.Context
import android.os.Build
import com.winlator.core.GPUInformation
import com.winlator.core.KeyValueSet

/**
 * Host GPU classification derived from empirical Huawei Kirin / Maleoon / Mali & Adreno
 * Wine/DXVK compatibility findings.
 */
enum class GalgameGpuTier(
    val shortLabel: String,
    val recommendedDxvkVersion: String,
    val asyncCache: String,
    val supportsDxvkModern: Boolean,
    val driverHint: String,
) {
    /** Kirin 9030 Pro (Mate 80 Pro Max) — Vulkan 1.3+, lacks upstream DXVK 2.7+/3.x extensions on Venus/system driver. */
    HUAWEI_MALEOON_935(
        shortLabel = "Maleoon935",
        recommendedDxvkVersion = "1.11.1-sarek",
        asyncCache = "0",
        supportsDxvkModern = true,
        driverHint = "Huawei Maleoon 935: use System/Wrapper + DXVK 1.11.1-sarek (or async-1.10.3 / WineD3D); avoid upstream DXVK 2.7+/3.x.",
    ),

    /** Kirin 9020 / T92 / T92A (MatePad Pro 2025 / Mate 70) — Vulkan 1.3.309, lacks DXVK 2.7+/3.x extensions. */
    HUAWEI_MALEOON_920(
        shortLabel = "Maleoon920",
        recommendedDxvkVersion = "1.11.1-sarek",
        asyncCache = "0",
        supportsDxvkModern = true,
        driverHint = "Huawei Maleoon 920: use System/Wrapper + DXVK 1.11.1-sarek (or async-1.10.3 / WineD3D); avoid upstream DXVK 2.7+/3.x.",
    ),

    /** Kirin 9000S / 9010 — Vulkan 1.2 without robustness2; strictly requires DXVK 1.10.3 legacy or WineD3D. */
    HUAWEI_MALEOON_910(
        shortLabel = "Maleoon910",
        recommendedDxvkVersion = "async-1.10.3",
        asyncCache = "0",
        supportsDxvkModern = false,
        driverHint = "Huawei Maleoon 910 (no robustness2): lock DXVK to async-1.10.3 or WineD3D; never use DXVK 2.6+.",
    ),

    /** Kirin 980 / 990 / 9000 (Mali-G76 / G78) — no Turnip/BCn hardware; use DXVK 1.10.3 / Sarek or PanVK. */
    KIRIN_MALI(
        shortLabel = "KirinMali",
        recommendedDxvkVersion = "async-1.10.3",
        asyncCache = "0",
        supportsDxvkModern = false,
        driverHint = "Huawei Kirin Mali: use async-1.10.3 / 1.11.1-sarek or install Kirin PanVK / MaliBridge.",
    ),

    /** Other ARM Mali / Immortalis / Xclipse / PowerVR GPUs — avoid Turnip & DXVK 3.x regressions. */
    GENERIC_NON_ADRENO(
        shortLabel = "NonAdreno",
        recommendedDxvkVersion = "1.11.1-sarek",
        asyncCache = "0",
        supportsDxvkModern = false,
        driverHint = "Non-Adreno GPU: use 1.11.1-sarek (or async-1.10.3 / WineD3D) for stable 2D Visual Novel rendering.",
    ),

    /** Qualcomm Snapdragon Adreno (Turnip / System Vulkan). */
    ADRENO(
        shortLabel = "Adreno",
        recommendedDxvkVersion = "2.4.1-gplasync",
        asyncCache = "1",
        supportsDxvkModern = true,
        driverHint = "Qualcomm Adreno: Turnip/Wrapper + DXVK 2.4.1-gplasync (or 1.11.1-sarek on Adreno 6xx).",
    ),
}

data class GalgameGpuProfile(
    val tier: GalgameGpuTier,
    val rendererRaw: String,
    val recommendedDxvkVersion: String,
    val asyncCache: String,
    val extraEnvVars: Map<String, String> = emptyMap(),
)

/**
 * Detects Huawei Maleoon / Kirin Mali / generic Mali vs Adreno GPUs and provides safe
 * DXVK / WineD3D defaults for Visual Novels so Huawei devices never hit DXVK 3.x or
 * missing-extension black screens.
 */
object GalgameHardwareAdvisor {
    fun classify(context: Context): GalgameGpuProfile {
        val renderer = runCatching { GPUInformation.getRenderer(context).orEmpty() }.getOrDefault("")
        val isAdreno6xx = runCatching { GPUInformation.isAdreno6xx(context) }.getOrDefault(false)
        return classifyFromMetadata(
            renderer = renderer,
            manufacturer = Build.MANUFACTURER.orEmpty(),
            model = Build.MODEL.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            isAdreno6xx = isAdreno6xx,
        )
    }

    internal fun classifyFromMetadata(
        renderer: String,
        manufacturer: String = "",
        model: String = "",
        hardware: String = "",
        isAdreno6xx: Boolean = false,
    ): GalgameGpuProfile {
        val r = renderer.lowercase()
        val mfg = manufacturer.lowercase()
        val mdl = model.lowercase()
        val hw = hardware.lowercase()
        val isHuaweiFamily = mfg.contains("huawei") || mfg.contains("honor") || hw.contains("kirin") || hw.contains("hi36") || hw.contains("hi62")

        val tier = when {
            r.contains("maleoon 935") || r.contains("maleoon935") || mdl.contains("sgt-al") || mdl.contains("vyg-al") ->
                GalgameGpuTier.HUAWEI_MALEOON_935
            r.contains("maleoon 920") || r.contains("maleoon920") ->
                GalgameGpuTier.HUAWEI_MALEOON_920
            r.contains("maleoon 910") || r.contains("maleoon910") || r.contains("maleoon") ->
                GalgameGpuTier.HUAWEI_MALEOON_910
            r.contains("adreno") ->
                GalgameGpuTier.ADRENO
            r.contains("mali") && isHuaweiFamily ->
                GalgameGpuTier.KIRIN_MALI
            r.contains("mali") || r.contains("immortalis") || r.contains("xclipse") || r.contains("powervr") ->
                GalgameGpuTier.GENERIC_NON_ADRENO
            isHuaweiFamily ->
                GalgameGpuTier.HUAWEI_MALEOON_910
            else ->
                GalgameGpuTier.GENERIC_NON_ADRENO
        }

        val dxvkVersion = when {
            tier == GalgameGpuTier.ADRENO && isAdreno6xx -> "1.11.1-sarek"
            else -> tier.recommendedDxvkVersion
        }

        val env = when (tier) {
            GalgameGpuTier.HUAWEI_MALEOON_910,
            GalgameGpuTier.HUAWEI_MALEOON_920,
            GalgameGpuTier.HUAWEI_MALEOON_935,
            GalgameGpuTier.KIRIN_MALI,
            -> mapOf(
                // Prevent DXVK shader pipeline cache stalls & unsafe async state on Maleoon/Mali.
                "DXVK_ASYNC" to "1",
                "DXVK_STATE_CACHE" to "0",
            )
            else -> emptyMap()
        }

        return GalgameGpuProfile(
            tier = tier,
            rendererRaw = renderer,
            recommendedDxvkVersion = dxvkVersion,
            asyncCache = tier.asyncCache,
            extraEnvVars = env,
        )
    }

    /**
     * Produces a safe Winlator `dxwrapperConfig` string pinning the GPU-safe DXVK version
     * while preserving any unrelated user-specified keys.
     */
    fun buildSafeDxvkConfig(gpuProfile: GalgameGpuProfile, existingConfig: String): String {
        val kvs = KeyValueSet(existingConfig)
        kvs.put("version", gpuProfile.recommendedDxvkVersion)
        kvs.put("async", "1")
        kvs.put("asyncCache", gpuProfile.asyncCache)
        return kvs.toString()
    }

    fun isNonAdrenoUnsafeForDxvk3(tier: GalgameGpuTier): Boolean = tier != GalgameGpuTier.ADRENO
}
