# GalDeck 厂牌兼容矩阵（v0.2.0：柚子社 & Key 社全覆盖）

本清单中所有 Steam AppID 均于 2026-12-31 通过 Valve 官方 Steam Store API 实测核验。除内置 25+ 款两社全量 Steam 作品的精准调优外，对于**未上架 Steam 的旧作/日版盒装版/未来新作**（如《天使☆騒々 RE-BOOT!》《Limelight Lemonade Jam》《Angel Beats! -1st beat-》《anemoi》《Prima Doll》），GalDeck 均可通过 `GalgameEngineDetector` 扫描安装目录自动识别底层引擎并套用完全一致的容器与组件预设。

---

## 一、柚子社（YUZUSOFT / YUZUSOFTSOUR）— 全量 Steam 作品（6/6）

**统一技术内核**：32 位 Windows **KiriKiri Z (`KrkrZ`)** + 加密 `.xp3` + M2 闭源 PSB/E-mote (`PSBFile.dll` / `emotedriver.dll`) + `krmovie.dll`。
**GalDeck 自动下发配置**：`directshow=1,wmdecoder=1,direct3d=1,directsound=1,vcrun2010=1,vcrun2022=1` + `gstreamerWorkaround=true` + `PROTON_MEDIA_USE_GST=1` + CJK 字体链接/注册表防乱码 + 1280×720 直触手势。

| Steam AppID | 作品名 | 引擎 | 分级 / 备注 |
| :--- | :--- | :--- | :--- |
| **`1144400`** | **千恋\*万花** (`Senren*Banka`) | `KIRIKIRI_Z` | **Unit 0 最基础验收单元** |
| **`888790`** | **魔女的夜宴** (`Sabbat of the Witch`) | `KIRIKIRI_Z` | 柚子社全覆盖 |
| **`1277930`** | **RIDDLE JOKER** | `KIRIKIRI_Z` | 柚子社全覆盖 |
| **`1829980`** | **星光咖啡馆与死神之蝶** (`Café Stella`) | `KIRIKIRI_Z` | 柚子社全覆盖 |
| **`1340140`** | **DRACU-RIOT!** | `KIRIKIRI_Z` | 柚子社 2026 Steam 重制全覆盖 |
| **`1662840`** | **PARQUET** (`YUZUSOFTSOUR`) | `KIRIKIRI_Z` | 柚子社全龄子品牌全覆盖 |
| *自动特征兜底* | *天使☆騒々 RE-BOOT! / 天神乱漫 / Noble☆Works / 夏空彼方 / Limelight Lemonade Jam* | `KIRIKIRI_Z` / `KIRIKIRI_2` | 导入自定义 PC 目录后扫描 `.xp3` + `PSBFile.dll`/`krmovie.dll` 自动生效 |

---

## 二、Key 社（VISUAL ARTS / Key）— 全量 Steam 视觉小说（19/19）

Key 社横跨三代商业引擎，GalDeck 针对每一代引擎分别下发专属组件与图形策略：
- **`SiglusEngine`**：自动开启 `directshow=1,wmdecoder=1,direct3d=1,directsound=1,directmusic=1,xaudio=1,vcrun2008=1,vcrun2010=1,vcrun2013=1` + `PROTON_MEDIA_USE_GST=1`，解决 WMV/OMV OP 动画卡黑屏与 `d3dx9` / `XAudio2` 报错。
- **`LucaSystem`**：自动开启 `directshow=1,wmdecoder=1,direct3d=1,directsound=1,xaudio=1,vcrun2022=1` + `PROTON_MEDIA_USE_GST=1` + 华为/非骁龙 GPU 安全 DXVK。
- **`RealLive`（经典旧作）**：自动切换 `dxwrapper = wined3d` 并开启 `ddraw=1,directshow=1,wmdecoder=1,directmusic=1,vcrun2008=1`，规避老旧 DirectDraw/D3D7 在现代 DXVK 下的花屏与闪烁。

| Steam AppID | 作品名 | 引擎 | 备注 |
| :--- | :--- | :--- | :--- |
| **`324160`** | **CLANNAD** | `SIGLUS` | Steam HD 官中/英/日版 |
| **`420100`** | **CLANNAD Side Stories**（番外篇） | `SIGLUS` | 16 篇短篇集 |
| **`462990`** | **Tomoyo After ~It's a Wonderful Life~**（智代 After） | `SIGLUS` | 默认 `english`，支持 CJK 补丁 |
| **`635940`** | **Little Busters! English Edition**（小小克星） | `SIGLUS` | 含全语音与小游戏 |
| **`316720`** | **planetarian ~the reverie of a little planet~**（星之梦原版） | `REALLIVE` | 自动切 `wined3d` + `ddraw=1` |
| **`623080`** | **planetarian HD**（星之梦 HD） | `SIGLUS` | HD 重制版 |
| **`2983350`** | **planetarian ~Snow Globe~**（星之梦～雪圈球～） | `LUCA_SYSTEM` | 2025 Steam 版 |
| **`421660`** | **Harmonia**（原版） | `SIGLUS` | 原版 |
| **`2699690`** | **Harmonia Full HD Edition** | `LUCA_SYSTEM` | 2024 Full HD 版 |
| **`897220`** | **Summer Pockets** | `SIGLUS` | 原版 |
| **`3418570`** | **Summer Pockets REFLECTION BLUE** | `LUCA_SYSTEM` | 2025 Steam 完整加强版 |
| **`1680000`** | **Rewrite+** | `SIGLUS` | 含战斗/地图小游戏 |
| **`1856600`** | **Rewrite Harvest festa!** | `SIGLUS` | 2025 Steam FD |
| **`1811500`** | **LOOPERS** | `LUCA_SYSTEM` | 龙骑士07 剧本短篇 |
| **`2510770`** | **星之终途** (`Stella of The End`) | `LUCA_SYSTEM` | 田中罗密欧 剧本 |
| **`2983260`** | **LUNARiA -Virtualized Moonchild-** | `LUCA_SYSTEM` | 2024 Steam 版 |
| **`2850310`** | **Kanon**（Steam HD） | `LUCA_SYSTEM` | 2024 HD 全语音版 |
| **`2983250`** | **AIR**（Steam HD） | `LUCA_SYSTEM` | 2025 HD 全语音版 |
| **`4838120`** | **KOUSAI TOSHI**（虹彩都市） | `LUCA_SYSTEM` | Key 新作预置适配 |
| *自动特征兜底* | *Angel Beats! -1st beat- / Kud Wafter / anemoi / Prima Doll / 经典盒装 RealLive 版* | `SIGLUS` / `LUCA_SYSTEM` / `REALLIVE` | 扫描 `SiglusEngine.exe` / `Scene.pck` / `SCRIPT.PAK`+`SYSTEM.PAK` / `RealLive.exe`+`SEEN.TXT` 自动生效 |

---

## 三、跨厂牌可行性验证单元

| Steam AppID | 作品名 | 厂牌 | 引擎 | 分级 |
| :--- | :--- | :--- | :--- | :--- |
| **`1230140`** | **亚托莉 -My Dear Moments-** (`ATRI`) | Frontwing × Makura | `KIRIKIRI_Z` | **Unit 1 通用可行性验证单元** |
| **`333600`** | **NEKOPARA Vol. 1** | NEKO WORKs | `KIRIKIRI_Z` | 参考支持 |
| **`698780`** | **Doki Doki Literature Club!** | Team Salvato | `RENPY` | Ren'Py 引擎参考支持 |

---

## 四、后续厂牌扩展规划（Roadmap）

完成柚子社与 Key 社覆盖后，可沿用同一套 `GalgameCatalog` + `GalgameEngine` 机制快速横向扩展：
1. **Artemis Engine 阵营**：Palette（《9-nine-》全四作+新章）、Madosoft（《常轨脱离》）、Frontwing（《GINKA》）；
2. **CatSystem2 / BGI / Yu-Ris 阵营**：Frontwing（《灰色》三部曲）、August / 枕社 / Whirlpool / SMEE / HOOKSOFT（NekoNyan / HIKARI FIELD 发行目录）；
3. **MAGES. / 5pb. 科学 ADV 阵营**：《命运石之门》系列。
