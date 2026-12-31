# GalDeck Android (`v0.x` Experimental)

> **Steam Galgame / 视觉小说 Android 本地 Wine 容器客户端** — 采用「仿 DroidDeck Steam 掌机体验 + 成熟 Android Proton-Wine / Box64 / FEX 容器内核」路线，直接运行 Steam 正版直下的未修改 Windows Galgame 本体并支持 **Steam Cloud（UFS）双向云存档**。

[![Build & Release APK](https://github.com/drdevil019/GalDeck-Android/actions/workflows/build-apk-release.yml/badge.svg)](https://github.com/drdevil019/GalDeck-Android/actions/workflows/build-apk-release.yml)
![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(ARM64)-3DDC84)
![Runtime](https://img.shields.io/badge/Runtime-Proton--Wine%20%7C%20WoW64%20%7C%20Box64%20%7C%20FEX-FF6B9E)
![License](https://img.shields.io/badge/License-GPL--3.0-blue)

---

## 一、为什么选择 Wine 容器路线（而不是手机端逐个重写 Galgame 引擎）？

| 痛点 | 原生重写/移植引擎路线 | GalDeck（Proton-Wine + Box64/FEX 容器路线） |
| :--- | :--- | :--- |
| **Steam 正版未修改包（如《千恋\*万花》/《ATRI》）** | ❌ 卡在厂商 `.xp3` 加密 + M2 闭源 `PSBFile.dll` / `emoteplayer.dll` / `krmovie.dll`，必须依赖民间魔改补丁 | ✅ **直接运行原版 32 位 `.exe` 与全部 Windows 原生 DLL**，画面、动态立绘、配音、OP 视频、UI 100% 还原 PC |
| **跨作品与多引擎扩展** | ❌ KrkrZ / Artemis / Siglus / CatSystem2 / BGI / Unity 共 20+ 闭源引擎，逐一移植无底洞 | ✅ 一次打通通用底座，自动覆盖 Steam 绝大部分 Windows 2D 视觉小说 |
| **Steam Cloud 云存档 PC 互通** | ❌ 开源/自研引擎存档格式与 PC 原版不一致，易导致回传 PC 无法读档 | ✅ **100% 二进制原版存档直写**，手机与 PC 无缝接力 |

---

## 二、验证基准与多厂商全覆盖矩阵（v0.3.0：14 大阵营 / 127 款 Steam 作品）

1. **Unit 0（最基础单元）：《千恋\*万花》（Senren\*Banka，Steam AppID `1144400`）**
   - 柚子社 **32 位 KrkrZ + 加密 `.xp3` + M2 PSB/E-mote (`PSBFile.dll`) + `krmovie.dll`**。
2. **Unit 1（跨厂牌可行性验证单元）：《亚托莉 -My Dear Moments-》（ATRI，Steam AppID `1230140`）**
   - Frontwing × Makura **32 位 KrkrZ 1.2.0.3 + `.xp3` + M2 `.ks.scn` + Opus 语音 + DirectShow OP/ED**。
3. **14 大 Galgame 厂牌阵营 / 20+ 品牌全覆盖（127 款 Steam API 核验作品 + 14 套 VN 引擎）**：
   - **柚子社 (6/6)** · **Key 社 (19/19)** · **Frontwing × 枕社 / KeroQ (16)** · **PALETTE 调色板 (7/7：《9-nine-》全系 + 纯白交响曲 HD)** · **Madosoft 窗社 (5/5：`Artemis`)** · **SAGA PLANETS (4/4)** · **NEKO WORKs (7/7)** · **SMEE / ASa / HOOKSOFT (9)** · **Purple Software 紫社 (5/5：`CMVS`)** · **Lose / Sprite / FAVORITE / Whirlpool (12：爱上火车 / 苍彼 / 星空记忆 / 猫忍之心 `YU-RIS`)** · **TYPE-MOON (3/3：Fate/SN & HA Remastered / 魔法使之夜)** · **MAGES. 科学ADV (10/10：命运石之门 / 混沌 / 机器人笔记 / 匿名代码)** · **AQUAPLUS / Innocent Grey / Nitroplus (10)** · **精选名作与独立 VN (14)**；
   - 离线/实体/新作自动扫描 12 类引擎目录指纹（`.xp3` / `SiglusEngine.exe` / `SCRIPT.PAK` / `RealLive.exe` / `.pfs` / `scene*.int` / `BGI.exe` / `.cpz` / `.ypf` / `c0data.mpk` / `.rpa`）。完整矩阵见 [docs/STUDIO_COVERAGE.md](docs/STUDIO_COVERAGE.md)。

---

## 三、GalDeck 光学液态玻璃 UI 与容器专项工程适配

- **暗夜樱粉光学液态玻璃 UI（[docs/DESIGN.md](docs/DESIGN.md) & `GalDeckOpticalGlass`）**：
  - 融合 `AndroidLiquidGlass`、`mochi-compose`、`haze`、`MaterialKolor`、`Vnite`、`PotatoVN` 与 `Heronite` 视觉设计原则，全应用升级为深空暗夜基底（`#0F111A` / `#141724` / `#1C2032`）+ 樱花粉（`#FF6B9E`）× 电光紫（`#7C5CFF`）光学高光边框体系；
  - Android 13+（API 33+）启用原生 AGSL `RuntimeShader` 光学菲涅尔反光与液态边缘，API 26–32 / 老旧 GPU 自动无感降级至多段半透黑曜石渐变，零崩溃兼容全机型；
  - **按厂牌/基准作动态氛围取色**（《千恋\*万花》暗绯樱、《ATRI》深海星光蓝、Key 社星光晴空、Palette 幻紫等），同步贯穿游戏库动态背景光晕、海报墙/列表厂牌引擎徽章、详情页 `GalDeck 专属调优横幅` 与游戏内光学 HUD；
  - **弹簧动效光学 `VN` 悬浮胶囊 (`GalgameTouchBarOverlay`)**：一键弹簧展开/收起，支持 **快进（Ctrl 锁定，退出自动释放）/ 自动（A）/ 履历（滚轮上）/ 菜单（右键）/ 隐藏（Space）/ 快存（F5）/ ESC / 柔光半透模式（不遮挡 CG 立绘）**。
- **华为麒麟 / 马良（Maleoon）& Mali GPU 智能分级防黑屏 (`GalgameHardwareAdvisor`)**：
  - 根治上游框架在非骁龙 GPU 上默认拉起不兼容 `DXVK 3.x` 的痛点：针对 **Maleoon 910**（麒麟 9000S/9010，无 `robustness2`）与 **麒麟 Mali（980/990/9000）** 自动锁定 `async-1.10.3` + `asyncCache=0` + `DXVK_STATE_CACHE=0`；针对 **Maleoon 920/935**（MatePad Pro 2025 / Mate 80 Pro Max）自动选用 `1.11.1-sarek` 并避开上游 DXVK 2.7+/3.x 扩展缺失雷区；详见 [docs/HUAWEI_GPU_TUNING.md](docs/HUAWEI_GPU_TUNING.md)。
- **CJK 中/日文字体自动链接与沙箱防乱码 (`GalgameCjkFontFix`)**：自动探测 Android / 华为系统 CJK 字体（`NotoSansCJK-Regular.ttc` / `HarmonyOS_Sans_SC.ttf` / `HwChinese-Medium.ttf` / `DroidSansFallback.ttf` / `MiSansVF.ttf`），在 `symlink()` 受限沙箱下自动回退为安全拷贝，并写入 `system.reg` 的 `FontSubstitutes` 与 `FontLink\SystemLink`，同时确保 `LANG` + `LC_ALL` 双变量成对注入。
- **Galgame 专属容器自动调优 (`GalgameContainerTuner`)**：新建或启动 Galgame 容器时自动配置 `1280x720` 清晰 16:9 画布、`wow64Mode = true`、`STEAM_TYPE_HEADLESS`、`gstreamerWorkaround = true`、`strictShaderMath = true`、`offScreenRenderingMode = "fbo"`、`zh_CN.utf8` / `schinese`、`BOX64_DYNAREC_SAFEFLAGS=2`、`BOX64_DYNAREC_STRONGMEM=1` 与引擎专属 `wincomponents`。

---

## 四、下载安装与真机验证

1. 前往本仓库 **[Releases](https://github.com/drdevil019/GalDeck-Android/releases)** 下载最新 `v0.x` 的 **`GalDeck-Android-v0.x.x.apk`** 直接安装到 Android 手机（ARM64，Android 8.0+，独立包名 `com.galdeck.android`）。
2. 首次打开登录你的 Steam 账号（支持扫码 / 账密 + Steam Guard），允许应用按需拉取 Proton-Wine / Box64 / FEX 容器基础镜像。
3. 详细的两阶段验证清单见 [docs/VERIFICATION_PLAN.md](docs/VERIFICATION_PLAN.md)，华为芯片调优见 [docs/HUAWEI_GPU_TUNING.md](docs/HUAWEI_GPU_TUNING.md)。
4. 阶段二（面向 **Mate 80 Pro Max + MatePad Pro 2025** 的纯血鸿蒙 NEXT `VintagePomeloPro` / `WineHua` `.hap` 扩展方案与预配置脚本）见 [docs/HARMONYOS_ROADMAP.md](docs/HARMONYOS_ROADMAP.md) 与 [harmonyos/](harmonyos/)。

---

## 五、开源协议与上游致谢

- 本项目遵循 **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)** 开源发布。
- 本项目的 Android Bionic Proton-Wine / Box64 / FEX-Emu / XServer / JavaSteam 底层容器框架基于优秀的开源项目 **[utkarshdalal/GameNative](https://github.com/utkarshdalal/GameNative)**（GPL-3.0）及 **[brunodev85/winlator](https://github.com/brunodev85/winlator)** / **Wine** / **Box64** / **FEX-Emu** 构建，完整第三方开源声明见 [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES)。
- 本项目仅提供兼容运行容器与正版 Steam 账号接入工具，不包含或分发任何游戏资源文件或破解补丁。
