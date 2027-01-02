# ![云游四海 · 原生菜单与世界配置 · WORLDGEN CONFIG MENU](docs/plaincraft-cover.png)

**[云游四海](https://github.com/My-World-Traveling-the-World)**　·　Minecraft 1.21.1　·　Fabric 客户端　·　Java 21　·　`0.3.7-local`

从标题页选存档、调整资源包，或在创建世界时打开对应模组的设置。河流、长城和道路各自使用独立页面，界面沿用游戏原生控件。

[文档中心](docs/README.md)　·　[配置与界面指南](docs/guide/configuration.md)　·　[系统集成总览](docs/integration/overview.md)　·　[已知问题与维护](docs/maintenance/known-issues.md)　·　[源码恢复记录](RECOVERY.md)

共同作者　AC6 · CAIMEO · 烧烧狐狸 · 白 · 水墨春雨天

## 交流与支持

无论你从哪里下载《云游四海》，都欢迎加入 **云游四海交流群 860236044**，找作者反馈 Bug、发报错日志，或来聊聊天。入群验证填任意一位共创者的名字即可，例如 `CAIMEO` 或 `AC6`。[加入 QQ 群](https://qm.qq.com/q/lAiYS9HTPi)

主菜单右上角的「为作者赞助一杯奶茶」提供微信、支付宝和爱发电三种方式，可帮作者分担开发模组时的 AI 订阅费。量力而行就好，无论是否赞助，模组都会持续开发和更新。[爱发电主页](https://afdian.com/a/yunyousihai)

## 本地菜单预览

在源码工作区打开[菜单预览](菜单预览.html)。此页面从同级 `plaincraft-autotune`、`plaincraft-chunky-autogen` 和 `tanshugetrees` 的 `menu-preview` 目录加载各自的主题与控件。道路、河流、长城分别打开工作区根目录 `云游四海-三模组配置预览.html` 中对应的页面。单独检出本仓库时需要另备这些相邻文件。

---

## 核心功能与状态

### ✅ 已实现

- **五大世界生成模组统一配置界面**：自动检测是否安装或存在 `Tectonic`、`Terralith`、`Lithostitched`、`Structurify`、`CTOV` 的配置文件，并在 Mod Menu 中为以上 5 个 Mod ID 同步提供配置页入口。
- **Tectonic v2 / v3 双格式自适应**。按原结构保存改动。保留 `2048`、`6000` 等自定义世界高度，只有显式切换「提高世界高度」并保存时才应用预设高度。
- 七张壁纸按窗口比例完整显示。主菜单提供模组目录和小游戏快捷入口，单人世界预热期间也能打开小游戏。世界列表中的删除、重建和世界生成警告采用统一确认面板，确认与取消仍使用原版回调。详见 [主菜单与世界管理](docs/title-menu.md)。
- ESC 暂停页沿用当前世界画面和原生按钮。单人进档时分别显示黄金树与圣名之城的地形搬迁和远景写入进度。
- 删除世界或服务器时，左侧为删除，右侧为取消，键盘默认选中取消。外部链接、服务器资源包、局域网、难度锁定和存档恢复使用同一套界面样式。
- Auto HUD 8.11 与 Platform 1.4.1 同时启用时，玩家经验条跟随 Auto HUD 的显示、淡出和隐藏设置。
- 「游戏」页根据实际控件排出道路、长城、河流、巨树森林、自动调优、世界生成和区块预生成卡片。鼠标悬停和键盘选中都会切换横幅。
- 资源包使用原生优先级和实际包图标，支持拖动、键盘调序和恢复。视频选项保留 Sodium、Iris、Voxy 的运行时注册与设置联动。详见 [选项与资源包](docs/options-menu.md)。
- 搭配 AutoTune `0.1.41-local` 时，在「自动调优」里选择「世界生成加速」和「图形兼容模式」，保存并重启生效。简化模式使用 640 × 360 背景，默认暂停轮播，关闭渐变。

### ⚠️ 已知限制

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
- 创建新世界时，在「游戏」标签页的「世界配置」里点击对应卡片。
- 本模组不注册命令或独立快捷键。

详细字段映射请阅读 [配置与界面指南](docs/guide/configuration.md)。

---

## 构建说明

使用 Java 21。通过 `-PmodMenuJar`、`-PclothConfigJar`、`-PautoHudJar` 分别指定 Mod Menu、Cloth Config 和 Auto HUD 8.11 的本地编译依赖。运行时按已安装的模组启用对应功能。

```powershell
.\gradlew.bat build --offline --console=plain
```

---

## 许可证

遵循 `src/main/resources/fabric.mod.json` 声明：**`MIT`**。

---

[公开项目目录](https://github.com/My-World-Traveling-the-World/.github/blob/main/README.md)　·　[河流](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)　·　[长城](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)　·　[道路](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)　·　[世界生成 API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)
