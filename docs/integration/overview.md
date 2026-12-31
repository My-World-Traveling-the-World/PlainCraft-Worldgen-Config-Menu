# 系统集成总览

`plaincraft-worldgen-config-menu` 在客户端界面层连接 Mod Menu、五大世界生成模组以及 PlainCraft 生态内的其他配置入口。

## 创建世界界面按钮整合流程

```mermaid
flowchart LR
    AT["plaincraft-autotune\n(自动调优配置)"] --> Row["plaincraftcreateworldrow Mixin\n(CreateWorldGameTabMixin & CreateWorldScreenMixin)"]
    WG["plaincraft-worldgen-config-menu\n(世界生成配置)"] --> Row
    CK["plaincraft-chunky-autogen\n(区块预生成)"] --> Row
    HT["Tan's Huge Trees\n(巨树配置)"] --> Row
    Maps["道路 / 河流 / 长城"] --> Row
    Row -->|"按实际控件和窗口大小排版"| UI["CreateWorldScreen 游戏标签页\n主题卡片与扩展入口"]
```

---

## 与各模组的配合方式

| 联动模组 | 集成机制 | 说明 |
| --- | --- | --- |
| **`Mod Menu` & `Cloth Config`** | `ModMenuApi` | 为本模组及 `tectonic`、`terralith`、`lithostitched`、`structurify`、`ctov` 提供统一的配置屏幕工厂。 |
| `plaincraft-autotune` | 自动调优 | 启动时提供 `plaincraft.autotune.reducedEffects`，配置由 AutoTune 负责校验保存，`keepCtovLargeVillages` 与本界面 CTOV 开关共同作用于 `config/ctov.json`。 |
| `plaincraft-chunky-autogen` | 区块预生成 | 展示当前安装版本提供的开局、自动任务和传送选项。 |
| `Tan's Huge Trees` | 巨树森林 | 根据实际树种配置展示树种、标签和 ID，支持跨分类搜索。 |
| 道路、长城、河流 | 独立入口 | 复用每个模组创建的按钮及回调，点击直接进入对应配置页。 |
| **`plaincraft-createworld-config-row`** | 已合入（`breaks` 声明） | 原独立按钮整理模组已合并进本工程 `local.plaincraftcreateworldrow.mixin` 包。 |

## 配置页和兼容开关

`SettingsPanel` 从四个指定标题的 Cloth Config 页面读取分类、原有值、边界、提示与重置动作。点击保存时先验证全部条目，再调用原界面的 `saveAll(false)`。含未知控件的页面交给原工厂显示。其他模组自绘界面继续由各自的模组接管。

`CreationMenu` 在每次背景绘制时按当前标签页计算位置，保留附加按钮和底栏的原生点击回调。紧凑窗口支持滚动。安装 FancyMenu 时，主菜单和选择世界使用本包的布局。需要恢复原界面时可在启动器 JVM 参数中加入 `-Dplaincraft.menu.enabled=false` 后重启。

图标使用 Phosphor Regular，许可随包放在 `assets/Phosphor-LICENSE.txt`。
