package app.gamenative.gamefixes

import app.gamenative.data.GameSource
import app.gamenative.galgame.GalgameCatalog
import app.gamenative.galgame.GalgameProfileFix

/**
 * ATRI -My Dear Moments- / 亚托莉 (Steam App ID 1230140) — GalDeck Feasibility Validation Unit (Unit 1).
 *
 * Engine: 32-bit Windows KiriKiri Z (`KrkrZ 1.2.0.3`) + `.xp3` archives + M2 PSB (`.ks.scn`)
 * + Opus voice tracks + DirectShow OP/ED movies + Steamworks Cloud saves.
 *
 * Uses the exact same generic [GalgameProfileFix] pipeline as Unit 0 (Senren*Banka) with zero
 * game-specific hacks, validating cross-title generalizability of GalDeck's Proton-Wine pipeline.
 */
val STEAM_Fix_1230140: KeyedGameFix = KeyedCompositeGameFix(
    gameSource = GameSource.STEAM,
    gameId = GalgameCatalog.STEAM_APP_ID_ATRI,
    fixes = listOf(
        GalgameProfileFix(
            requireNotNull(GalgameCatalog.findBySteamAppId(GalgameCatalog.STEAM_APP_ID_ATRI)),
        ),
    ),
)
