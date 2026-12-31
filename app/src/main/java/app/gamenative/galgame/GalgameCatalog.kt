package app.gamenative.galgame

import app.gamenative.data.GameSource
import app.gamenative.gamefixes.KeyedCompositeGameFix
import app.gamenative.gamefixes.KeyedGameFix

/**
 * Brand / studio classification for curated Galgame compatibility suites.
 */
enum class GalgameStudio(val displayName: String) {
    YUZUSOFT("YUZUSOFT / 柚子社"),
    KEY_VISUAL_ARTS("Key / VISUAL ARTS"),
    FRONTWING_MAKURA("Frontwing x Makura"),
    OTHER("Other Visual Novel Studios"),
}

/**
 * Curated tuning profile for a Visual Novel / Galgame running inside GalDeck's Proton-Wine container.
 */
data class GalgameProfile(
    val steamAppId: String?,
    val title: String,
    val studio: GalgameStudio = GalgameStudio.OTHER,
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

    /** Studio-verified Steam catalog entry (Yuzusoft / Key full coverage). */
    STUDIO_FULL_COVERAGE,

    /** Known commercial VN profile or auto-detected VN directory. */
    SUPPORTED_VN,
}

/**
 * Registry of verified Galgame benchmark units, full Yuzusoft & Key Steam catalogs,
 * and automatic VN file-signature fallback for custom/upcoming titles.
 */
object GalgameCatalog {
    // ── Benchmark units ───────────────────────────────────────────────────
    const val STEAM_APP_ID_SENREN_BANKA = "1144400"
    const val STEAM_APP_ID_ATRI = "1230140"

    // ── Yuzusoft / Yuzusoft Sour (all Steam titles verified via Valve API) ─
    const val STEAM_APP_ID_SABBAT_OF_THE_WITCH = "888790"
    const val STEAM_APP_ID_RIDDLE_JOKER = "1277930"
    const val STEAM_APP_ID_DRACU_RIOT = "1340140"
    const val STEAM_APP_ID_PARQUET = "1662840"
    const val STEAM_APP_ID_CAFE_STELLA = "1829980"

    // ── Key / VISUAL ARTS (all Steam VN titles verified via Valve API) ────
    const val STEAM_APP_ID_PLANETARIAN_ORIGINAL = "316720"
    const val STEAM_APP_ID_CLANNAD = "324160"
    const val STEAM_APP_ID_CLANNAD_SIDE_STORIES = "420100"
    const val STEAM_APP_ID_HARMONIA = "421660"
    const val STEAM_APP_ID_TOMOYO_AFTER = "462990"
    const val STEAM_APP_ID_PLANETARIAN_HD = "623080"
    const val STEAM_APP_ID_LITTLE_BUSTERS = "635940"
    const val STEAM_APP_ID_SUMMER_POCKETS = "897220"
    const val STEAM_APP_ID_REWRITE_PLUS = "1680000"
    const val STEAM_APP_ID_LOOPERS = "1811500"
    const val STEAM_APP_ID_REWRITE_HARVEST_FESTA = "1856600"
    const val STEAM_APP_ID_STELLA_OF_THE_END = "2510770"
    const val STEAM_APP_ID_HARMONIA_FULL_HD = "2699690"
    const val STEAM_APP_ID_KANON = "2850310"
    const val STEAM_APP_ID_AIR = "2983250"
    const val STEAM_APP_ID_LUNARIA = "2983260"
    const val STEAM_APP_ID_PLANETARIAN_SNOW_GLOBE = "2983350"
    const val STEAM_APP_ID_SUMMER_POCKETS_RB = "3418570"
    const val STEAM_APP_ID_KOUSAI_TOSHI = "4838120"

    /**
     * Conservative Box64/Wine/Proton stability variables proven across KrkrZ (Yuzusoft/ATRI)
     * and Key's SiglusEngine / LucaSystem / RealLive titles:
     * - `PROTON_MEDIA_USE_GST=1`: routes DirectShow/WMV/OMV OP & ED movies via GStreamer.
     * - `BOX64_DYNAREC_SAFEFLAGS=2` & `STRONGMEM=1`: prevents random JIT crashes on transitions.
     */
    val DEFAULT_VN_ENV_VARS: Map<String, String> = linkedMapOf(
        "BOX64_DYNAREC_SAFEFLAGS" to "2",
        "BOX64_DYNAREC_STRONGMEM" to "1",
        "PROTON_MEDIA_USE_GST" to "1",
        "DXVK_HUD" to "0",
    )

    private val CJK_VN_ENV_VARS: Map<String, String> = linkedMapOf(
        "LANG" to "zh_CN.UTF-8",
        "LC_ALL" to "zh_CN.utf8",
    ) + DEFAULT_VN_ENV_VARS

    private fun yuzusoftProfile(
        appId: String,
        title: String,
        tier: VerificationTier = VerificationTier.STUDIO_FULL_COVERAGE,
        notes: String = "Yuzusoft KrkrZ + M2 PSB/E-mote + 32-bit WoW64 + CJK fonts + DirectShow/GStreamer.",
    ): GalgameProfile = GalgameProfile(
        steamAppId = appId,
        title = title,
        studio = GalgameStudio.YUZUSOFT,
        verificationTier = tier,
        engine = GalgameEngine.KIRIKIRI_Z,
        screenSize = "1280x720",
        preferredLocale = "zh_CN.utf8",
        preferredSteamLanguage = "schinese",
        enableTouchscreenMode = true,
        enableGstreamerWorkaround = true,
        extraEnvVars = CJK_VN_ENV_VARS,
        notes = notes,
    )

    private fun keyProfile(
        appId: String,
        title: String,
        engine: GalgameEngine,
        preferredSteamLanguage: String = "schinese",
        notes: String = "Key / VISUAL ARTS ${engine.displayName} + DirectShow/WMV/XAudio + CJK fonts.",
    ): GalgameProfile = GalgameProfile(
        steamAppId = appId,
        title = title,
        studio = GalgameStudio.KEY_VISUAL_ARTS,
        verificationTier = VerificationTier.STUDIO_FULL_COVERAGE,
        engine = engine,
        screenSize = "1280x720",
        preferredLocale = "zh_CN.utf8",
        preferredSteamLanguage = preferredSteamLanguage,
        enableTouchscreenMode = true,
        enableGstreamerWorkaround = engine.preferGstreamerWorkaround,
        extraEnvVars = CJK_VN_ENV_VARS,
        notes = notes,
    )

    private val steamProfiles: Map<String, GalgameProfile> = listOf(
        // ══════════════════════════════════════════════════════════════════
        // 1. YUZUSOFT / 柚子社 (6/6 Steam releases — 100% coverage)
        // ══════════════════════════════════════════════════════════════════
        yuzusoftProfile(
            appId = STEAM_APP_ID_SENREN_BANKA,
            title = "Senren*Banka (千恋＊万花)",
            tier = VerificationTier.BASELINE_UNIT,
            notes = "Baseline Unit 0: Yuzusoft KrkrZ + M2 PSB/E-mote + 32-bit WoW64 + CJK font linking + krmovie GStreamer.",
        ),
        yuzusoftProfile(
            appId = STEAM_APP_ID_SABBAT_OF_THE_WITCH,
            title = "Sabbat of the Witch (魔女的夜宴)",
        ),
        yuzusoftProfile(
            appId = STEAM_APP_ID_RIDDLE_JOKER,
            title = "RIDDLE JOKER",
        ),
        yuzusoftProfile(
            appId = STEAM_APP_ID_CAFE_STELLA,
            title = "Café Stella and the Reaper's Butterflies (星光咖啡馆与死神之蝶)",
        ),
        yuzusoftProfile(
            appId = STEAM_APP_ID_DRACU_RIOT,
            title = "DRACU-RIOT!",
        ),
        yuzusoftProfile(
            appId = STEAM_APP_ID_PARQUET,
            title = "PARQUET (YUZUSOFTSOUR)",
        ),

        // ══════════════════════════════════════════════════════════════════
        // 2. Key / VISUAL ARTS (19/19 Steam VNs — 100% coverage)
        // ══════════════════════════════════════════════════════════════════
        keyProfile(
            appId = STEAM_APP_ID_CLANNAD,
            title = "CLANNAD",
            engine = GalgameEngine.SIGLUS,
            notes = "Key SiglusEngine HD: DirectShow + wmdecoder + xaudio + d3dx9 + CJK fonts.",
        ),
        keyProfile(
            appId = STEAM_APP_ID_CLANNAD_SIDE_STORIES,
            title = "CLANNAD Side Stories (光坂高校 / 番外篇)",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_TOMOYO_AFTER,
            title = "Tomoyo After ~It's a Wonderful Life~ (智代 After)",
            engine = GalgameEngine.SIGLUS,
            preferredSteamLanguage = "english",
        ),
        keyProfile(
            appId = STEAM_APP_ID_LITTLE_BUSTERS,
            title = "Little Busters! English Edition (小小克星)",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_PLANETARIAN_ORIGINAL,
            title = "planetarian ~the reverie of a little planet~ (星之梦原版)",
            engine = GalgameEngine.REALLIVE,
            notes = "Key classic RealLive: uses wined3d + ddraw=1 + directshow=1 + CJK fonts.",
        ),
        keyProfile(
            appId = STEAM_APP_ID_PLANETARIAN_HD,
            title = "planetarian HD (星之梦 HD)",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_PLANETARIAN_SNOW_GLOBE,
            title = "planetarian ~Snow Globe~ (星之梦～雪圈球～)",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_HARMONIA,
            title = "Harmonia",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_HARMONIA_FULL_HD,
            title = "Harmonia Full HD Edition",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_SUMMER_POCKETS,
            title = "Summer Pockets",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_SUMMER_POCKETS_RB,
            title = "Summer Pockets REFLECTION BLUE",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_REWRITE_PLUS,
            title = "Rewrite+",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_REWRITE_HARVEST_FESTA,
            title = "Rewrite Harvest festa!",
            engine = GalgameEngine.SIGLUS,
        ),
        keyProfile(
            appId = STEAM_APP_ID_LOOPERS,
            title = "LOOPERS",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_STELLA_OF_THE_END,
            title = "Stella of The End (星之终途)",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_LUNARIA,
            title = "LUNARiA -Virtualized Moonchild-",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_KANON,
            title = "Kanon (Steam HD)",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_AIR,
            title = "AIR (Steam HD)",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),
        keyProfile(
            appId = STEAM_APP_ID_KOUSAI_TOSHI,
            title = "KOUSAI TOSHI (虹彩都市)",
            engine = GalgameEngine.LUCA_SYSTEM,
        ),

        // ══════════════════════════════════════════════════════════════════
        // 3. Cross-Studio Feasibility Validation & Reference Titles
        // ══════════════════════════════════════════════════════════════════
        GalgameProfile(
            steamAppId = STEAM_APP_ID_ATRI,
            title = "ATRI -My Dear Moments- (亚托莉)",
            studio = GalgameStudio.FRONTWING_MAKURA,
            verificationTier = VerificationTier.FEASIBILITY_VALIDATION,
            engine = GalgameEngine.KIRIKIRI_Z,
            screenSize = "1280x720",
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = true,
            extraEnvVars = CJK_VN_ENV_VARS,
            notes = "Feasibility Validation Unit 1: Frontwing x Makura KrkrZ 1.2.0.3 + M2 PSB + Opus audio + DirectShow OP/ED.",
        ),
        GalgameProfile(
            steamAppId = "333600",
            title = "NEKOPARA Vol. 1",
            studio = GalgameStudio.OTHER,
            verificationTier = VerificationTier.SUPPORTED_VN,
            engine = GalgameEngine.KIRIKIRI_Z,
            screenSize = "1280x720",
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = true,
            extraEnvVars = CJK_VN_ENV_VARS,
        ),
        GalgameProfile(
            steamAppId = "698780",
            title = "Doki Doki Literature Club!",
            studio = GalgameStudio.OTHER,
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
     * Resolves a Galgame profile either from curated Steam benchmarks/studios or by inspecting the
     * installed game directory for known VN engine file signatures (`.xp3`, `SiglusEngine.exe`,
     * `SCRIPT.PAK`, `RealLive.exe`, `.pfs`, `.rpa`, etc.).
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
        val inferredStudio = when (detectedEngine) {
            GalgameEngine.SIGLUS,
            GalgameEngine.LUCA_SYSTEM,
            GalgameEngine.REALLIVE,
            -> GalgameStudio.KEY_VISUAL_ARTS
            else -> GalgameStudio.OTHER
        }
        return GalgameProfile(
            steamAppId = if (gameSource == GameSource.STEAM) normalizeSteamId(gameId.orEmpty()) else null,
            title = "Auto-detected ${detectedEngine.displayName}",
            studio = inferredStudio,
            verificationTier = VerificationTier.SUPPORTED_VN,
            engine = detectedEngine,
            screenSize = detectedEngine.preferredScreenSize,
            preferredLocale = "zh_CN.utf8",
            preferredSteamLanguage = "schinese",
            enableTouchscreenMode = true,
            enableGstreamerWorkaround = detectedEngine.preferGstreamerWorkaround,
            extraEnvVars = CJK_VN_ENV_VARS,
            notes = "Auto-configured by GalDeck engine signature detector (${detectedEngine.name}).",
        )
    }

    fun isKnownGalgameContainerId(containerOrAppId: String?): Boolean {
        if (containerOrAppId.isNullOrBlank()) return false
        val normalized = normalizeSteamId(containerOrAppId)
        return steamProfiles.containsKey(normalized)
    }

    fun allCuratedProfiles(): List<GalgameProfile> = steamProfiles.values.toList()

    fun profilesByStudio(studio: GalgameStudio): List<GalgameProfile> =
        steamProfiles.values.filter { it.studio == studio }

    /**
     * Generates [KeyedGameFix] entries for every curated Steam Galgame so [app.gamenative.gamefixes.GameFixesRegistry]
     * automatically covers all Yuzusoft, Key, and benchmark titles without per-title boilerplate.
     */
    fun buildKeyedSteamFixes(): List<KeyedGameFix> = steamProfiles.values.map { profile ->
        KeyedCompositeGameFix(
            gameSource = GameSource.STEAM,
            gameId = requireNotNull(profile.steamAppId),
            fixes = listOf(GalgameProfileFix(profile)),
        )
    }

    internal fun normalizeSteamId(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("STEAM_", ignoreCase = true) -> trimmed.substringAfter("_")
            else -> trimmed
        }
    }
}
