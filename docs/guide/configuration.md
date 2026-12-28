# 配置与界面指南

菜单只显示已加载或已有配置文件的目标模组。保存时只写入相对打开菜单时有变化的字段，未编辑的文件保留原始内容。现有数值可超出表中输入范围，新输入按表中范围校验。

> **提示**：对已生成区块，修改地形类配置不会重塑旧区块；建议在创建新世界前完成确认。

## 1. Tectonic（`config/tectonic.json`）

Tectonic 3 将 `max_y > 384` 显示为开启。保存其他设置或把开关切回原状态时，`2048`、`6000` 等自定义高度与原有 `monument_offset` 会保留。下表中两组数字只在对应开关发生变化时写入。旧格式使用布尔值。

| UI 选项 | 默认值 | 范围 | Tectonic 3 写入路径 | 旧版写入路径 |
| --- | --- | --- | --- | --- |
| 启用 Tectonic | `true` | `boolean` | `general.mod_enabled` | `enabled` |
| 沙漠沙丘/岛屿模块 | `true` | `boolean` | `islands.enabled` | `feature_toggles.desert_dunes` |
| 提高世界高度 | `true` | `boolean` | `global_terrain.max_y` (`640` / `320`) | `feature_toggles.increased_height` |
| 熔岩河/熔岩隧道 | `true` | `boolean` | `global_terrain.lava_tunnels` | `feature_toggles.lava_rivers` |
| 海底神殿偏移 | `true` | `boolean` | `oceans.monument_offset` (`-30` / `0`) | `feature_toggles.monument_offset` |
| 地下河 | `true` | `boolean` | `continents.underground_rivers` | `feature_toggles.underground_rivers` |
| 雪线偏移 | `128` | `-256..512` | `general.snow_start_offset` | `snow_start_offset` |
| 深海深度 | `-0.45` | `-2.0..0.0` | `oceans.deep_ocean_depth` | `terrain_scales.deep_ocean_depth` |
| 侵蚀缩放 | `0.25` | `0.01..2.0` | `continents.erosion_scale` | `terrain_scales.erosion_scale` |
| 海洋深度 | `-0.15` | `-2.0..0.0` | `oceans.ocean_depth` | `terrain_scales.ocean_depth` |
| 垂直缩放 | `1.1` | `0.25..4.0` | `global_terrain.vertical_scale` | `terrain_scales.vertical_multiplier` |

## 2. Terralith（`config/terralith.json`）

| UI 选项 | 默认值 | 写入路径 |
| --- | --- | --- |
| 自定义结构 | `true` | `modules.custom_structures` |
| 空岛模块 | `true` | `modules.skylands` |
| 地形台阶 | `true` | `modules.terrain_slabs` |
| 原版石头生成 | `false` | `modules.vanilla_stone_gen` |

## 3. Lithostitched（`config/lithostitched.json`）

| UI 选项 | 默认值 | 写入路径 |
| --- | --- | --- |
| 允许破坏种子一致性 | `true` | `breaks_seed_parity` |
| 调试日志 | `false` | `log_debug_messages` |

## 4. Structurify（`config/structurify.json`）

| UI 选项 | 默认值 | 范围 | 写入路径 |
| --- | --- | --- | --- |
| 禁用全部结构 | `false` | `boolean` | `general.disable_all_structures` |
| 阻止结构重叠 | `false` | `boolean` | `general.prevent_structure_overlap` |
| 启用全局间距倍率 | `true` | `boolean` | `general.enable_global_spacing_and_separation_modifier` |
| 全局结构间距倍率 | `1.5` | `0.25..8.0` | `general.global_spacing_and_separation_modifier` |

## 5. CTOV（`config/ctov.json`）

| UI 选项 | 默认值 | 范围 | 写入路径 |
| --- | --- | --- | --- |
| 小型村庄 | `true` | `boolean` | `structures.generatesmallVillage` |
| 中型村庄 | `true` | `boolean` | `structures.generatemediumVillage` |
| 大型村庄 | `true` | `boolean` | `structures.generatelargeVillage` |
| 掠夺者前哨站 | `true` | `boolean` | `structures.generatePillagerOutpost` |
| 小型村庄权重 | `10` | `0..100` | `weights.smallVillageWeight` |
| 中型村庄权重 | `4` | `0..100` | `weights.mediumVillageWeight` |
| 大型村庄权重 | `1` | `0..100` | `weights.largeVillageWeight` |
| 前哨站权重 | `1` | `0..100` | `weights.OutpostWeight` |
