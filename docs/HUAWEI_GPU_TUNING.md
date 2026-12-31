# 华为芯片（麒麟 Mali / 马良 Maleoon）Android 端 GPU 调优指南

本指南面向 **HarmonyOS 4.x / EMUI 及兼容 Android 底座的华为设备**（运行 `GalDeck-Android` APK），结合 `GalgameHardwareAdvisor` 自动分级策略，解决华为非高通 GPU 上常见的 DXVK 3.x 黑屏、BCn 纹理缺失与文字乱码问题。

---

## 一、华为各代芯片 GPU 分级与 GalDeck 自动预设

| 设备 / 芯片 | GPU 型号 | GalDeck 自动分级 | 默认安全 DXVK / 图形策略 | 补充建议 |
| :--- | :--- | :--- | :--- | :--- |
| **Mate 80 Pro Max（麒麟 9030 Pro）** | Maleoon 935 | `HUAWEI_MALEOON_935` | `1.11.1-sarek` + `asyncCache=0` + `DXVK_STATE_CACHE=0` | 避开上游 DXVK 2.7+/3.x；纯血鸿蒙原生建议走 Phase 2 `VintagePomeloPro` |
| **MatePad Pro 2025 / Mate 70（麒麟 T92 / T92A / 9020）** | Maleoon 920 | `HUAWEI_MALEOON_920` | `1.11.1-sarek` + `asyncCache=0` + `DXVK_STATE_CACHE=0` | 同上；遇老旧 D3D9/8 异常可单游戏切至 `async-1.10.3` 或 `WineD3D` |
| **Mate 60 / Pura 70（麒麟 9000S / 9010）** | Maleoon 910（Vulkan 1.2，无 `robustness2`） | `HUAWEI_MALEOON_910` | **严格锁定 `async-1.10.3`** + `asyncCache=0` | **严禁切到 DXVK 2.6+ / 3.x**；若个别立绘异常可切 `WineD3D` |
| **P40 / Mate 30 / Mate 40（麒麟 980 / 990 / 9000）** | Mali-G76 / Mali-G78 | `KIRIN_MALI` | **`async-1.10.3`** + `asyncCache=0`（免 Turnip） | 可搭配开源麒麟专用 **PanVK** 驱动（`zenithblue-oss/panvk-kbase-android`、`soulexit/panvk-kirin990`、`MineGraph-bilibili/panvk-JM-kirin`）提升 Vulkan 兼容度，或参考 `ASEbrahim/MaliBridge` |
| **骁龙版华为 / 其他骁龙手机** | Adreno 6xx / 7xx / 8xx | `ADRENO` | Adreno 6xx 用 `1.11.1-sarek`；7xx/8xx 用 `2.4.1-gplasync` | 开启 Turnip / Wrapper 即可满帧流畅游玩 |

---

## 二、《千恋\*万花》（`1144400`）与《亚托莉》（`1230140`）华为机型排障速查

1. **进游戏后黑屏但有声音**：
   * 展开游戏内右上角 `VN` 胶囊，确认顶部标签显示的 GPU 档位（如 `KrkrZ·Maleoon910` / `KrkrZ·KirinMali`）；
   * 在该游戏容器设置中确认 `DX Wrapper` 未被手动切为 `DXVK 2.7+` 或 `3.x`，保持 `async-1.10.3` / `1.11.1-sarek` 或回退为 `WineD3D`（2D Galgame 在 WineD3D 下亦可满帧）。
2. **对话框文字变成 `□□□` 方块或日文乱码**：
   * `GalgameCjkFontFix` 已在启动前自动扫描 `/system/fonts` 中的 `NotoSansCJK-Regular.ttc`、`HarmonyOS_Sans_SC.ttf`、`HwChinese-Medium.ttf`、`DroidSansFallback.ttf`，若沙箱禁用 `symlink()` 会自动回退为整文件复制，并写入 `FontSubstitutes` 与 `FontLink\SystemLink`；
   * 确认环境变量中同时存在 `LANG=zh_CN.UTF-8` 与 `LC_ALL=zh_CN.utf8`（GalDeck 已自动配对注入）。
3. **OP/ED 视频黑屏或闪退**：
   * 确认容器已启用 `GStreamer Workaround`（GalDeck 对 KrkrZ 自动开启）；若个别老固件驱动解码硬解卡死，可切 `WineD3D` 测试。
