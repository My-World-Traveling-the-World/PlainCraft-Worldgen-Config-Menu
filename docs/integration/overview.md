# 系统集成总览

`plaincraft-worldgen-config-menu` 在客户端界面层连接 Mod Menu、五大世界生成模组以及 PlainCraft 生态内的其他配置入口。

## 创建世界界面按钮整合流程

```mermaid
flowchart LR
    AT["plaincraft-autotune\n(自动调优配置)"] --> Row["plaincraftcreateworldrow Mixin\n(CreateWorldGameTabMixin & CreateWorldScreenMixin)"]
    WG["plaincraft-worldgen-config-menu\n(世界生成配置)"] --> Row
    CK["plaincraft-chunky-autogen\n(区块预生成)"] --> Row
    HT["Tan's Huge Trees\n(巨树配置)"] --> Row
    Row -->|"重命名 + 等宽单行排布"| UI["CreateWorldScreen 游戏标签页\n自动调优 / 世界生成 / 区块预生成 / 巨树配置"]
```

---

## 与各模组的配合方式

| 联动模组 | 集成机制 | 说明 |
| --- | --- | --- |
| **`Mod Menu` & `Cloth Config`** | `ModMenuApi` | 为本模组及 `tectonic`、`terralith`、`lithostitched`、`structurify`、`ctov` 提供统一的配置屏幕工厂。 |
| **`plaincraft-autotune`** | 创建世界按钮对齐 | 识别标题含 `"自动调优"` / `"autotune"` 的按钮并重命名为「自动调优」排入同一行；另外 AutoTune 的 `keepCtovLargeVillages` 选项与本界面 CTOV 开关共同作用于 `config/ctov.json`。 |
| **`plaincraft-chunky-autogen`** | 创建世界按钮对齐 | 识别标题含 `"区块预生成"` / `"chunky"` 等按钮并排入同一行。 |
| **`Tan's Huge Trees`** | 创建世界按钮对齐 | 识别标题含 `"巨树"` / `"tanshugetrees"` 的按钮并重命名为「巨树配置」排入同一行。 |
| **`plaincraft-createworld-config-row`** | 已合入（`breaks` 声明） | 原独立按钮整理模组已合并进本工程 `local.plaincraftcreateworldrow.mixin` 包。 |
