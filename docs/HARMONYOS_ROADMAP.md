# Phase 2 规划：扩展至纯血鸿蒙 NEXT（`.hap`）

待 Android 版（`GalDeck-Android v0.1.x`）完成《千恋\*万花》与《ATRI》两阶段真机验证后，按如下架构向纯血鸿蒙 NEXT（HarmonyOS 6 / 7）扩展，最大程度复用 GalDeck 协议与 Galgame 调优经验：

1. **为什么不能直接把 Android `.apk` 搬上纯血鸿蒙？**
   - 纯血鸿蒙 NEXT 原生仅支持 `.hap`，禁用 Android `proot` 与文件映射 `PROT_EXEC`（`EACCES`），且华为设备采用麒麟 + 马良（Maleoon）GPU。
2. **鸿蒙侧底层容器路线（对齐 `winehua/WineHua`）**：
   - 使用鸿蒙 `OH_Ability_StartNativeChildProcess` (NCP) + Broker 进程模型，在子进程 `dlopen` 签名共享库 `box64.so`（开启 `ARM_DYNAREC=ON` + `BOX32=ON`）；
   - 使用带 `ohos_virtual.c` 匿名页补丁的 WoW64 Wine（`--enable-archs=i386,x86_64`）+ `winegstreamer` + 嵌入式 Wayland/X11 合成器（HGS）→ `XComponent` + OHAudio；
   - **机型与签名边界（已于 HUAWEI Mate 80 Pro Max HarmonyOS 7.0.0 实机验证）**：手机端需个人 Debug 签名侧载（不可上架手机应用市场，且要求设备内核允许匿名可执行内存 `RW→RX`）；HarmonyOS 平板与 PC 端则同时支持 Debug 与 Release 签名。
3. **跨端共享资产**：
   - Galgame 引擎特征表（`GalgameEngine`）与基准配置（`1144400` 千恋\*万花、`1230140` ATRI）；
   - CJK 字体映射策略（`FontSubstitutes` + `FontLink\SystemLink`）与 GStreamer 视频/Box64 稳定参数；
   - 统一的 Galgame 直触手势与可折叠 `VN` 悬浮条交互规范；
   - SteamPipe 正版 Depot 直下与 Steam Cloud (UFS) 双向云存档协议。
