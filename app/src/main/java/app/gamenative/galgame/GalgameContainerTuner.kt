package app.gamenative.galgame

import android.content.Context
import app.gamenative.data.GameSource
import app.gamenative.data.TouchGestureConfig
import app.gamenative.gamefixes.GameFix
import com.winlator.box86_64.Box86_64Preset
import com.winlator.container.Container
import com.winlator.container.ContainerData
import com.winlator.core.KeyValueSet
import com.winlator.core.envvars.EnvVars
import com.winlator.fexcore.FEXCorePreset
import timber.log.Timber

/**
 * Applies Visual Novel / Galgame-tuned defaults to new and existing Wine containers without
 * clobbering settings explicitly customized by the player.
 */
object GalgameContainerTuner {
    private const val TAG = "GalDeckTuner"
    const val EXTRA_GALDECK_ENGINE = "galdeck_engine"
    const val EXTRA_GALDECK_STUDIO = "galdeck_studio"
    const val EXTRA_GALDECK_TIER = "galdeck_tier"
    const val EXTRA_GALDECK_GPU_TIER = "galdeck_gpu_tier"
    const val EXTRA_GALDECK_PRESET_APPLIED = "galdeck_preset_applied"

    /**
     * One-hand and two-hand friendly gesture profile for Visual Novels:
     * - Single tap: Left-click (advance text / pick choices / click UI)
     * - Two-finger tap: Right-click (open game menu / hide dialogue box in KrkrZ)
     * - Long press (350ms): Right-click (one-handed menu / hide dialogue)
     * - Pinch: Mouse scroll wheel (open Backlog / History)
     * - Three-finger tap: Soft keyboard
     * - Three-finger hold: ESC
     */
    fun vnDefaultGestures(): TouchGestureConfig = TouchGestureConfig(
        tapEnabled = true,
        tapAction = TouchGestureConfig.ACTION_LEFT_CLICK,
        dragEnabled = true,
        dragAction = TouchGestureConfig.PAN_LEFT_CLICK_DRAG,
        longPressEnabled = true,
        longPressAction = TouchGestureConfig.ACTION_RIGHT_CLICK,
        longPressMouseBehavior = TouchGestureConfig.MOUSE_BEHAVIOR_CLICK,
        longPressDelay = 350,
        doubleTapEnabled = true,
        twoFingerDragEnabled = false,
        pinchEnabled = true,
        pinchAction = TouchGestureConfig.ZOOM_SCROLL_WHEEL,
        twoFingerTapEnabled = true,
        twoFingerTapAction = TouchGestureConfig.ACTION_RIGHT_CLICK,
        twoFingerHoldEnabled = false,
        threeFingerTapEnabled = true,
        threeFingerTapAction = TouchGestureConfig.ACTION_SHOW_KEYBOARD,
        threeFingerDragEnabled = false,
        threeFingerHoldEnabled = true,
        threeFingerHoldAction = TouchGestureConfig.ACTION_KEY_ESC,
        showClickHighlight = false,
        showCursorInTouchscreenMode = false,
    )

    /**
     * Called when creating a new container in [app.gamenative.utils.ContainerUtils].
     * Returns an updated [ContainerData] when the title matches a known or detected Galgame,
     * applying Huawei Maleoon / Kirin Mali / Adreno GPU-safe DXVK & ARM64EC Wine presets.
     */
    fun applyDefaultsIfGalgame(
        gameSource: GameSource,
        gameId: String?,
        installDirPath: String?,
        containerData: ContainerData,
        gpuProfile: GalgameGpuProfile? = null,
    ): ContainerData {
        val profile = GalgameCatalog.resolveProfile(gameSource, gameId, installDirPath) ?: return containerData
        return applyProfileToContainerData(profile, containerData, gpuProfile)
    }

    internal fun applyProfileToContainerData(
        profile: GalgameProfile,
        containerData: ContainerData,
        gpuProfile: GalgameGpuProfile? = null,
    ): ContainerData {
        val envVars = EnvVars(containerData.envVars)
        for ((k, v) in profile.extraEnvVars) {
            if (!envVars.has(k)) {
                envVars.put(k, v)
            }
        }
        // Always ensure both LANG and LC_ALL are populated together (musl/Wine drops CJK strings if either is missing).
        if (!envVars.has("LANG")) {
            envVars.put("LANG", if (profile.preferredLocale.startsWith("zh_CN")) "zh_CN.UTF-8" else "en_US.UTF-8")
        }
        if (!envVars.has("LC_ALL")) {
            envVars.put("LC_ALL", profile.preferredLocale)
        }
        gpuProfile?.extraEnvVars?.forEach { (k, v) ->
            if (!envVars.has(k)) {
                envVars.put(k, v)
            }
        }

        val resolvedDxWrapper = if (profile.engine.preferWineD3dForLegacyDDraw) {
            "wined3d"
        } else {
            containerData.dxwrapper
        }

        val resolvedDxWrapperConfig = if (gpuProfile != null &&
            !profile.engine.preferWineD3dForLegacyDDraw &&
            (resolvedDxWrapper.equals("dxvk", ignoreCase = true) || resolvedDxWrapper.isBlank()) &&
            (profile.engine.preferSafeD3d9 || GalgameHardwareAdvisor.isNonAdrenoUnsafeForDxvk3(gpuProfile.tier))
        ) {
            GalgameHardwareAdvisor.buildSafeDxvkConfig(gpuProfile, containerData.dxwrapperConfig)
        } else {
            containerData.dxwrapperConfig
        }

        val mergedWinComponents = mergeWinComponents(
            existing = containerData.wincomponents,
            required = profile.engine.requiredWinComponents,
        )

        Timber.tag(TAG).i(
            "Tuning new container for Galgame '%s' (studio=%s, engine=%s, tier=%s, screen=%s, gpu=%s)",
            profile.title,
            profile.studio.name,
            profile.engine.name,
            profile.verificationTier.name,
            profile.screenSize,
            gpuProfile?.tier?.shortLabel ?: "default",
        )
        val resolvedLanguage = if (containerData.language.isBlank() || containerData.language.equals("english", ignoreCase = true)) {
            profile.preferredSteamLanguage
        } else {
            containerData.language
        }
        return containerData.copy(
            screenSize = profile.screenSize,
            envVars = envVars.toString(),
            dxwrapper = resolvedDxWrapper,
            dxwrapperConfig = resolvedDxWrapperConfig,
            wincomponents = mergedWinComponents,
            language = resolvedLanguage,
            wow64Mode = true,
            steamType = Container.STEAM_TYPE_HEADLESS,
            box64Preset = Box86_64Preset.COMPATIBILITY,
            fexcorePreset = FEXCorePreset.INTERMEDIATE,
            strictShaderMath = true,
            csmt = true,
            offScreenRenderingMode = "fbo",
            touchscreenMode = profile.enableTouchscreenMode,
            gestureConfig = vnDefaultGestures().toJson(),
        )
    }

    /**
     * Merges required engine wincomponents (e.g. `directshow=1`, `wmdecoder=1`, `xaudio=1`, `ddraw=1`)
     * into Winlator's comma-separated `wincomponents` string.
     */
    fun mergeWinComponents(existing: String?, required: Map<String, String>): String {
        val base = if (existing.isNullOrBlank()) Container.DEFAULT_WINCOMPONENTS else existing
        if (required.isEmpty()) return base
        val kvs = KeyValueSet(base)
        for ((name, value) in required) {
            kvs.put(name, value)
        }
        return kvs.toString()
    }

    /**
     * Ensures runtime flags (`gstreamerWorkaround`, `LC_ALL`, `touchscreenMode`, and GalDeck metadata)
     * are initialized once on the live [Container] without overriding subsequent user changes.
     */
    fun ensureRuntimeContainerTuning(
        container: Container,
        profile: GalgameProfile,
        gpuProfile: GalgameGpuProfile? = null,
    ): Boolean {
        return try {
            var changed = false

            if (container.getExtra(EXTRA_GALDECK_ENGINE).isEmpty()) {
                container.putExtra(EXTRA_GALDECK_ENGINE, profile.engine.name)
                changed = true
            }
            if (container.getExtra(EXTRA_GALDECK_STUDIO).isEmpty()) {
                container.putExtra(EXTRA_GALDECK_STUDIO, profile.studio.name)
                changed = true
            }
            if (container.getExtra(EXTRA_GALDECK_TIER).isEmpty()) {
                container.putExtra(EXTRA_GALDECK_TIER, profile.verificationTier.name)
                changed = true
            }
            if (gpuProfile != null && container.getExtra(EXTRA_GALDECK_GPU_TIER).isEmpty()) {
                container.putExtra(EXTRA_GALDECK_GPU_TIER, gpuProfile.tier.shortLabel)
                changed = true
            }

            val alreadyApplied = container.getExtra(EXTRA_GALDECK_PRESET_APPLIED) == "1"
            if (!alreadyApplied) {
                if (profile.enableGstreamerWorkaround && !container.isGstreamerWorkaround()) {
                    container.setGstreamerWorkaround(true)
                    changed = true
                }
                if (profile.engine.requiredWinComponents.isNotEmpty()) {
                    val merged = mergeWinComponents(container.winComponents, profile.engine.requiredWinComponents)
                    if (merged != container.winComponents) {
                        container.winComponents = merged
                        changed = true
                    }
                }
                if (profile.engine.preferWineD3dForLegacyDDraw && !container.dxWrapper.equals("wined3d", ignoreCase = true)) {
                    container.dxWrapper = "wined3d"
                    changed = true
                }
                if (profile.enableTouchscreenMode && !container.isTouchscreenMode()) {
                    container.setTouchscreenMode(true)
                    if (container.getGestureConfig().isNullOrBlank()) {
                        container.setGestureConfig(vnDefaultGestures().toJson())
                    }
                    changed = true
                }
                if (container.getLC_ALL().isNullOrBlank() || container.getLC_ALL() == "en_US.utf8") {
                    container.setLC_ALL(profile.preferredLocale)
                    changed = true
                }
                container.putExtra(EXTRA_GALDECK_PRESET_APPLIED, "1")
                changed = true
            }

            val envVars = EnvVars(container.envVars)
            var envChanged = false
            for ((k, v) in profile.extraEnvVars) {
                if (!envVars.has(k)) {
                    envVars.put(k, v)
                    envChanged = true
                }
            }
            if (!envVars.has("LANG")) {
                envVars.put("LANG", if (profile.preferredLocale.startsWith("zh_CN")) "zh_CN.UTF-8" else "en_US.UTF-8")
                envChanged = true
            }
            if (!envVars.has("LC_ALL")) {
                envVars.put("LC_ALL", profile.preferredLocale)
                envChanged = true
            }
            gpuProfile?.extraEnvVars?.forEach { (k, v) ->
                if (!envVars.has(k)) {
                    envVars.put(k, v)
                    envChanged = true
                }
            }
            if (envChanged) {
                container.envVars = envVars.toString()
                changed = true
            }

            if (changed) {
                container.saveData()
            }
            true
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Failed applying runtime container tuning for %s", profile.title)
            false
        }
    }
}

/**
 * Reusable [GameFix] binding a [GalgameProfile] to CJK font provisioning + container tuning.
 */
class GalgameProfileFix(
    private val profile: GalgameProfile,
    private val cjkFontFix: GameFix = GalgameCjkFontFix(),
) : GameFix {
    override fun apply(
        context: Context,
        gameId: String,
        installPath: String,
        installPathWindows: String,
        container: Container,
    ): Boolean {
        val gpuProfile = runCatching { GalgameHardwareAdvisor.classify(context) }.getOrNull()
        val tuned = GalgameContainerTuner.ensureRuntimeContainerTuning(container, profile, gpuProfile)
        val fontsOk = cjkFontFix.apply(context, gameId, installPath, installPathWindows, container)
        return tuned && fontsOk
    }
}
