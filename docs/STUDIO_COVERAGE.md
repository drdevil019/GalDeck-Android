# GalDeck 厂牌兼容矩阵（v0.3.0：14 大阵营 / 20+ 日系名社 / 127 款核验 Steam 作品）

本清单中**全部 127 个 Steam AppID 均于 2026-12-31 通过 Valve 官方 Steam Store API 实测核验**，并在 [GalgameCatalog.kt](../app/src/main/java/app/gamenative/galgame/GalgameCatalog.kt) 与 [GameFixesRegistry.kt](../app/src/main/java/app/gamenative/gamefixes/GameFixesRegistry.kt) 中全自动注册。

对于**未上架 Steam 的日版实体/DLsite/未来新作**（如《天使☆騒々 RE-BOOT!》《Limelight Lemonade Jam》《Angel Beats! -1st beat-》《anemoi》《樱之诗》《天津罪》等），`GalgameEngineDetector` 会在加载目录时自动扫描 **12 类主流引擎指纹**（`.xp3`+PSB、`SiglusEngine.exe`、`SCRIPT.PAK`、`RealLive.exe`、`.pfs`、`scene*.int`/`cs2.exe`、`BGI.exe`/`sysgrp.arc`、`.cpz`/`.ps3`、`.ypf`、`c0data.mpk`/`script.mpk`、`.rpa`），零配置自动下发对应 Wine 组件、CJK 字体与光学触控 HUD。

---

## 一、覆盖总览（14 大厂牌阵营）

| # | 厂牌阵营 | Steam 核验数 | 底层引擎 | 光学主题色 (`DESIGN.md`) | 代表作品 |
| :---: | :--- | :---: | :--- | :--- | :--- |
| 1 | **柚子社 (YUZUSOFT / YUZUSOFTSOUR)** | **6 / 6** | `KrkrZ` | 樱花粉 `#FF6B9E` | **千恋\*万花 (Unit 0)**、魔女的夜宴、RIDDLE JOKER、星光咖啡馆、DRACU-RIOT!、PARQUET |
| 2 | **Key 社 (VISUAL ARTS / Key)** | **19 / 19** | `Siglus` / `Luca` / `RealLive` | 星光蓝 `#48BFE3` | CLANNAD、Little Busters!、Summer Pockets & RB、Rewrite+、Kanon、AIR、星之梦三版、星之终途、虹彩都市 |
| 3 | **Frontwing × 枕社 / KeroQ** | **16** | `KrkrZ` / `CatSys2` / `BGI` | 深海星光 `#38BDF8` | **ATRI (Unit 1)**、GINKA、灰色三部曲、灰色幻影扳机 Vol.1–8、Hatsumira、美好的每一天(素晴日) |
| 4 | **PALETTE / 调色板** | **7 / 7** | `KrkrZ` | 幻紫 `#9D7BFF` | 9-nine- 全四章 + NewEpisode、纯白交响曲 HD & 纱凪线 |
| 5 | **Madosoft / 窗社** | **5 / 5** | `Artemis` | 莓果粉 `#F472B6` | 常轨脱离Creative、任性High-Spec & OC、树莓立方体、Select Oblige |
| 6 | **SAGA PLANETS** | **4 / 4** | `KrkrZ` | 琥珀金 `#FBBF24` | 金色ラブリッチェ & Golden Time、初雪樱、AMBITIOUS MISSION |
| 7 | **NEKO WORKs** | **7 / 7** | `KrkrZ` | 焦糖橙 `#FB923C` | NEKOPARA Vol.0–4、Extra、After 全系列 |
| 8 | **SMEE / ASa Project / HOOKSOFT** | **9** | `KrkrZ` / `VN` | 甜珊瑚 `#FF85A1` | Making\*Lovers、Fureraba、Sugar\*Style、恋爱我就借走了、三角恋爱、脚踏两条船恋爱、恋爱大逃杀、IxSHE Tell |
| 9 | **Purple Software / 紫社** | **5 / 5** | `CMVS` | 皇家紫 `#A855F7` | ChronoClock、久那土国记、青鸟(Aoi Tori)、HAPYMAHER & FD |
| 10 | **Lose / Sprite / FAVORITE / Whirlpool** | **12** | `KrkrZ` / `Unity` / `Siglus` / `YU-RIS` | 翠绿 `#34D399` | 爱上火车 & Last Run!!、苍之彼方的四重奏 (+EXTRA1/2)、星空记忆双HD、五彩斑斓的世界、猫忍之心 1–3 |
| 11 | **TYPE-MOON / 型月** | **3 / 3** | `VN (Remaster)` | 星耀蓝 `#60A5FA` | Fate/stay night REMASTERED、Fate/hollow ataraxia REMASTERED、魔法使之夜 |
| 12 | **MAGES. / 科学ADV** | **10 / 10** | `MAGES` | 世界线青 `#22D3EE` | STEINS;GATE 全五作、CHAOS;HEAD NOAH、CHAOS;CHILD、ROBOTICS;NOTES ELITE/DaSH、ANONYMOUS;CODE |
| 13 | **AQUAPLUS / Innocent Grey / Nitroplus** | **10** | `VN` | 绯红 `#F43F5E` | 白色相簿、传颂之物三部曲、壳/虚/天之少女、CARTAGRA、沙耶之歌、君与彼女与彼女之恋 |
| 14 | **精选名作 & 独立视觉小说** | **14** | `KrkrZ` / `Unity` / `Ren'Py` / `VN` | 电光紫 `#7C5CFF` | 拔作岛 1–2、马尔科与银河龙、樱之杜†净梦者 1–2、淑女同萌、恋爱甜品屋 1–2、Trinoline、寒蝉、海猫、DDLC |
| **合计** | **14 大厂牌阵营（20+ 品牌）** | **127** | **14 套 VN 引擎** | **动态氛围取色** | **全部自动绑定 CJK 字体、DirectShow/GStreamer 播片、GPU 安全档位与光学 HUD** |

---

## 二、引擎级自动调优策略（14 套引擎）

| 引擎枚举 | 典型厂商 | 自动开启关键 `wincomponents` | 渲染与媒体策略 |
| :--- | :--- | :--- | :--- |
| `KIRIKIRI_Z` / `KIRIKIRI_2` | 柚子社、Frontwing (ATRI/GINKA)、Palette、SAGA PLANETS、NEKO WORKs、ASa、Lose | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1,vcrun2022=1` | `PROTON_MEDIA_USE_GST=1` + 华为/非骁龙安全 DXVK + CJK 字体链接 |
| `SIGLUS` | Key 社经典 HD、FAVORITE | `direct3d=1,directsound=1,directmusic=1,directshow=1,wmdecoder=1,xaudio=1,vcrun2008/2010/2013=1` | 解决 WMV/OMV 播片黑屏与 `XAudio2` / `d3dx9` 报错 |
| `LUCA_SYSTEM` | Key 社新世代 / Prototype HD | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,xaudio=1,vcrun2022=1` | 全高清稳定运行 + 安全 DXVK |
| `REALLIVE` | Key 社早期原版 (`planetarian`) | `direct3d=1,ddraw=1,directsound=1,directmusic=1,directshow=1,wmdecoder=1,vcrun2008=1` | **自动切换 `wined3d`** 规避 DirectDraw 闪烁 |
| `ARTEMIS` | Madosoft（窗社全系） | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1,vcrun2022=1` | `.pfs` 自动识别 + GStreamer 播片 |
| `CATSYSTEM2` | Frontwing（灰色全系 / Hatsumira） | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1` | `scene*.int` / `cs2.exe` 自动识别 |
| `BGI_ETHORNELL` | KeroQ / 枕社（素晴日） | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1` | `BGI.exe` / `sysgrp.arc` 自动识别 |
| `CMVS` | Purple Software（紫社全系） | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1,vcrun2022=1` | `.cpz` / `.ps3` 自动识别 |
| `YU_RIS` | Whirlpool（猫忍之心等） | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,vcrun2010=1` | `.ypf` / `yuris.exe` 自动识别 |
| `MAGES_ENGINE` | MAGES. / 科学 ADV 全系 | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,xaudio=1,vcrun2013=1,vcrun2022=1` | `.mpk` 自动识别 + MP4/DirectShow 播片修复 |
| `UNITY_VN` | Sprite（苍彼 Steam）、寒蝉等 | `direct3d=1,directsound=1,directshow=1,vcrun2022=1` | 跳过老旧 D3D9 强限，走现代渲染路径 |
| `RENPY` | 独立视觉小说（DDLC 等） | `directsound=1` | 轻量原生 OpenGL/DirectSound 路径 |
| `GENERIC_VN` | TYPE-MOON、AQUAPLUS、Innocent Grey、Nitroplus、SMEE、Qruppo | `direct3d=1,directsound=1,directshow=1,wmdecoder=1,xaudio=1,vcrun2010=1,vcrun2022=1` | 商业重制/自研壳通用全兼容预设 |

---

## 三、完整核验 AppID 速查（按阵营）

- **柚子社 (6)**：`1144400`、`888790`、`1277930`、`1829980`、`1340140`、`1662840`
- **Key 社 (19)**：`324160`、`420100`、`462990`、`635940`、`316720`、`623080`、`2983350`、`421660`、`2699690`、`897220`、`3418570`、`1680000`、`1856600`、`1811500`、`2510770`、`2983260`、`2850310`、`2983250`、`4838120`
- **Frontwing × 枕社 / KeroQ (16)**：`1230140`、`2536840`、`345610`、`345620`、`345630`、`606510`、`606520`、`658530`、`761670`、`871280`、`1039960`、`1039970`、`1292770`、`1869980`、`1783190`、`658620`
- **PALETTE (7)**：`976390`、`1033420`、`1142830`、`1424660`、`1890120`、`2737970`、`2737980`
- **Madosoft / 窗社 (5)**：`1604380`、`575480`、`3943440`、`2001970`、`2947250`
- **SAGA PLANETS (4)**：`1277940`、`1985260`、`3171460`、`4391130`
- **NEKO WORKs (7)**：`385800`、`333600`、`420110`、`602520`、`1406990`、`899970`、`3655150`
- **SMEE / ASa / HOOKSOFT (9)**：`1200720`、`3143290`、`822760`、`1540220`、`1662850`、`1009450`、`3113990`、`2122430`、`1340120`
- **Purple Software / 紫社 (5)**：`539660`、`1934910`、`2741260`、`4713890`、`4713900`
- **Lose / Sprite / FAVORITE / Whirlpool (12)**：`714800`、`1434480`、`1044620`、`1340130`、`2206340`、`715580`、`2138000`、`2591380`、`407310`、`828580`、`1027130`、`1129250`
- **TYPE-MOON (3)**：`2396980`、`2396990`、`2052410`
- **MAGES. / 科学ADV (10)**：`412830`、`825630`、`819030`、`970560`、`930910`、`1961950`、`970570`、`1111380`、`1111390`、`2291020`
- **AQUAPLUS / Innocent Grey / Nitroplus (10)**：`2432110`、`1151450`、`1149550`、`1151440`、`2258770`、`2712550`、`3296790`、`4290390`、`702050`、`1293820`
- **精选名作 & 独立 VN (14)**：`2399220`、`2614070`、`1202540`、`749520`、`983150`、`1751630`、`1025070`、`891510`、`1419480`、`965010`、`984600`、`310360`、`406550`、`698780`
