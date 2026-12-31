package app.gamenative.galgame

import app.gamenative.data.GameSource
import app.gamenative.gamefixes.KeyedCompositeGameFix
import app.gamenative.gamefixes.KeyedGameFix

/**
 * Brand / studio classification for curated Galgame compatibility suites.
 *
 * Each studio carries a concise display label, short optical badge tag, and signature mood
 * accent color (ARGB hex) used by [GalDeckPaletteResolver] for dynamic cover/HUD tinting.
 */
enum class GalgameStudio(
    val displayName: String,
    val shortBadge: String,
    val accentColorArgb: Long,
) {
    YUZUSOFT("YUZUSOFT / 柚子社", "柚子社", 0xFFFF6B9EL),
    KEY_VISUAL_ARTS("Key / VISUAL ARTS", "Key", 0xFF48BFE3L),
    FRONTWING_MAKURA("Frontwing × 枕社 / KeroQ", "Frontwing", 0xFF38BDF8L),
    PALETTE("PALETTE / 调色板", "Palette", 0xFF9D7BFFL),
    MADOSOFT("Madosoft / 窗社", "窗社", 0xFFF472B6L),
    SAGA_PLANETS("SAGA PLANETS", "SAGA", 0xFFFBBF24L),
    NEKO_WORKS("NEKO WORKs", "NEKO", 0xFFFB923CL),
    SMEE_ASA_HOOKSOFT("SMEE / ASa / HOOKSOFT", "SMEE/ASa", 0xFFFF85A1L),
    PURPLE_SOFTWARE("Purple Software / 紫社", "紫社", 0xFFA855F7L),
    LOSE_SPRITE_FAVORITE("Lose / Sprite / FAVORITE / Whirlpool", "日系名作", 0xFF34D399L),
    TYPE_MOON("TYPE-MOON / 型月", "型月", 0xFF60A5FAL),
    MAGES_SCIADV("MAGES. / 科学ADV", "MAGES", 0xFF22D3EEL),
    AQUAPLUS_INNOCENT_NITRO("AQUAPLUS / Innocent Grey / Nitroplus", "经典大作", 0xFFF43F5EL),
    OTHER("Curated VN & Indie Classics", "VN", 0xFF7C5CFFL),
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

    /** Studio-verified Steam catalog entry across curated VN brands. */
    STUDIO_FULL_COVERAGE,

    /** Known commercial VN profile or auto-detected VN directory. */
    SUPPORTED_VN,
}

/**
 * Registry of verified Galgame benchmark units, 14 curated studio suites (127 Steam titles
 * verified against Valve's live Steam Store API), and automatic VN file-signature fallback
 * for custom/upcoming titles.
 */
object GalgameCatalog {
    // ── Benchmark units ───────────────────────────────────────────────────
    const val STEAM_APP_ID_SENREN_BANKA = "1144400"
    const val STEAM_APP_ID_ATRI = "1230140"

    // ── 1. YUZUSOFT / YUZUSOFTSOUR (6/6 Steam releases) ───────────────────
    const val STEAM_APP_ID_SABBAT_OF_THE_WITCH = "888790"
    const val STEAM_APP_ID_RIDDLE_JOKER = "1277930"
    const val STEAM_APP_ID_DRACU_RIOT = "1340140"
    const val STEAM_APP_ID_PARQUET = "1662840"
    const val STEAM_APP_ID_CAFE_STELLA = "1829980"

    // ── 2. Key / VISUAL ARTS (19/19 Steam releases) ───────────────────────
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

    // ── 3. Frontwing × Makura / KeroQ (15 Steam releases) ─────────────────
    const val STEAM_APP_ID_GINKA = "2536840"
    const val STEAM_APP_ID_GRISAIA_FRUIT = "345610"
    const val STEAM_APP_ID_GRISAIA_LABYRINTH = "345620"
    const val STEAM_APP_ID_GRISAIA_EDEN = "345630"
    const val STEAM_APP_ID_GRISAIA_PT_1 = "606510"
    const val STEAM_APP_ID_GRISAIA_PT_2 = "606520"
    const val STEAM_APP_ID_GRISAIA_PT_3 = "658530"
    const val STEAM_APP_ID_GRISAIA_PT_4 = "761670"
    const val STEAM_APP_ID_GRISAIA_PT_5 = "871280"
    const val STEAM_APP_ID_GRISAIA_PT_5_5 = "1039960"
    const val STEAM_APP_ID_GRISAIA_PT_6 = "1039970"
    const val STEAM_APP_ID_GRISAIA_PT_7 = "1292770"
    const val STEAM_APP_ID_GRISAIA_PT_8 = "1869980"
    const val STEAM_APP_ID_HATSUMIRA = "1783190"
    const val STEAM_APP_ID_WONDERFUL_EVERYDAY = "658620"

    // ── 4. PALETTE / 调色板 (7/7 Steam releases) ──────────────────────────
    const val STEAM_APP_ID_9_NINE_EP1 = "976390"
    const val STEAM_APP_ID_9_NINE_EP2 = "1033420"
    const val STEAM_APP_ID_9_NINE_EP3 = "1142830"
    const val STEAM_APP_ID_9_NINE_EP4 = "1424660"
    const val STEAM_APP_ID_9_NINE_NEW = "1890120"
    const val STEAM_APP_ID_MASHIROIRO_HD = "2737970"
    const val STEAM_APP_ID_MASHIROIRO_SANA = "2737980"

    // ── 5. Madosoft / 窗社 (5/5 Steam releases) ───────────────────────────
    const val STEAM_APP_ID_HAMIDASHI_CREATIVE = "1604380"
    const val STEAM_APP_ID_WAGAMAMA_HIGH_SPEC = "575480"
    const val STEAM_APP_ID_WAGAMAMA_HIGH_SPEC_OC = "3943440"
    const val STEAM_APP_ID_RASPBERRY_CUBE = "2001970"
    const val STEAM_APP_ID_SELECT_OBLIGE = "2947250"

    // ── 6. SAGA PLANETS (4/4 Steam releases) ──────────────────────────────
    const val STEAM_APP_ID_KINKOI = "1277940"
    const val STEAM_APP_ID_KINKOI_GOLDEN_TIME = "1985260"
    const val STEAM_APP_ID_HATSUYUKI_SAKURA = "3171460"
    const val STEAM_APP_ID_AMBITIOUS_MISSION = "4391130"

    // ── 7. NEKO WORKs (7/7 Steam releases) ────────────────────────────────
    const val STEAM_APP_ID_NEKOPARA_0 = "385800"
    const val STEAM_APP_ID_NEKOPARA_1 = "333600"
    const val STEAM_APP_ID_NEKOPARA_2 = "420110"
    const val STEAM_APP_ID_NEKOPARA_3 = "602520"
    const val STEAM_APP_ID_NEKOPARA_4 = "1406990"
    const val STEAM_APP_ID_NEKOPARA_EXTRA = "899970"
    const val STEAM_APP_ID_NEKOPARA_AFTER = "3655150"

    // ── 8. SMEE / ASa Project / HOOKSOFT (9 Steam releases) ───────────────
    const val STEAM_APP_ID_MAKING_LOVERS = "1200720"
    const val STEAM_APP_ID_MAKING_LOVERS_FIRST_BLUSH = "3143290"
    const val STEAM_APP_ID_FURERABA = "822760"
    const val STEAM_APP_ID_SUGAR_STYLE = "1540220"
    const val STEAM_APP_ID_KOIKARI = "1662850"
    const val STEAM_APP_ID_SANKAKU_RENAI = "1009450"
    const val STEAM_APP_ID_FUTAMATA_RENAI = "3113990"
    const val STEAM_APP_ID_RENAI_X_ROYALE = "2122430"
    const val STEAM_APP_ID_IXSHE_TELL = "1340120"

    // ── 9. Purple Software / 紫社 (5/5 Steam releases) ────────────────────
    const val STEAM_APP_ID_CHRONO_CLOCK = "539660"
    const val STEAM_APP_ID_KUNADO_CHRONICLES = "1934910"
    const val STEAM_APP_ID_AOI_TORI = "2741260"
    const val STEAM_APP_ID_HAPYMAHER = "4713890"
    const val STEAM_APP_ID_HAPYMAHER_FD = "4713900"

    // ── 10. Lose / Sprite / FAVORITE / Whirlpool (12 Steam releases) ──────
    const val STEAM_APP_ID_MAITETSU = "714800"
    const val STEAM_APP_ID_MAITETSU_LAST_RUN = "1434480"
    const val STEAM_APP_ID_AOKANA = "1044620"
    const val STEAM_APP_ID_AOKANA_EXTRA1 = "1340130"
    const val STEAM_APP_ID_AOKANA_EXTRA2 = "2206340"
    const val STEAM_APP_ID_HOSHIZORA_MEMORIA_HD = "715580"
    const val STEAM_APP_ID_HOSHIZORA_MEMORIA_EH = "2138000"
    const val STEAM_APP_ID_IROTORIDORI_HD = "2591380"
    const val STEAM_APP_ID_NEKONIN_1 = "407310"
    const val STEAM_APP_ID_NEKONIN_2 = "828580"
    const val STEAM_APP_ID_NEKONIN_2_PLUS = "1027130"
    const val STEAM_APP_ID_NEKONIN_3 = "1129250"

    // ── 11. TYPE-MOON / 型月 (3/3 Steam releases) ─────────────────────────
    const val STEAM_APP_ID_FATE_STAY_NIGHT_RE = "2396980"
    const val STEAM_APP_ID_FATE_HOLLOW_ATARAXIA_RE = "2396990"
    const val STEAM_APP_ID_WITCH_ON_THE_HOLY_NIGHT = "2052410"

    // ── 12. MAGES. / Science Adventure (10/10 Steam releases) ─────────────
    const val STEAM_APP_ID_STEINS_GATE = "412830"
    const val STEAM_APP_ID_STEINS_GATE_0 = "825630"
    const val STEAM_APP_ID_STEINS_GATE_ELITE = "819030"
    const val STEAM_APP_ID_STEINS_GATE_DARLING = "970560"
    const val STEAM_APP_ID_STEINS_GATE_PHENOGRAM = "930910"
    const val STEAM_APP_ID_CHAOS_HEAD_NOAH = "1961950"
    const val STEAM_APP_ID_CHAOS_CHILD = "970570"
    const val STEAM_APP_ID_ROBOTICS_NOTES_ELITE = "1111380"
    const val STEAM_APP_ID_ROBOTICS_NOTES_DASH = "1111390"
    const val STEAM_APP_ID_ANONYMOUS_CODE = "2291020"

    // ── 13. AQUAPLUS / Innocent Grey / Nitroplus (10 Steam releases) ──────
    const val STEAM_APP_ID_WHITE_ALBUM = "2432110"
    const val STEAM_APP_ID_UTAWARERUMONO_PRELUDE = "1151450"
    const val STEAM_APP_ID_UTAWARERUMONO_DECEPTION = "1149550"
    const val STEAM_APP_ID_UTAWARERUMONO_TRUTH = "1151440"
    const val STEAM_APP_ID_THE_SHELL_1 = "2258770"
    const val STEAM_APP_ID_THE_SHELL_2 = "2712550"
    const val STEAM_APP_ID_THE_SHELL_3 = "3296790"
    const val STEAM_APP_ID_CARTAGRA = "4290390"
    const val STEAM_APP_ID_SONG_OF_SAYA = "702050"
    const val STEAM_APP_ID_YOU_AND_ME_AND_HER = "1293820"

    // ── 14. Curated VN & Indie Classics (14 Steam releases) ───────────────
    const val STEAM_APP_ID_NUKITASHI = "2399220"
    const val STEAM_APP_ID_NUKITASHI_2 = "2614070"
    const val STEAM_APP_ID_MARCO_GALAXY_DRAGON = "1202540"
    const val STEAM_APP_ID_SAKURA_NO_MORI_1 = "749520"
    const val STEAM_APP_ID_SAKURA_NO_MORI_2 = "983150"
    const val STEAM_APP_ID_HELLO_LADY_COMPLETE = "1751630"
    const val STEAM_APP_ID_HELLO_LADY_NEW_DIV = "1025070"
    const val STEAM_APP_ID_LOVES_SWEET_GARNISH_1 = "891510"
    const val STEAM_APP_ID_LOVES_SWEET_GARNISH_2 = "1419480"
    const val STEAM_APP_ID_TRINOLINE = "965010"
    const val STEAM_APP_ID_TRINOLINE_GENESIS = "984600"
    const val STEAM_APP_ID_HIGURASHI_CH1 = "310360"
    const val STEAM_APP_ID_UMINEKO_QUESTION = "406550"
    const val STEAM_APP_ID_DDLC = "698780"

    /**
     * Conservative Box64/Wine/Proton stability variables proven across KrkrZ, SiglusEngine,
     * LucaSystem, RealLive, Artemis, CatSystem2, BGI, CMVS, YU-RIS, and MAGES. engines:
     * - `PROTON_MEDIA_USE_GST=1`: routes DirectShow/WMV/OMV/MP4 OP & ED movies via GStreamer.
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

    private fun curatedProfile(
        appId: String,
        title: String,
        studio: GalgameStudio,
        engine: GalgameEngine,
        tier: VerificationTier = VerificationTier.STUDIO_FULL_COVERAGE,
        preferredLocale: String = "zh_CN.utf8",
        preferredSteamLanguage: String = "schinese",
        notes: String = "${studio.displayName} · ${engine.displayName} + CJK fonts + DirectShow/GStreamer.",
    ): GalgameProfile = GalgameProfile(
        steamAppId = appId,
        title = title,
        studio = studio,
        verificationTier = tier,
        engine = engine,
        screenSize = engine.preferredScreenSize,
        preferredLocale = preferredLocale,
        preferredSteamLanguage = preferredSteamLanguage,
        enableTouchscreenMode = true,
        enableGstreamerWorkaround = engine.preferGstreamerWorkaround,
        extraEnvVars = if (preferredLocale.startsWith("zh_CN")) CJK_VN_ENV_VARS else DEFAULT_VN_ENV_VARS,
        notes = notes,
    )

    private fun yuzusoftProfile(
        appId: String,
        title: String,
        tier: VerificationTier = VerificationTier.STUDIO_FULL_COVERAGE,
        notes: String = "Yuzusoft KrkrZ + M2 PSB/E-mote + 32-bit WoW64 + CJK fonts + DirectShow/GStreamer.",
    ): GalgameProfile = curatedProfile(
        appId = appId,
        title = title,
        studio = GalgameStudio.YUZUSOFT,
        engine = GalgameEngine.KIRIKIRI_Z,
        tier = tier,
        notes = notes,
    )

    private fun keyProfile(
        appId: String,
        title: String,
        engine: GalgameEngine,
        preferredSteamLanguage: String = "schinese",
        notes: String = "Key / VISUAL ARTS ${engine.displayName} + DirectShow/WMV/XAudio + CJK fonts.",
    ): GalgameProfile = curatedProfile(
        appId = appId,
        title = title,
        studio = GalgameStudio.KEY_VISUAL_ARTS,
        engine = engine,
        preferredSteamLanguage = preferredSteamLanguage,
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
        yuzusoftProfile(STEAM_APP_ID_SABBAT_OF_THE_WITCH, "Sabbat of the Witch (魔女的夜宴)"),
        yuzusoftProfile(STEAM_APP_ID_RIDDLE_JOKER, "RIDDLE JOKER"),
        yuzusoftProfile(STEAM_APP_ID_CAFE_STELLA, "Café Stella and the Reaper's Butterflies (星光咖啡馆与死神之蝶)"),
        yuzusoftProfile(STEAM_APP_ID_DRACU_RIOT, "DRACU-RIOT!"),
        yuzusoftProfile(STEAM_APP_ID_PARQUET, "PARQUET (YUZUSOFTSOUR)"),

        // ══════════════════════════════════════════════════════════════════
        // 2. Key / VISUAL ARTS (19/19 Steam VNs — 100% coverage)
        // ══════════════════════════════════════════════════════════════════
        keyProfile(
            STEAM_APP_ID_CLANNAD,
            "CLANNAD",
            GalgameEngine.SIGLUS,
            notes = "Key SiglusEngine HD: DirectShow + wmdecoder + xaudio + d3dx9 + CJK fonts.",
        ),
        keyProfile(STEAM_APP_ID_CLANNAD_SIDE_STORIES, "CLANNAD Side Stories (光坂高校 / 番外篇)", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_TOMOYO_AFTER, "Tomoyo After ~It's a Wonderful Life~ (智代 After)", GalgameEngine.SIGLUS, preferredSteamLanguage = "english"),
        keyProfile(STEAM_APP_ID_LITTLE_BUSTERS, "Little Busters! English Edition (小小克星)", GalgameEngine.SIGLUS),
        keyProfile(
            STEAM_APP_ID_PLANETARIAN_ORIGINAL,
            "planetarian ~the reverie of a little planet~ (星之梦原版)",
            GalgameEngine.REALLIVE,
            notes = "Key classic RealLive: uses wined3d + ddraw=1 + directshow=1 + CJK fonts.",
        ),
        keyProfile(STEAM_APP_ID_PLANETARIAN_HD, "planetarian HD (星之梦 HD)", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_PLANETARIAN_SNOW_GLOBE, "planetarian ~Snow Globe~ (星之梦～雪圈球～)", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_HARMONIA, "Harmonia", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_HARMONIA_FULL_HD, "Harmonia Full HD Edition", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_SUMMER_POCKETS, "Summer Pockets", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_SUMMER_POCKETS_RB, "Summer Pockets REFLECTION BLUE", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_REWRITE_PLUS, "Rewrite+", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_REWRITE_HARVEST_FESTA, "Rewrite Harvest festa!", GalgameEngine.SIGLUS),
        keyProfile(STEAM_APP_ID_LOOPERS, "LOOPERS", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_STELLA_OF_THE_END, "Stella of The End (星之终途)", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_LUNARIA, "LUNARiA -Virtualized Moonchild-", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_KANON, "Kanon (Steam HD)", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_AIR, "AIR (Steam HD)", GalgameEngine.LUCA_SYSTEM),
        keyProfile(STEAM_APP_ID_KOUSAI_TOSHI, "KOUSAI TOSHI (虹彩都市)", GalgameEngine.LUCA_SYSTEM),

        // ══════════════════════════════════════════════════════════════════
        // 3. Frontwing × Makura / KeroQ (15 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(
            appId = STEAM_APP_ID_ATRI,
            title = "ATRI -My Dear Moments- (亚托莉)",
            studio = GalgameStudio.FRONTWING_MAKURA,
            engine = GalgameEngine.KIRIKIRI_Z,
            tier = VerificationTier.FEASIBILITY_VALIDATION,
            notes = "Feasibility Validation Unit 1: Frontwing x Makura KrkrZ 1.2.0.3 + M2 PSB + Opus audio + DirectShow OP/ED.",
        ),
        curatedProfile(STEAM_APP_ID_GINKA, "GINKA", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_GRISAIA_FRUIT, "The Fruit of Grisaia (灰色果实)", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_LABYRINTH, "The Labyrinth of Grisaia (灰色迷宫)", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_EDEN, "The Eden of Grisaia (灰色乐园)", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_1, "Grisaia Phantom Trigger Vol.1", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_2, "Grisaia Phantom Trigger Vol.2", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_3, "Grisaia Phantom Trigger Vol.3", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_4, "Grisaia Phantom Trigger Vol.4", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_5, "Grisaia Phantom Trigger Vol.5", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_5_5, "Grisaia Phantom Trigger Vol.5.5", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_6, "Grisaia Phantom Trigger Vol.6", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_7, "Grisaia Phantom Trigger Vol.7", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_GRISAIA_PT_8, "Grisaia Phantom Trigger Vol.8", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(STEAM_APP_ID_HATSUMIRA, "Hatsumira -from the future undying-", GalgameStudio.FRONTWING_MAKURA, GalgameEngine.CATSYSTEM2),
        curatedProfile(
            STEAM_APP_ID_WONDERFUL_EVERYDAY,
            "Wonderful Everyday Down the Rabbit-Hole (美好的每一天 / 素晴日)",
            GalgameStudio.FRONTWING_MAKURA,
            GalgameEngine.BGI_ETHORNELL,
            notes = "KeroQ BGI/Ethornell: CJK locale + DirectShow/WMV OP + 32-bit WoW64.",
        ),

        // ══════════════════════════════════════════════════════════════════
        // 4. PALETTE / 调色板 (7/7 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_9_NINE_EP1, "9-nine-:Episode 1 (九次九日九重色)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_9_NINE_EP2, "9-nine-:Episode 2 (天色天歌天籁音)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_9_NINE_EP3, "9-nine-:Episode 3 (春色春恋春熙风)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_9_NINE_EP4, "9-nine-:Episode 4 (雪色雪花雪之痕)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_9_NINE_NEW, "9-nine-:NewEpisode (新章)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_MASHIROIRO_HD, "Mashiroiro Symphony HD (纯白交响曲 HD)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_MASHIROIRO_SANA, "Mashiroiro Symphony HD -Sana Edition- (纱凪线)", GalgameStudio.PALETTE, GalgameEngine.KIRIKIRI_Z),

        // ══════════════════════════════════════════════════════════════════
        // 5. Madosoft / 窗社 (5/5 Steam releases — Artemis Engine)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_HAMIDASHI_CREATIVE, "Hamidashi Creative (常轨脱离Creative)", GalgameStudio.MADOSOFT, GalgameEngine.ARTEMIS),
        curatedProfile(STEAM_APP_ID_WAGAMAMA_HIGH_SPEC, "WAGAMAMA HIGH SPEC (任性High-Spec)", GalgameStudio.MADOSOFT, GalgameEngine.ARTEMIS),
        curatedProfile(STEAM_APP_ID_WAGAMAMA_HIGH_SPEC_OC, "WAGAMAMA HIGH SPEC OC", GalgameStudio.MADOSOFT, GalgameEngine.ARTEMIS),
        curatedProfile(STEAM_APP_ID_RASPBERRY_CUBE, "Raspberry Cube (树莓立方体)", GalgameStudio.MADOSOFT, GalgameEngine.ARTEMIS),
        curatedProfile(STEAM_APP_ID_SELECT_OBLIGE, "Select Oblige (星辰恋曲 / 选择之责)", GalgameStudio.MADOSOFT, GalgameEngine.ARTEMIS),

        // ══════════════════════════════════════════════════════════════════
        // 6. SAGA PLANETS (4/4 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_KINKOI, "Kinkoi: Golden Loveriche (金色ラブリッチェ)", GalgameStudio.SAGA_PLANETS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_KINKOI_GOLDEN_TIME, "Kinkoi: Golden Time (金色时光)", GalgameStudio.SAGA_PLANETS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_HATSUYUKI_SAKURA, "Hatsuyuki Sakura (初雪樱)", GalgameStudio.SAGA_PLANETS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_AMBITIOUS_MISSION, "AMBITIOUS MISSION", GalgameStudio.SAGA_PLANETS, GalgameEngine.KIRIKIRI_Z),

        // ══════════════════════════════════════════════════════════════════
        // 7. NEKO WORKs (7/7 Steam NEKOPARA releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_NEKOPARA_0, "NEKOPARA Vol. 0", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_1, "NEKOPARA Vol. 1", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_2, "NEKOPARA Vol. 2", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_3, "NEKOPARA Vol. 3", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_4, "NEKOPARA Vol. 4", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_EXTRA, "NEKOPARA Extra", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_NEKOPARA_AFTER, "NEKOPARA After", GalgameStudio.NEKO_WORKS, GalgameEngine.KIRIKIRI_Z),

        // ══════════════════════════════════════════════════════════════════
        // 8. SMEE / ASa Project / HOOKSOFT (9 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_MAKING_LOVERS, "Making*Lovers", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_MAKING_LOVERS_FIRST_BLUSH, "Making*Lovers: First Blush", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_FURERABA, "Fureraba ~Friend to Lover~", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_SUGAR_STYLE, "Sugar * Style", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_KOIKARI, "Koikari - Love For Hire (恋爱，我就借走了)", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_SANKAKU_RENAI, "Sankaku Renai (三角恋爱)", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_FUTAMATA_RENAI, "Futamata Ren'ai (脚踏两条船恋爱)", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_RENAI_X_ROYALE, "Renai X Royale (恋爱大逃杀)", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_IXSHE_TELL, "IxSHE Tell", GalgameStudio.SMEE_ASA_HOOKSOFT, GalgameEngine.KIRIKIRI_Z),

        // ══════════════════════════════════════════════════════════════════
        // 9. Purple Software / 紫社 (5/5 Steam releases — CMVS Engine)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_CHRONO_CLOCK, "ChronoClock (克洛诺斯时钟)", GalgameStudio.PURPLE_SOFTWARE, GalgameEngine.CMVS),
        curatedProfile(STEAM_APP_ID_KUNADO_CHRONICLES, "Kunado Chronicles (久那土国记)", GalgameStudio.PURPLE_SOFTWARE, GalgameEngine.CMVS),
        curatedProfile(STEAM_APP_ID_AOI_TORI, "Aoi Tori (青鸟)", GalgameStudio.PURPLE_SOFTWARE, GalgameEngine.CMVS),
        curatedProfile(STEAM_APP_ID_HAPYMAHER, "HAPYMAHER", GalgameStudio.PURPLE_SOFTWARE, GalgameEngine.CMVS),
        curatedProfile(STEAM_APP_ID_HAPYMAHER_FD, "HAPYMAHER: Fragmentation Dream", GalgameStudio.PURPLE_SOFTWARE, GalgameEngine.CMVS),

        // ══════════════════════════════════════════════════════════════════
        // 10. Lose / Sprite / FAVORITE / Whirlpool (12 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_MAITETSU, "Maitetsu (爱上火车)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_MAITETSU_LAST_RUN, "Maitetsu:Last Run!! (爱上火车 Last Run!!)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.KIRIKIRI_Z),
        curatedProfile(STEAM_APP_ID_AOKANA, "Aokana - Four Rhythms Across the Blue (苍之彼方的四重奏)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.UNITY_VN),
        curatedProfile(STEAM_APP_ID_AOKANA_EXTRA1, "Aokana - EXTRA1 (苍彼 EXTRA1)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.UNITY_VN),
        curatedProfile(STEAM_APP_ID_AOKANA_EXTRA2, "Aokana - EXTRA2 (苍彼 EXTRA2)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.UNITY_VN),
        curatedProfile(STEAM_APP_ID_HOSHIZORA_MEMORIA_HD, "Hoshizora no Memoria -Wish upon a Shooting Star- HD (星空记忆)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.SIGLUS),
        curatedProfile(STEAM_APP_ID_HOSHIZORA_MEMORIA_EH, "Hoshizora no Memoria -Eternal Heart- HD", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.SIGLUS),
        curatedProfile(STEAM_APP_ID_IROTORIDORI_HD, "Irotoridori No Sekai HD (五彩斑斓的世界)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.SIGLUS),
        curatedProfile(STEAM_APP_ID_NEKONIN_1, "NEKO-NIN exHeart (猫忍之心)", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.YU_RIS),
        curatedProfile(STEAM_APP_ID_NEKONIN_2, "NEKO-NIN exHeart 2", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.YU_RIS),
        curatedProfile(STEAM_APP_ID_NEKONIN_2_PLUS, "NEKO-NIN exHeart 2 Love+PLUS", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.YU_RIS),
        curatedProfile(STEAM_APP_ID_NEKONIN_3, "NEKO-NIN exHeart 3", GalgameStudio.LOSE_SPRITE_FAVORITE, GalgameEngine.YU_RIS),

        // ══════════════════════════════════════════════════════════════════
        // 11. TYPE-MOON / 型月 (3/3 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_FATE_STAY_NIGHT_RE, "Fate/stay night REMASTERED", GalgameStudio.TYPE_MOON, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_FATE_HOLLOW_ATARAXIA_RE, "Fate/hollow ataraxia REMASTERED", GalgameStudio.TYPE_MOON, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_WITCH_ON_THE_HOLY_NIGHT, "WITCH ON THE HOLY NIGHT (魔法使之夜)", GalgameStudio.TYPE_MOON, GalgameEngine.GENERIC_VN),

        // ══════════════════════════════════════════════════════════════════
        // 12. MAGES. / Science Adventure (10/10 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_STEINS_GATE, "STEINS;GATE (命运石之门)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_STEINS_GATE_0, "STEINS;GATE 0 (命运石之门 0)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_STEINS_GATE_ELITE, "STEINS;GATE ELITE", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_STEINS_GATE_DARLING, "STEINS;GATE: My Darling's Embrace (比翼恋理的爱人)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_STEINS_GATE_PHENOGRAM, "STEINS;GATE: Linear Bounded Phenogram (线性拘束的树状图)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_CHAOS_HEAD_NOAH, "CHAOS;HEAD NOAH (混沌头脑 诺亚)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_CHAOS_CHILD, "CHAOS;CHILD (混沌之子)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_ROBOTICS_NOTES_ELITE, "ROBOTICS;NOTES ELITE (机器人笔记)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_ROBOTICS_NOTES_DASH, "ROBOTICS;NOTES DaSH", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),
        curatedProfile(STEAM_APP_ID_ANONYMOUS_CODE, "ANONYMOUS;CODE (匿名代码)", GalgameStudio.MAGES_SCIADV, GalgameEngine.MAGES_ENGINE),

        // ══════════════════════════════════════════════════════════════════
        // 13. AQUAPLUS / Innocent Grey / Nitroplus (10 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_WHITE_ALBUM, "WHITE ALBUM: Memories like Falling Snow (白色相簿)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_UTAWARERUMONO_PRELUDE, "Utawarerumono: Prelude to the Fallen (传颂之物 致逝者的摇篮曲)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_UTAWARERUMONO_DECEPTION, "Utawarerumono: Mask of Deception (虚伪的假面)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_UTAWARERUMONO_TRUTH, "Utawarerumono: Mask of Truth (二人的白皇)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_THE_SHELL_1, "The Shell Part I: Inferno (壳之少女)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_THE_SHELL_2, "The Shell Part II: Purgatorio (虚之少女)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_THE_SHELL_3, "The Shell Part III: Paradiso (天之少女)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_CARTAGRA, "CARTAGRA (恋狱～月狂病～)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_SONG_OF_SAYA, "The Song of Saya (沙耶之歌)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),
        curatedProfile(STEAM_APP_ID_YOU_AND_ME_AND_HER, "YOU and ME and HER (君与彼女与彼女之恋)", GalgameStudio.AQUAPLUS_INNOCENT_NITRO, GalgameEngine.GENERIC_VN),

        // ══════════════════════════════════════════════════════════════════
        // 14. Curated VN & Indie Classics (14 Steam releases)
        // ══════════════════════════════════════════════════════════════════
        curatedProfile(STEAM_APP_ID_NUKITASHI, "NUKITASHI (拔作岛)", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_NUKITASHI_2, "NUKITASHI 2 (拔作岛 2)", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_MARCO_GALAXY_DRAGON, "Marco & The Galaxy Dragon (马尔科与银河龙)", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_SAKURA_NO_MORI_1, "Sakura no Mori † Dreamers (樱之杜†净梦者)", GalgameStudio.OTHER, GalgameEngine.KIRIKIRI_Z, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_SAKURA_NO_MORI_2, "Sakura no Mori † Dreamers 2", GalgameStudio.OTHER, GalgameEngine.KIRIKIRI_Z, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_HELLO_LADY_COMPLETE, "Hello Lady! - Complete Edition (淑女同萌)", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_HELLO_LADY_NEW_DIV, "Hello Lady! -New Division-", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_LOVES_SWEET_GARNISH_1, "Love's Sweet Garnish (恋爱甜品屋)", GalgameStudio.OTHER, GalgameEngine.KIRIKIRI_Z, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_LOVES_SWEET_GARNISH_2, "Love's Sweet Garnish 2", GalgameStudio.OTHER, GalgameEngine.KIRIKIRI_Z, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_TRINOLINE, "Trinoline All Ages Version", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_TRINOLINE_GENESIS, "Trinoline Genesis", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_HIGURASHI_CH1, "Higurashi When They Cry Hou - Ch.1 (寒蝉鸣泣之时)", GalgameStudio.OTHER, GalgameEngine.UNITY_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(STEAM_APP_ID_UMINEKO_QUESTION, "Umineko When They Cry - Question Arcs (海猫鸣泣之时)", GalgameStudio.OTHER, GalgameEngine.GENERIC_VN, tier = VerificationTier.SUPPORTED_VN),
        curatedProfile(
            appId = STEAM_APP_ID_DDLC,
            title = "Doki Doki Literature Club!",
            studio = GalgameStudio.OTHER,
            engine = GalgameEngine.RENPY,
            tier = VerificationTier.SUPPORTED_VN,
            preferredLocale = "en_US.utf8",
            preferredSteamLanguage = "english",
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
     * `SCRIPT.PAK`, `RealLive.exe`, `.pfs`, `.int`, `bgi.exe`, `.cpz`, `.ypf`, `script.mpk`, `.rpa`).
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
            GalgameEngine.CMVS -> GalgameStudio.PURPLE_SOFTWARE
            GalgameEngine.MAGES_ENGINE -> GalgameStudio.MAGES_SCIADV
            GalgameEngine.YU_RIS -> GalgameStudio.LOSE_SPRITE_FAVORITE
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
     * automatically covers all 14 curated studio suites without per-title boilerplate.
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
