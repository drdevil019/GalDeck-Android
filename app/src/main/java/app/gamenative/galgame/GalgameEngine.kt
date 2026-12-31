package app.gamenative.galgame

import java.io.File

/**
 * Major Visual Novel / Galgame engines encountered on Steam and Windows PC releases.
 *
 * GalDeck executes the unmodified Windows binaries inside Proton-Wine + Box64/FEX rather than
 * re-implementing closed-source plugins, while using engine detection to auto-tune Wine locale,
 * CJK font linking, DirectShow/WMV/XAudio/DDraw wincomponents, GStreamer video handling,
 * Box64/FEX stability, and touch gestures.
 */
enum class GalgameEngine(
    val displayName: String,
    val shortHudName: String,
    val preferredScreenSize: String = "1280x720",
    val preferGstreamerWorkaround: Boolean = true,
    val preferSafeD3d9: Boolean = true,
    val preferWineD3dForLegacyDDraw: Boolean = false,
    val requiredWinComponents: Map<String, String> = emptyMap(),
) {
    KIRIKIRI_Z(
        displayName = "KiriKiri Z (KrkrZ / M2 PSB)",
        shortHudName = "KrkrZ",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
            "vcrun2022" to "1",
        ),
    ),
    KIRIKIRI_2(
        displayName = "KiriKiri 2 (Krkr2)",
        shortHudName = "Krkr2",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
        ),
    ),
    SIGLUS(
        displayName = "SiglusEngine (Key / Visual Arts)",
        shortHudName = "Siglus",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directmusic" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "xaudio" to "1",
            "vcrun2008" to "1",
            "vcrun2010" to "1",
            "vcrun2013" to "1",
        ),
    ),
    LUCA_SYSTEM(
        displayName = "LucaSystem (Prototype / Key HD)",
        shortHudName = "Luca",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "xaudio" to "1",
            "vcrun2022" to "1",
        ),
    ),
    REALLIVE(
        displayName = "RealLive / AVG32 (Key Classic)",
        shortHudName = "RealLive",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        preferWineD3dForLegacyDDraw = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "ddraw" to "1",
            "directsound" to "1",
            "directmusic" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2008" to "1",
        ),
    ),
    ARTEMIS(
        displayName = "Artemis Engine (.pfs)",
        shortHudName = "Artemis",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
            "vcrun2022" to "1",
        ),
    ),
    CATSYSTEM2(
        displayName = "CatSystem2 (Frontwing / Grisaia)",
        shortHudName = "CatSys2",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
        ),
    ),
    BGI_ETHORNELL(
        displayName = "BGI / Ethornell (KeroQ / Makura)",
        shortHudName = "BGI",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
        ),
    ),
    CMVS(
        displayName = "CMVS (Purple Software)",
        shortHudName = "CMVS",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
            "vcrun2022" to "1",
        ),
    ),
    YU_RIS(
        displayName = "YU-RIS (Whirlpool)",
        shortHudName = "YU-RIS",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "vcrun2010" to "1",
        ),
    ),
    MAGES_ENGINE(
        displayName = "MAGES. Engine (Science Adventure)",
        shortHudName = "MAGES",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "xaudio" to "1",
            "vcrun2013" to "1",
            "vcrun2022" to "1",
        ),
    ),
    RENPY(
        displayName = "Ren'Py",
        shortHudName = "Ren'Py",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = false,
        preferSafeD3d9 = false,
        requiredWinComponents = mapOf(
            "directsound" to "1",
        ),
    ),
    UNITY_VN(
        displayName = "Unity Visual Novel",
        shortHudName = "Unity",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = false,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "vcrun2022" to "1",
        ),
    ),
    GENERIC_VN(
        displayName = "Windows Visual Novel",
        shortHudName = "VN",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
        requiredWinComponents = mapOf(
            "direct3d" to "1",
            "directsound" to "1",
            "directshow" to "1",
            "wmdecoder" to "1",
            "xaudio" to "1",
            "vcrun2010" to "1",
            "vcrun2022" to "1",
        ),
    ),
}

/**
 * Lightweight, bounded-depth file signature scanner for identifying installed Galgame engines
 * (including non-Steam / custom folders and newly released titles across all major studios)
 * without reading or decrypting proprietary archive payloads.
 */
object GalgameEngineDetector {
    private const val MAX_SCAN_DEPTH = 2
    private const val MAX_FILES_INSPECTED = 350

    fun detectFromInstallDir(installDirPath: String?): GalgameEngine? {
        if (installDirPath.isNullOrBlank()) return null
        val root = File(installDirPath)
        if (!root.exists() || !root.isDirectory) return null

        var hasXp3 = false
        var hasKrkrZMarkers = false
        var hasPfs = false
        var hasSiglus = false
        var hasRealLive = false
        var hasLucaScriptPak = false
        var hasLucaAssetPak = false
        var hasRenpy = false
        var hasCatSystem = false
        var hasBgi = false
        var hasCmvs = false
        var hasYuris = false
        var hasMages = false

        var inspected = 0
        val queue = ArrayDeque<Pair<File, Int>>()
        queue.add(root to 0)

        while (queue.isNotEmpty() && inspected < MAX_FILES_INSPECTED) {
            val (dir, depth) = queue.removeFirst()
            val children = dir.listFiles() ?: continue
            for (child in children) {
                inspected++
                if (inspected > MAX_FILES_INSPECTED) break
                val name = child.name.lowercase()
                if (child.isDirectory) {
                    if (name == "renpy") hasRenpy = true
                    if (depth < MAX_SCAN_DEPTH) {
                        queue.add(child to (depth + 1))
                    }
                    continue
                }

                when {
                    name.endsWith(".xp3") -> hasXp3 = true
                    name == "psbfile.dll" || name == "emoteplayer.dll" || name == "emotedriver.dll" ||
                        name == "krkrz.exe" || name == "krmovie.dll" -> hasKrkrZMarkers = true
                    name.endsWith(".pfs") || name.contains(".pfs.") -> hasPfs = true
                    name == "siglusengine.exe" || name == "siglusengine2.exe" ||
                        name == "scene.pck" || name == "gameexe.dat" -> hasSiglus = true
                    name == "reallive.exe" || name == "reallivemax.exe" || name == "reallive_en.exe" ||
                        name == "seen.txt" || name == "gameexe.ini" -> hasRealLive = true
                    name == "script.pak" -> hasLucaScriptPak = true
                    name == "system.pak" || name == "bg.pak" || name == "bgm.pak" ||
                        name == "voice.pak" || name == "movie.pak" || name == "cg.pak" -> hasLucaAssetPak = true
                    name.endsWith(".rpa") || name.endsWith(".rpyc") -> hasRenpy = true
                    name == "cs2.exe" || name == "config.int" ||
                        (name.endsWith(".int") && (name.startsWith("scene") || name.startsWith("image"))) -> hasCatSystem = true
                    name == "bgi.exe" || name == "bgi.gdb" ||
                        name == "sysgrp.arc" || name == "data01000.arc" -> hasBgi = true
                    name == "cmvs32.exe" || name == "cmvs64.exe" ||
                        name.endsWith(".cpz") || name.endsWith(".ps3") -> hasCmvs = true
                    name == "yuris.exe" || name.endsWith(".ypf") -> hasYuris = true
                    name == "c0data.mpk" || name == "script.mpk" ||
                        name == "movie.mpk" || name == "bgm.mpk" -> hasMages = true
                }
            }
        }

        return when {
            hasXp3 && hasKrkrZMarkers -> GalgameEngine.KIRIKIRI_Z
            hasXp3 -> GalgameEngine.KIRIKIRI_2
            hasSiglus -> GalgameEngine.SIGLUS
            hasLucaScriptPak && hasLucaAssetPak -> GalgameEngine.LUCA_SYSTEM
            hasRealLive -> GalgameEngine.REALLIVE
            hasPfs -> GalgameEngine.ARTEMIS
            hasCatSystem -> GalgameEngine.CATSYSTEM2
            hasBgi -> GalgameEngine.BGI_ETHORNELL
            hasCmvs -> GalgameEngine.CMVS
            hasYuris -> GalgameEngine.YU_RIS
            hasMages -> GalgameEngine.MAGES_ENGINE
            hasRenpy -> GalgameEngine.RENPY
            else -> null
        }
    }
}
