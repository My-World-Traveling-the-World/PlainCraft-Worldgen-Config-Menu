<div align="center">

# 🌍 云游四海 · 世界生成配置菜单

### PlainCraft Worldgen Config Menu

整合五大世界生成模组的统一 Cloth Config 图形配置面板，并自动将创建世界界面中的多个 PlainCraft 配置按钮收拢为整齐横排。

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Fabric_Loader-%3E%3D0.16.0-DBD0B4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square)
![Mod ID](https://img.shields.io/badge/Mod_ID-plaincraft--worldgen--config--menu-4A90E2?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.2.0--local-7B68EE?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client_Only-F5A623?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Worldgen-Config-Menu?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-Config-Menu/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Worldgen-Config-Menu?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-Config-Menu/issues)

[文档中心](docs/README.md) · [配置与界面指南](docs/guide/configuration.md) · [系统集成总览](docs/integration/overview.md) · [已知问题与维护](docs/maintenance/known-issues.md) · [源码恢复记录](RECOVERY.md)

</div>

---

## 核心功能与状态

### ✅ 已实现

- **五大世界生成模组统一配置界面**：自动检测是否安装或存在 `Tectonic`、`Terralith`、`Lithostitched`、`Structurify`、`CTOV` 的配置文件，并在 Mod Menu 中为以上 5 个 Mod ID 同步提供配置页入口。
- **Tectonic v2 / v3 双格式自适应**：自动识别 `tectonic.json` 是否为 Tectonic 3 嵌套结构（`general` / `global_terrain` / `continents` / `oceans` / `islands`）或旧版结构（`feature_toggles` / `terrain_scales`），按原结构无损回写。
- **创建世界界面按钮注入与横排整理（已合入原 `plaincraft-createworld-config-row`）**：
  - 在「创建世界 → 游戏」标签页注入 **「世界生成配置」** 按钮。
  - 扫描并整理同屏中的 **「自动调优」**、**「世界生成」**、**「区块预生成」**、**「巨树配置」** 按钮为单行等宽横排（1–2 个按钮宽 `210`，3 个及以上宽 `310`），并居中原生游戏模式/难度/允许命令按钮。

### ⚠️ 已知限制

- 若与 `plaincraft_height_6000_patch` 同装，在本界面保存配置会将 Tectonic 的 `global_terrain.max_y` 写为 `640`（开启「提高世界高度」）或 `320`（关闭），覆盖 `max_y: 6000` 设置。
- 本模组为反编译恢复工程，采用 **intermediary 映射**直接编译并启用 `-proc:none`（未生成 refmap），依赖 `net.minecraft.class_7838$class_7839` 等内部字段反射，详见 [已知问题与维护](docs/maintenance/known-issues.md)。

---

## 环境与依赖

| 项目 | 要求 / 说明 |
| --- | --- |
| 运行端 | **仅客户端**（`environment: client`） |
| Minecraft / Loader | Minecraft `1.21.1` / Fabric Loader `>=0.16.0`（构建目标 `0.19.3`）/ Java `21` |
| 必需依赖（`depends`） | `fabricloader >=0.16.0`、`minecraft >=1.21`、`java >=21` |
| 互斥冲突（`breaks`） | `plaincraft-createworld-config-row`（功能已并入本模组） |
| 建议配合（`suggests`） | `modmenu`、`cloth-config`、`tectonic`、`terralith`、`lithostitched`、`structurify`、`ctov` |

---

## 使用入口

- **Mod Menu**：点击本模组或 `Tectonic` / `Terralith` / `Lithostitched` / `Structurify` / `CTOV` 的配置按钮。
- **创建新世界界面**：在「游戏」标签页下方的整合横排中点击 **「世界生成」**。
- 本模组不注册命令或独立快捷键。

详细字段映射请阅读 [配置与界面指南](docs/guide/configuration.md)。

---

## 构建说明

确保 `build.gradle` 所引用的本地 `modmenu-11.0.4.jar` 与 `cloth-config-15.0.140-fabric.jar` 可用后执行离线构建：

```powershell
.\gradlew.bat clean build -x test --offline --console=plain
```

---

## 许可证

遵循 `src/main/resources/fabric.mod.json` 声明：**`MIT`**。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
