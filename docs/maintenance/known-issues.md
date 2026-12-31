# 已知问题与维护说明

## 2026-12-31　原生菜单 0.3.0-local

本地部署后回读 SHA-256 前缀 `6d4f1f1b14c8`。Gradle 回归 18 项通过，创建世界布局测试覆盖 630 种尺寸、卡片和扩展行组合。原生资源包管理器的离线调序检查覆盖 80 轮随机启停、移动、恢复和提交，另核对固定优先级、隐藏条目和缺失文件。

Fabric Loader 0.20.1 分别以 CPU 优先和 GPU 优先加载 524 个启用模组，检查了 36 个关键类。另在有界面依赖的测试实例中，以替代字体和临时配置构造四个实际配置工厂，逐组打开并测试输入校验、重置和保存回调。实机仍需查看 GUI 缩放、鼠标与键盘联动、资源包拖放后退出重进、Sodium 扩展控件以及七个创建世界入口。

## 1. Q34 · 保存无关配置覆盖 Tectonic 自定义高度（0.2.1-local 已修复）

2026-12-28 19:36 已将 WAYFARING 启用的 0.2.0 更新至 0.2.1-local，客户端与构建产物的 SHA-256 一致。

Tectonic 3.0.26 的 `global_terrain.max_y` 用 `> 384` 显示开关。旧菜单保存时把所有字段从控件重建，导致 `2048` 和 `6000` 一律变成 `640`。现在只把相对开屏时有变化的字段合入最新文件，保留自定义高度、神殿偏移、缺省项、额外字段和外部修改。显式切换高度开关后保存，开启写 `640`，关闭写 `320`。旧格式读写 `feature_toggles.increased_height`。

2026-12-28 用 JDK 21、Gradle 9.4.1 执行 `build --rerun-tasks --offline --console=plain`，16 项通过，跳过 0 项。`WorldgenSettingsTest` 在仓内临时目录调用菜单实际读写方法，覆盖跨模组保存、同文件改动、外部编辑、损坏文件、旧版布尔值和显式切换。界面渲染与实机联调待验证。

复核时用文件监听器复现写临时文件期间外部将高度从 `2048` 改到 `6000` 被覆盖的问题。现替换前复核源文件，发现变化就重新合并，连续三次冲突中止覆盖。直接加载正式 JAR 验证，外部写入的 `6000` 和菜单关闭熔岩隧道两项均保存成功。完全没有改动时，外部新写的 `3072` 配置逐字节保留。

构建日志 `build/Q34-build.log`，测试报告 `build/reports/tests/test/index.html`。客户端正式包 `build/libs/plaincraft-worldgen-config-menu-0.2.1-local.jar`，SHA-256 `18fb849c0a9becee6dfb52190893f1857185ffa8035704a18c742d2aebe063cf`。

## 2. Intermediary 映射与内部布局反射

- 本工程由已部署 jar 反编译恢复而来，使用 `net.fabricmc:intermediary:1.21.1:v2` 映射与 `-proc:none` 编译。
- `local.plaincraftcreateworldrow.mixin.CreateWorldGameTabMixin` 直接反射原版 `GridLayout` 的 intermediary 内部字段（`net.minecraft.class_7838$class_7839` 的 `field_40752`、`field_40771`、`field_40772`、`field_40774`）。虽然注入点均为 `require = 0` 且有异常兜底，但升级 Minecraft 版本时必须重新核对这些 intermediary 字段名。

## 3. 本地构建依赖

使用 `-PmodMenuJar=...` 和 `-PclothConfigJar=...` 可指定 Mod Menu 11.0.4 与 Cloth Config 15.0.140 的本地 JAR。两个依赖用于编译及测试，运行时由客户端提供。Windows 中文路径下测试通过 URI 清单载入类路径。
