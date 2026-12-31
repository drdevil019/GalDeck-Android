package app.gamenative.galgame

import app.gamenative.data.GameSource

/**
 * Curated tuning profile for a Visual Novel / Galgame running inside GalDeck's Proton-Wine container.
 */
data class GalgameProfile(
    val steamAppId: String?,
    val title: String,
    val verificationTier: VerificationTier,
    val engine: GalgameEngine,
    val screenSize: String = engine.preferredScreenSize,
    val preferredLocale: String = "zh_CN.utf8",
    val preferredSteamLanguage: String = "schinese",
    val enableTouchscreenMode: Boolean = true,
    val enableGstreamerWorkaround: Boolean = engine.preferGstreamerWorkaround,
    val extraEnvVars: Map<String, String> = emptyMap(),
    val notes: String = "",
)

enum class VerificationTier {
    /** Unit 0: primary baseline target used to validate end-to-end playability. */
    BASELINE_UNIT,

    /** Unit 1: secondary cross-title validation target to prove engine-agnostic generality. */
    FEASIBILITY_VALIDATION,

    /** Known commercial VN profile or auto-detected VN directory. */
    SUPPORTED_VN,
}

/**
 * Registry of verified Galgame benchmark units and automatic VN detection fallback.
 */
object GalgameCatalog {
    const val STEAM_APP_ID_SENREN_BANKA = "1144400"
    const val STEAM_APP_ID_ATRI = "1230140"

    /**
     * Conservative Box64/Wine stability variables proven helpful for 32-bit WoW64 Visual Novels
     * (prevents random JIT flag/memory-ordering crashes during scene transitions and OP playback).
     */
    val DEFAULT_VN_ENV_VARS: Map<String, String> = linkedMapOf(
        "BOX64_DYNAREC_SAFEFLAGS" to "2",
        "BOX64_DYNAREC_STRONGMEM" to "1",
        "DXVK_HUD" to "0",
    )

    private val steamProfiles: Map<String, GalgameProfile> = listOf(
        GalgameProfile(
            steamAppId = STEAM_APP_ID_SENREN_BANKA,
            title = "Senren*Banka (千恋＊万花)",
            verificationTier = VerificationTier.BASELINE_UNIT,
            engine = GalgameEngine.KIRIKIRI_Z,
            screenSize = "1280x720",
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = true,
            extraEnvVars = mapOf(
                "LANG" to "zh_CN.UTF-8",
                "LC_ALL" to "zh_CN.utf8",
                "BOX64_DYNAREC_SAFEFLAGS" to "2",
                "BOX64_DYNAREC_STRONGMEM" to "1",
                "DXVK_HUD" to "0",
            ),
            notes = "Baseline unit: Yuzusoft KrkrZ + M2 PSB/E-mote + 32-bit WoW64 + CJK font linking + krmovie GStreamer.",
        ),
        GalgameProfile(
            steamAppId = STEAM_APP_ID_ATRI,
            title = "ATRI -My Dear Moments- (亚托莉)",
            verificationTier = VerificationTier.FEASIBILITY_VALIDATION,
            engine = GalgameEngine.KIRIKIRI_Z,
            screenSize = "1280x720",
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = true,
            extraEnvVars = mapOf(
                "LANG" to "zh_CN.UTF-8",
                "LC_ALL" to "zh_CN.utf8",
                "BOX64_DYNAREC_SAFEFLAGS" to "2",
                "BOX64_DYNAREC_STRONGMEM" to "1",
                "DXVK_HUD" to "0",
            ),
            notes = "Feasibility validation unit: Frontwing x Makura KrkrZ 1.2.0.3 + M2 PSB + Opus audio + DirectShow OP/ED.",
        ),
        GalgameProfile(
            steamAppId = "333600",
            title = "NEKOPARA Vol. 1",
            verificationTier = VerificationTier.SUPPORTED_VN,
            engine = GalgameEngine.KIRIKIRI_Z,
            screenSize = "1280x720",
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = true,
            extraEnvVars = DEFAULT_VN_ENV_VARS,
        ),
        GalgameProfile(
            steamAppId = "698780",
            title = "Doki Doki Literature Club!",
            verificationTier = VerificationTier.SUPPORTED_VN,
            engine = GalgameEngine.RENPY,
            screenSize = "1280x720",
            preferredLocale = "en_US.utf8",
            preferredSteamLanguage = "english",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = false,
            extraEnvVars = DEFAULT_VN_ENV_VARS,
        ),
    ).associateBy { requireNotNull(it.steamAppId) }

    fun findBySteamAppId(steamAppId: String?): GalgameProfile? {
        if (steamAppId.isNullOrBlank()) return null
        val normalized = normalizeSteamId(steamAppId)
        return steamProfiles[normalized]
    }

    /**
     * Resolves a Galgame profile either from curated Steam benchmarks or by inspecting the
     * installed game directory for known VN engine file signatures (`.xp3`, `.pfs`, `SiglusEngine.exe`, etc.).
     */
    fun resolveProfile(
        gameSource: GameSource,
        gameId: String?,
        installDirPath: String?,
    ): GalgameProfile? {
        if (gameSource == GameSource.STEAM) {
            findBySteamAppId(gameId)?.let { return it }
        }
        val detectedEngine = GalgameEngineDetector.detectFromInstallDir(installDirPath) ?: return null
        return GalgameProfile(
            steamAppId = if (gameSource == GameSource.STEAM) normalizeSteamId(gameId.orEmpty()) else null,
            title = "Auto-detected ${detectedEngine.displayName}",
            verificationTier = VerificationTier.SUPPORTED_VN,
            engine = detectedEngine,
            screenSize = detectedEngine.preferredScreenSize,
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = detectedEngine.preferGstreamerWorkaround,
            extraEnvVars = DEFAULT_VN_ENV_VARS + mapOf(
                "LANG" to "zh_CN.UTF-8",
                "LC_ALL" to "zh_CN.utf8",
            ),
            notes = "Auto-configured by GalDeck engine signature detector (${detectedEngine.name}).",
        )
    }

    fun isKnownGalgameContainerId(containerOrAppId: String?): Boolean {
        if (containerOrAppId.isNullOrBlank()) return false
        val normalized = normalizeSteamId(containerOrAppId)
        return steamProfiles.containsKey(normalized)
    }

    fun allCuratedProfiles(): List<GalgameProfile> = steamProfiles.values.toList()

    internal fun normalizeSteamId(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("STEAM_", ignoreCase = true) -> trimmed.substringAfter("_")
            else -> trimmed
        }
    }
}
