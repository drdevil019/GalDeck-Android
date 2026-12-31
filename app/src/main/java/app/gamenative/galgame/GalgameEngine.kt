package app.gamenative.galgame

import java.io.File

/**
 * Major Visual Novel / Galgame engines encountered on Steam and Windows PC releases.
 *
 * GalDeck executes the unmodified Windows binaries inside Proton-Wine + Box64/FEX rather than
 * re-implementing closed-source plugins, while using engine detection to auto-tune Wine locale,
 * CJK font linking, DirectShow/GStreamer video handling, Box64/FEX stability, and touch gestures.
 */
enum class GalgameEngine(
    val displayName: String,
    val preferredScreenSize: String = "1280x720",
    val preferGstreamerWorkaround: Boolean = true,
    val preferSafeD3d9: Boolean = true,
) {
    KIRIKIRI_Z(
        displayName = "KiriKiri Z (KrkrZ / PSB)",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    KIRIKIRI_2(
        displayName = "KiriKiri 2 (Krkr2)",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    ARTEMIS(
        displayName = "Artemis Engine (.pfs)",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    SIGLUS(
        displayName = "SiglusEngine / RealLive",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    RENPY(
        displayName = "Ren'Py",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = false,
        preferSafeD3d9 = false,
    ),
    CATSYSTEM2(
        displayName = "CatSystem2",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    BGI_ETHORNELL(
        displayName = "BGI / Ethornell",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
    UNITY_VN(
        displayName = "Unity Visual Novel",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = false,
        preferSafeD3d9 = false,
    ),
    GENERIC_VN(
        displayName = "Windows Visual Novel",
        preferredScreenSize = "1280x720",
        preferGstreamerWorkaround = true,
        preferSafeD3d9 = true,
    ),
}

/**
 * Lightweight, bounded-depth file signature scanner for identifying installed Galgame engines
 * without reading or decrypting proprietary archive payloads.
 */
object GalgameEngineDetector {
    private const val MAX_SCAN_DEPTH = 2
    private const val MAX_FILES_INSPECTED = 250

    fun detectFromInstallDir(installDirPath: String?): GalgameEngine? {
        if (installDirPath.isNullOrBlank()) return null
        val root = File(installDirPath)
        if (!root.exists() || !root.isDirectory) return null

        var hasXp3 = false
        var hasKrkrZMarkers = false
        var hasPfs = false
        var hasSiglus = false
        var hasRenpy = false
        var hasCatSystem = false
        var hasBgi = false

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
                    name == "siglusengine.exe" || name == "scene.pck" || name == "gameexe.dat" -> hasSiglus = true
                    name.endsWith(".rpa") || name.endsWith(".rpyc") -> hasRenpy = true
                    name.endsWith(".int") && name.startsWith("scene") -> hasCatSystem = true
                    name == "bgi.exe" || name == "sysgrp.arc" || name == "data01000.arc" -> hasBgi = true
                }
            }
        }

        return when {
            hasXp3 && hasKrkrZMarkers -> GalgameEngine.KIRIKIRI_Z
            hasXp3 -> GalgameEngine.KIRIKIRI_2
            hasPfs -> GalgameEngine.ARTEMIS
            hasSiglus -> GalgameEngine.SIGLUS
            hasRenpy -> GalgameEngine.RENPY
            hasCatSystem -> GalgameEngine.CATSYSTEM2
            hasBgi -> GalgameEngine.BGI_ETHORNELL
            else -> null
        }
    }
}
