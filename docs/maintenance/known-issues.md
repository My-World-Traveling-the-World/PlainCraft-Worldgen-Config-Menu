# 已知问题与维护说明

## 1. 与 `plaincraft_height_6000_patch` 的 `max_y` 冲突

- 本模组在界面读取 `tectonic.json` 时以 `max_y > 384` 判断「提高世界高度」为开启，但**保存时会固定将 `global_terrain.max_y` 写为 `640`（开启）或 `320`（关闭）**。
- 如果整合包启用了 `plaincraft_height_6000_patch` 并配置了 `max_y: 6000`，在本配置界面点击保存将会把 `max_y` 覆盖回 `640`。在此类环境下请直接手工编辑 `config/tectonic.json` 并避免通过本界面保存 Tectonic 项。

## 2. Intermediary 映射与内部布局反射

- 本工程由已部署 jar 反编译恢复而来，使用 `net.fabricmc:intermediary:1.21.1:v2` 映射与 `-proc:none` 编译。
- `local.plaincraftcreateworldrow.mixin.CreateWorldGameTabMixin` 直接反射原版 `GridLayout` 的 intermediary 内部字段（`net.minecraft.class_7838$class_7839` 的 `field_40752`、`field_40771`、`field_40772`、`field_40774`）。虽然注入点均为 `require = 0` 且有异常兜底，但升级 Minecraft 版本时必须重新核对这些 intermediary 字段名。

## 3. 构建脚本硬编码本地依赖路径

- `build.gradle` 使用 `compileOnly files(...)` 硬编码指向本地实例目录下的 `[模组菜单] modmenu-11.0.4.jar` 与 `cloth-config-15.0.140-fabric.jar`。跨机器或 CI 构建时需将这两项改为可配置的 Gradle 属性（或复制到工程外部依赖目录）。
