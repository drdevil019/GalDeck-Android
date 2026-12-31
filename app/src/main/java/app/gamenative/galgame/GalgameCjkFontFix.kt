package app.gamenative.galgame

import android.content.Context
import app.gamenative.gamefixes.GameFix
import com.winlator.container.Container
import com.winlator.core.WineRegistryEditor
import com.winlator.xenvironment.ImageFs
import java.io.File
import java.nio.file.Files
import timber.log.Timber

/**
 * Provisions Android host CJK fonts into Wine prefixes and configures Wine `FontSubstitutes`
 * plus `FontLink\SystemLink` registry keys so Japanese and Chinese Visual Novels (such as
 * Senren*Banka and ATRI) render crisp text without square tofu (`□□□`) placeholders.
 */
class GalgameCjkFontFix(
    private val systemFontDirs: List<File> = DEFAULT_ANDROID_FONT_DIRS,
    private val winePrefixResolver: (Context, Container) -> List<File> = ::resolveWinePrefixes,
) : GameFix {

    override fun apply(
        context: Context,
        gameId: String,
        installPath: String,
        installPathWindows: String,
        container: Container,
    ): Boolean {
        val discoveredFonts = discoverHostCjkFonts(systemFontDirs)
        if (discoveredFonts.isEmpty()) {
            Timber.tag(TAG).w("No host CJK fonts found in %s for game %s", systemFontDirs, gameId)
            return false
        }

        val prefixes = winePrefixResolver(context, container)
        if (prefixes.isEmpty()) {
            Timber.tag(TAG).w("No Wine prefix found yet for game %s; CJK fonts will retry on next boot", gameId)
            return false
        }

        var appliedAny = false
        val primaryFont = discoveredFonts.first()
        for (prefix in prefixes) {
            val linked = provisionFontsIntoPrefix(prefix, discoveredFonts)
            val regUpdated = updateSystemRegistry(prefix, primaryFont)
            if (linked || regUpdated) {
                appliedAny = true
            }
        }
        Timber.tag(TAG).i(
            "CJK font provisioning for game %s: primary=%s prefixes=%d applied=%b",
            gameId,
            primaryFont.targetFileName,
            prefixes.size,
            appliedAny,
        )
        return appliedAny
    }

    internal data class HostCjkFont(
        val sourceFile: File,
        val targetFileName: String,
        val familyName: String,
        val registryDisplayName: String,
    )

    internal fun discoverHostCjkFonts(fontDirs: List<File>): List<HostCjkFont> {
        val results = mutableListOf<HostCjkFont>()
        val seenTargets = mutableSetOf<String>()

        for (candidate in CANDIDATE_FONTS) {
            for (dir in fontDirs) {
                if (!dir.isDirectory) continue
                val file = File(dir, candidate.sourceFileName)
                if (file.isFile && file.length() > 0L && seenTargets.add(candidate.targetFileName)) {
                    results.add(
                        HostCjkFont(
                            sourceFile = file,
                            targetFileName = candidate.targetFileName,
                            familyName = candidate.familyName,
                            registryDisplayName = candidate.registryDisplayName,
                        ),
                    )
                    break
                }
            }
        }

        // Generic fallback: pick any CJK/Han/Fallback .ttc/.ttf/.otf in host font dirs.
        if (results.isEmpty()) {
            for (dir in fontDirs) {
                val files = dir.listFiles() ?: continue
                val fallback = files.firstOrNull { f ->
                    val n = f.name.lowercase()
                    f.isFile && f.length() > 0L &&
                        (n.endsWith(".ttc") || n.endsWith(".ttf") || n.endsWith(".otf")) &&
                        (n.contains("cjk") || n.contains("han") || n.contains("fallback") || n.contains("hei") || n.contains("sc"))
                }
                if (fallback != null) {
                    results.add(
                        HostCjkFont(
                            sourceFile = fallback,
                            targetFileName = fallback.name,
                            familyName = "Noto Sans CJK SC",
                            registryDisplayName = "Noto Sans CJK SC (TrueType)",
                        ),
                    )
                    break
                }
            }
        }
        return results
    }

    private fun provisionFontsIntoPrefix(prefixDir: File, fonts: List<HostCjkFont>): Boolean {
        val fontsDir = File(prefixDir, "drive_c/windows/Fonts")
        if (!fontsDir.exists() && !fontsDir.mkdirs()) {
            return false
        }
        var changed = false
        for (font in fonts) {
            val target = File(fontsDir, font.targetFileName)
            val alreadyReadable = target.exists() && target.length() > 0L && Files.isReadable(target.toPath())
            if (alreadyReadable) {
                changed = true
                continue
            }
            // Sandboxes (including HarmonyOS Android containers & hardened SELinux profiles) may forbid
            // symlink() or block cross-mount symlink reads; try symlink first, verify readability, and
            // immediately fall back to a full copy inside the Wine prefix if needed.
            val linked = try {
                if (Files.isSymbolicLink(target.toPath()) || target.exists()) {
                    Files.deleteIfExists(target.toPath())
                }
                Files.createSymbolicLink(target.toPath(), font.sourceFile.toPath())
                Files.isReadable(target.toPath()) && target.length() > 0L
            } catch (_: Exception) {
                false
            }
            if (linked) {
                changed = true
            } else {
                try {
                    Files.deleteIfExists(target.toPath())
                    font.sourceFile.copyTo(target, overwrite = true)
                    changed = true
                } catch (e: Exception) {
                    Timber.tag(TAG).w(e, "Failed to stage CJK font %s into %s", font.sourceFile, target)
                }
            }
        }
        return changed
    }

    private fun updateSystemRegistry(prefixDir: File, primaryFont: HostCjkFont): Boolean {
        val systemRegFile = File(prefixDir, "system.reg")
        if (!systemRegFile.isFile) {
            return false
        }
        return try {
            WineRegistryEditor(systemRegFile).use { editor ->
                editor.setCreateKeyIfNotExist(true)

                // 1. Register the staged CJK font file in Windows NT Fonts table.
                editor.setStringValue(
                    KEY_NT_FONTS,
                    primaryFont.registryDisplayName,
                    primaryFont.targetFileName,
                )

                // 2. Map classic Japanese & Chinese Galgame GDI font names to the staged CJK face.
                for (alias in CJK_FONT_SUBSTITUTE_ALIASES) {
                    val existing = editor.getStringValue(KEY_FONT_SUBSTITUTES, alias, null)
                    if (existing.isNullOrEmpty()) {
                        editor.setStringValue(KEY_FONT_SUBSTITUTES, alias, primaryFont.familyName)
                    }
                }

                // 3. Configure SystemLink fallbacks so mixed Latin + CJK dialogs never show tofu boxes.
                val linkEntry = "${primaryFont.targetFileName},${primaryFont.familyName}"
                for (baseFont in SYSTEM_LINK_BASE_FONTS) {
                    val existing = editor.getStringValue(KEY_FONT_SYSTEM_LINK, baseFont, null)
                    if (existing.isNullOrEmpty()) {
                        editor.setStringValue(KEY_FONT_SYSTEM_LINK, baseFont, linkEntry)
                    }
                }
            }
            true
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Failed to update CJK font registry in %s", systemRegFile)
            false
        }
    }

    private data class CandidateFont(
        val sourceFileName: String,
        val targetFileName: String,
        val familyName: String,
        val registryDisplayName: String,
    )

    companion object {
        private const val TAG = "GalDeckFonts"

        internal const val KEY_NT_FONTS = "Software\\Microsoft\\Windows NT\\CurrentVersion\\Fonts"
        internal const val KEY_FONT_SUBSTITUTES = "Software\\Microsoft\\Windows NT\\CurrentVersion\\FontSubstitutes"
        internal const val KEY_FONT_SYSTEM_LINK = "Software\\Microsoft\\Windows NT\\CurrentVersion\\FontLink\\SystemLink"

        private val DEFAULT_ANDROID_FONT_DIRS = listOf(
            File("/system/fonts"),
            File("/product/fonts"),
            File("/system_ext/fonts"),
        )

        private val CANDIDATE_FONTS = listOf(
            CandidateFont(
                sourceFileName = "NotoSansCJK-Regular.ttc",
                targetFileName = "NotoSansCJK-Regular.ttc",
                familyName = "Noto Sans CJK SC",
                registryDisplayName = "Noto Sans CJK SC (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "NotoSerifCJK-Regular.ttc",
                targetFileName = "NotoSerifCJK-Regular.ttc",
                familyName = "Noto Serif CJK SC",
                registryDisplayName = "Noto Serif CJK SC (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "DroidSansFallback.ttf",
                targetFileName = "DroidSansFallback.ttf",
                familyName = "Droid Sans Fallback",
                registryDisplayName = "Droid Sans Fallback (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "HarmonyOS_Sans_SC.ttf",
                targetFileName = "HarmonyOS_Sans_SC.ttf",
                familyName = "HarmonyOS Sans SC",
                registryDisplayName = "HarmonyOS Sans SC (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "HwChinese-Medium.ttf",
                targetFileName = "HwChinese-Medium.ttf",
                familyName = "HarmonyOS Sans SC",
                registryDisplayName = "HwChinese Medium (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "DroidSansChinese.ttf",
                targetFileName = "DroidSansChinese.ttf",
                familyName = "Droid Sans Chinese",
                registryDisplayName = "Droid Sans Chinese (TrueType)",
            ),
            CandidateFont(
                sourceFileName = "MiSansVF.ttf",
                targetFileName = "MiSansVF.ttf",
                familyName = "MiSans",
                registryDisplayName = "MiSans (TrueType)",
            ),
        )

        internal val CJK_FONT_SUBSTITUTE_ALIASES = listOf(
            "MS Gothic",
            "MS PGothic",
            "MS UI Gothic",
            "MS Mincho",
            "MS PMincho",
            "Meiryo",
            "Meiryo UI",
            "Yu Gothic",
            "Yu Gothic UI",
            "SimSun",
            "NSimSun",
            "SimHei",
            "Microsoft YaHei",
            "Microsoft YaHei UI",
            "PMingLiU",
            "MingLiU",
            "MS Shell Dlg",
            "MS Shell Dlg 2",
        )

        internal val SYSTEM_LINK_BASE_FONTS = listOf(
            "Tahoma",
            "Segoe UI",
            "Microsoft Sans Serif",
            "Arial",
            "MS Gothic",
            "MS UI Gothic",
            "SimSun",
            "Microsoft YaHei",
        )

        private fun resolveWinePrefixes(context: Context, container: Container): List<File> {
            val result = linkedSetOf<File>()
            runCatching { container.rootDir }
                .getOrNull()
                ?.let { root ->
                    val perContainerPrefix = File(root, ".wine")
                    if (perContainerPrefix.isDirectory) {
                        result.add(perContainerPrefix)
                    }
                }
            runCatching { ImageFs.find(context).wineprefix }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?.let { sharedPrefixPath ->
                    val sharedPrefix = File(sharedPrefixPath)
                    if (sharedPrefix.isDirectory) {
                        result.add(sharedPrefix)
                    }
                }
            return result.toList()
        }
    }
}
