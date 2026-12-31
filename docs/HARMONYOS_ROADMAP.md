# Phase 2 工程方案：面向 Mate 80 Pro Max 与 MatePad Pro 2025 的纯血鸿蒙 NEXT（`.hap`）扩展

本指南基于截至 2026-12 GitHub 纯血鸿蒙 Wine 生态的实机验证成果（**`yifengling0/VintagePomeloPro`** 与 **`winehua/WineHua`**），将 GalDeck Android (`v0.1.x`) 验证通过的 **《千恋\*万花》（`1144400`）→《亚托莉》（`1230140`）** 方案无缝扩展至纯血鸿蒙设备。

配套一键预配置脚本与设备预设见：
- [`harmonyos/galdeck-ohos-preset.json`](../harmonyos/galdeck-ohos-preset.json)
- [`harmonyos/scripts/prepare_ohos_galdeck_overlay.py`](../harmonyos/scripts/prepare_ohos_galdeck_overlay.py)

---

## 一、双设备硬件与运行时对照（共用同一份 `arm64-v8a` 编译产物）

| 维度 | **MatePad Pro 2025（主验证机）** | **Mate 80 Pro Max（手机目标机）** |
| :--- | :--- | :--- |
| **SoC / GPU** | 麒麟 T92 / T92A · **Maleoon 920**（Vulkan `1.3.309`，含 `robustness2` 与 `dynamicRendering`） | 麒麟 9030 Pro（16GB RAM）· **Maleoon 935**（Vulkan 1.3+，支持 D3D12 直通） |
| **形态 (`deviceType`)** | **`tablet`**（多窗口、星跃键盘/物理鼠标直通、`hdc file send` 热替换 DLL） | **`phone`**（固定虚拟桌面、自动横屏、触屏直触映射） |
| **底层进程模型** | 系统 **NCP**（`OH_Ability_StartNativeChildProcess`）+ 独立 VirGL 子进程 | 手机端禁用 NCP（报 `16010004`），**必须走 `phone-fork` + 主进程内 `libvirgl_child.so` 线程** |
| **建议 D3D 档位** | **手动选档**（不依赖 `auto` 白名单）：D3D11/9 优先 `dxvk_modern_2_6`（2.6.2 定制 fork），老旧 D3D10/贴图兼容回退 `dxvk_legacy`（1.10.3）或 VirGL/WineD3D | 同左；Maleoon 935 已纳入 `v2.1.9` 的 VKD3D BC4/BC5/BC7 上传修复 |

> **关键开发节奏**：**先在 MatePad Pro 2025（`tablet`）跑通编译与《千恋\*万花》/《ATRI》调试，再部署到 Mate 80 Pro Max（`phone`）验收侧载与触控**。两台设备共用同一套 `arm64-v8a` Wine/图形产物，只需编译一次。

---

## 二、纯血鸿蒙 Wine 两条成熟基线选型

| 维度 | **首选：[yifengling0/VintagePomeloPro](https://github.com/yifengling0/VintagePomeloPro)**（旧柚 Pro，`main` ≥ `2.0.2` / `rc-2.2.7`） | **稳健备选：[winehua/WineHua](https://github.com/winehua/WineHua)**（纳百窗，`master` / `rc-1.0.32`） |
| :--- | :--- | :--- |
| **Wine 架构** | **原生 ARM64 OHOS Wine**（Valve Proton/Wine fork）+ **FEX (`ARM64EC` / `WOW64`)** 默认 | **x86_64 musl Wine** + ARM64 `box64.so` 进程内 `dlopen` |
| **Mate 80 真机适配** | 已合入 M80 `phone-fork` hidden-visibility 符号隔离（防 `16010004`）、Mesa/EGL 配对修复与 Maleoon 935 VKD3D 修复 | 文档最完整，构建工具链更轻（无需 `llvm-mingw >= 20260826` ARM64X 双图工具链） |
| **编译增量能力** | `bash scripts/build_wine.sh --unix-modules ntdll win32u` / `--pe-modules wined3d d3d9` | `make NATIVE_ARCH=arm64-v8a BUILD_WINE_MONO=0` 与 `make NATIVE_ARCH=arm64-v8a hap` |

---

## 三、Mate 80 Pro Max 签名 Profile 硬性红线（避坑必读）

1. **必须使用真正的 `debug` 类型 `.p7b` Profile**（包含 Mate 80 的 UDID）+ 匹配的 Development 证书，且**必须申请受限 ACL `ohos.permission.kernel.ALLOW_WRITABLE_CODE_MEMORY`**。
   * ⚠️ 切勿用 `release` 或 `internaltesting` Profile 代替：即便内含 JIT ACL，实测在 Mate 80 上仍会导致 `wineboot` 退出码 `1`。
2. **按需裁剪 `ohos.permission.READ_PASTEBOARD`**：若调试 `.p7b` 未勾选剪贴板受限 ACL，构建手机 HAP 前须从 `entry/src/main/module.json5` 移除该权限（可用 [`prepare_ohos_galdeck_overlay.py`](../harmonyos/scripts/prepare_ohos_galdeck_overlay.py) 一键裁剪）。
3. **冷启动成功的三条日志锚点**：
   * `mode=phone-fork`
   * `[WX-MPROTECT] ... jit_rc=0 first=OK`
   * `wineboot durable completion verified`

---

## 四、马良 GPU 必保补丁与二次编译 3 条源码红线

### 4 项 Maleoon 闭源驱动绕过补丁（`vendorID == 0x19e5`，切勿删改）
1. **无 `dma-buf` 外部内存导出**：通过 `virglrenderer` OHOS shadow 匿名内存桥在 submit/fence 双向同步。
2. **映射显存可见性缺陷（Q001）**：对 Maleoon 开启 GPU upload（脏区间录为 `CmdUpdateBuffer` 在 submit 前提交），防止 2D 立绘/文本框花屏或静帧。
3. **`GetFenceStatus` 瞬态 OOM 毒化 ring**：重试 ≤ 4 次后降级 `WaitForFences(timeout=0)`。
4. **Shader 与采样器缺陷**：`OpSpecConstantTrue/False` 自动烘焙常量；`CubeArray` shadow Dref 自动降级为 2D-array。

### 3 条二次编译红线
1. **禁止切回上游原版 DXVK 2.6.2 或升级到 DXVK 2.7+**：Maleoon Venus 缺少 `dualSrcBlend`、`multiViewport`、`descriptor indexing`，必须保留子模块定制 fork。
2. **禁止把 VKD3D（`d3d12.dll`）编为 ARM64X**：保持 `d3d12.dll` 为 `x86_64`（AMD64），避免转译崩溃。
3. **拉取 `VintagePomeloPro` 必须基于 `main`（≥ `2.0.2` / `rc-2.2.7`）**，且宿主机（Ubuntu 26.04 / WSL2）务必：
   * 安装 `gettext`（提供 `msgfmt`，缺失会导致 Wine 静默丢失中文资源）；
   * 修复 BiSheng `ld.lld` 的 `libxml2.so.2` 软链：`ln -sf /usr/lib/x86_64-linux-gnu/libxml2.so.16 /usr/lib/x86_64-linux-gnu/libxml2.so.2 && ldconfig`；
   * `build-profile.json5` 中 `targetSdkVersion` / `compatibleSdkVersion` 必须为带引号字符串（如 `"6.1.0(23)"`）；
   * 手机包推荐传入 `BUILD_WINE_MONO=0` 跳过 .NET Mono 大幅瘦身 HAP；
   * 运行 Galgame 时同时注入 `LANG=zh_CN.UTF-8` 与 `LC_ALL=zh_CN.utf8` 并导入 GalDeck CJK 注册表补丁。
