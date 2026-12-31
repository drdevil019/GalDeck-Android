package app.gamenative.gamefixes

import app.gamenative.data.GameSource
import app.gamenative.galgame.GalgameCatalog
import app.gamenative.galgame.GalgameProfileFix

/**
 * Senren*Banka / 千恋＊万花 (Steam App ID 1144400) — GalDeck Baseline Unit (Unit 0).
 *
 * Engine: 32-bit Windows KiriKiri Z (KrkrZ) + encrypted `.xp3` + M2 PSB/E-mote (`PSBFile.dll`)
 * + `krmovie.dll` DirectShow OP playback + Steamworks Cloud saves.
 *
 * Fix strategy:
 * 1. Provision Android system CJK fonts into Wine `drive_c/windows/Fonts` and register
 *    `FontSubstitutes` + `FontLink\SystemLink` so Chinese & Japanese UI/dialogue never render tofu.
 * 2. Enable GStreamer workaround (`krmovie.dll`), `zh_CN.UTF-8` locale, conservative Box64/FEX
 *    stability flags, and direct VN touchscreen gestures.
 */
val STEAM_Fix_1144400: KeyedGameFix = KeyedCompositeGameFix(
    gameSource = GameSource.STEAM,
    gameId = GalgameCatalog.STEAM_APP_ID_SENREN_BANKA,
    fixes = listOf(
        GalgameProfileFix(
            requireNotNull(GalgameCatalog.findBySteamAppId(GalgameCatalog.STEAM_APP_ID_SENREN_BANKA)),
        ),
    ),
)
