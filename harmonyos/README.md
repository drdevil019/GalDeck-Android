# GalDeck 0.4.0 · HarmonyOS 手机预览版

手机优先，面向 HarmonyOS 6.1（API 23）及以上 ARM64 设备。发布任务只生成未签名 HAP 和校验值。不包含游戏或 Windows Steam 离线安装包。

## 安装前先配置签名

包名为 `com.galdeck.harmony`。请为这个包名在华为开发者平台配置调试证书和匹配的调试 Profile，包含目标手机 UDID，并确认 Profile 获准使用 `ohos.permission.kernel.ALLOW_WRITABLE_CODE_MEMORY`。Wine/FEX 需要这项 JIT 权限。无授权的普通调试签名仍可能导致 Wine 启动失败。

1. 如果已有 GalDeck DevEco 工程压缩包，解压后在 DevEco Studio 打开含 `build-profile.json5` 的工程目录。直接使用该工程可跳过下方源码准备步骤。
2. 在工程的 Signing Configs 为 default 产品配置匹配的签名，选择 ARM64 真机运行。也可以用已申请的签名材料给未签名 HAP 签名，再执行 `hdc install -r <已签名的.hap>`。未签名包不能直接安装。请勿将证书、私钥或密码提交到仓库。
3. 手机开启开发者模式、USB 调试并确认连接，使用 `hdc list targets` 检查设备。安装后第一次启动会初始化 Wine。

[华为命令行构建、签名与安装说明](https://developer.huawei.com/consumer/cn/doc/harmonyOS-guides/ide-command-line-building-app/) · [原有鸿蒙设备适配记录](../docs/HARMONYOS_ROADMAP.md)

## 游戏和触控

- 本地游戏放入 `Download/com.galdeck.harmony/games`，每款游戏一个目录。从游戏库选择主 EXE 启动。Steam 游戏请先从 [VintagePomeloPro rc-2.2.7 对应发布页](https://github.com/yifengling0/VintagePomeloPro/releases/tag/rc-2.2.7) 获取配套离线包，在系统设置的 Windows Steam 页面导入。
- 默认横屏、隐藏系统栏和虚拟手柄。单指点按为左键，长按为右键，拖动可拖拽，双指滑动滚动。需要手柄时在系统设置打开“启用屏幕虚拟输入”和“显示虚拟按键”。
- 游戏窗口默认拉伸到屏幕四边，比例不同会变形。在单个游戏设置中关闭“游戏全屏”并重启 Windows 会话可回到桌面显示。游戏内部自行绘制的黑边会保留。竖屏、浮窗、平板和 X11 路线沿用原生布局。
- 默认 100% 缩放时使用 1280×720 Wine 画布。放大由系统合成，触点使用同一变换反算。由窗口事件更新几何，避免每帧轮询。控制台关闭时不创建透明输入子窗，游玩时不重复构建隐藏的游戏列表。保留 Steam 子进程检测和媒体插件。
- 原 Android 图标、深色配色和 127 个 Steam ID 用于 GalDeck 展示和 VN 标记。鸿蒙运行环境使用 Windows Steam。原有 Android JavaSteam 登录、UFS 同步、沙箱文件和设置不会自动迁移。请先备份存档，分别核验云同步。

## 从仓库构建

需要 Git、Python 3.11+、Node 24 和 HarmonyOS SDK。此版本用 DevEco Studio 自带的 SDK 26.0.1.130 验证。将 DevEco 的 Node、ohpm、hvigor 加入 PATH，设置 `DEVECO_SDK_HOME` 指向包含 default 的 sdk 目录。以下命令从 GalDeck 仓库根目录执行，Windows 下可使用 `curl.exe`、`ohpm.bat` 和 `hvigorw.bat`。

```sh
node --test harmonyos/tests/viewport.test.mjs
git clone --no-checkout --depth 1 --branch rc-2.2.7 https://github.com/yifengling0/VintagePomeloPro.git ../vpp
curl -fL --retry 4 -o ../runtime.hap https://github.com/yifengling0/VintagePomeloPro/releases/download/rc-2.2.7/VintagePomeloPro-rc-2.2.7-arm64-v8a-unsigned.hap
python harmonyos/scripts/build_hap.py --source ../vpp --runtime ../runtime.hap --project ../GalDeck-OHOS
cd ../GalDeck-OHOS
ohpm install --all
hvigorw --mode module -p module=entry@default -p product=default -p buildMode=release assembleHap --no-daemon
```

从原 GalDeck 仓库根目录校验构建产物。

```sh
python harmonyos/scripts/build_hap.py --runtime ../runtime.hap --verify ../GalDeck-OHOS/entry/build/default/outputs/default/entry-default-unsigned.hap
```

生成目录须为空，避免覆盖已有的本地签名或开发修改。修改 `ets/` 中的显示和输入策略或 `galdeck.patch` 中的接入代码后，用新目录重新生成。GitHub Actions 使用相同的构建命令，只有推送 v 开头的标签才发布预览版。

### 可复现性和依赖

- 上游 UI 源码锁定为 [VintagePomeloPro 8972c7e](https://github.com/yifengling0/VintagePomeloPro/tree/8972c7e20347c7960ca26b116a222f9854c82537)。从其发布包仅提取原生库和运行资源，ArkTS、应用标识、图标和配置重新编译。未接入上游会员、付费和应用市场评价功能。
- 依赖的未签名 ARM64 HAP 的 SHA-256 为 `2cba18aca21ed79d6b1baae5abfc64ebba688614f00856b19f8a6e214747a2df`。验证会比对原生库列表和每个运行文件的 SHA-256，检查包名、版本、权限、编译代码及 ZIP 完整性。
- [GalDeck 许可](../LICENSE) · [WineHua 和 VintagePomeloPro 许可](https://github.com/yifengling0/VintagePomeloPro/blob/8972c7e20347c7960ca26b116a222f9854c82537/LICENSE) · [第三方声明和源码](https://github.com/yifengling0/VintagePomeloPro/blob/8972c7e20347c7960ca26b116a222f9854c82537/THIRD_PARTY_NOTICES.md) · [发布源码清单](https://github.com/yifengling0/VintagePomeloPro/releases/download/rc-2.2.7/VintagePomeloPro-rc-2.2.7-source.json)。各组件保留原许可。公开分发前请核对随包资源、源码和相应授权。

## 真机验收

1. 先确认 Wine 初始化正常，手机端日志中检查 `mode=phone-fork`、`jit_rc=0` 以及 wineboot 完成记录。
2. 分别启动本地 EXE 和 Steam 游戏，检查横屏四边、四角选项、短按、连续点按、长按、双指滚动、拖拽期间切后台、返回游戏和打开下一款游戏。开启虚拟输入后再测一次。
3. 同一手机、同一电量模式，使用同一游戏的片头视频和对话场景重复 3 次。记录 60 秒的帧间隔分布、超过 50 ms 的帧数，以及音画偏移和发热。比较关闭游戏全屏和默认模式，单独记录首次着色器编译。
4. 已通过的宿主机测试和打包校验不能代替真机帧率、音频、存档及游戏兼容性测试。
