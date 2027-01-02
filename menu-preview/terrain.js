window.modThemes.terrain = {
  heading: ['世界生成','mountains','地形、群系与村庄设置主要影响新生成区块。',4,'#c3d8fa'],
  icons: ['mountains','globe','path','castle-turret','house']
}

// 预览使用独立的数据副本，初值与重置值分开保存。
window.menus.terrain = [
  {"id": "mod_enabled", "group": "Tectonic", "name": "启用 Tectonic", "type": "BOOLEAN", "default": true, "value": true, "desc": "对应 tectonic.json 的 mod_enabled/enabled。"},
  {"id": "islands_enabled", "group": "Tectonic", "name": "沙漠沙丘/岛屿模块", "type": "BOOLEAN", "default": true, "value": true, "desc": "新版 Tectonic 3 对应 islands.enabled。"},
  {"id": "increased_height", "group": "Tectonic", "name": "提高世界高度", "type": "BOOLEAN", "default": true, "value": true, "desc": "保留现有高度。切换后保存时，Tectonic 3 开启写入 640，关闭写入 320。"},
  {"id": "lava_tunnels", "group": "Tectonic", "name": "熔岩河/熔岩隧道", "type": "BOOLEAN", "default": true, "value": true, "desc": "对应 lava_tunnels 或旧版 lava_rivers。"},
  {"id": "monument_offset", "group": "Tectonic", "name": "海底神殿偏移", "type": "BOOLEAN", "default": true, "value": true, "desc": "保留现有偏移。切换后保存时，Tectonic 3 开启写入 -30，关闭写入 0。"},
  {"id": "underground_rivers", "group": "Tectonic", "name": "地下河", "type": "BOOLEAN", "default": true, "value": true, "desc": "对应 continents.underground_rivers。"},
  {"id": "snow_start_offset", "group": "Tectonic", "name": "雪线偏移", "type": "INT", "default": 128, "value": 128, "desc": "雪线高度偏移。", "min": -256.0, "max": 512.0},
  {"id": "deep_ocean_depth", "group": "Tectonic", "name": "深海深度", "type": "DOUBLE", "default": -0.45, "value": -0.45, "desc": "数值越低深海越深。", "min": -2.0, "max": 0.0},
  {"id": "erosion_scale", "group": "Tectonic", "name": "侵蚀缩放", "type": "DOUBLE", "default": 0.25, "value": 0.2, "desc": "影响大陆地形侵蚀尺度。", "min": 0.01, "max": 2.0},
  {"id": "ocean_depth", "group": "Tectonic", "name": "海洋深度", "type": "DOUBLE", "default": -0.15, "value": -0.15, "desc": "数值越低海洋越深。", "min": -2.0, "max": 0.0},
  {"id": "vertical_scale", "group": "Tectonic", "name": "垂直缩放", "type": "DOUBLE", "default": 1.1, "value": 1.2, "desc": "影响整体高度起伏。", "min": 0.25, "max": 4.0},
  {"id": "custom_structures", "group": "Terralith", "name": "自定义结构", "type": "BOOLEAN", "default": true, "value": true, "desc": "terralith.json modules.custom_structures。"},
  {"id": "skylands", "group": "Terralith", "name": "空岛模块", "type": "BOOLEAN", "default": true, "value": true, "desc": "terralith.json modules.skylands。"},
  {"id": "terrain_slabs", "group": "Terralith", "name": "地形台阶", "type": "BOOLEAN", "default": true, "value": true, "desc": "terralith.json modules.terrain_slabs。"},
  {"id": "vanilla_stone_gen", "group": "Terralith", "name": "原版石头生成", "type": "BOOLEAN", "default": false, "value": false, "desc": "terralith.json modules.vanilla_stone_gen。"},
  {"id": "breaks_seed_parity", "group": "Lithostitched", "name": "允许破坏种子一致性", "type": "BOOLEAN", "default": true, "value": true, "desc": "lithostitched.json breaks_seed_parity。"},
  {"id": "log_debug_messages", "group": "Lithostitched", "name": "调试日志", "type": "BOOLEAN", "default": false, "value": false, "desc": "lithostitched.json log_debug_messages。"},
  {"id": "disable_all_structures", "group": "Structurify", "name": "禁用全部结构", "type": "BOOLEAN", "default": false, "value": false, "desc": "structurify.json general.disable_all_structures。"},
  {"id": "prevent_structure_overlap", "group": "Structurify", "name": "阻止结构重叠", "type": "BOOLEAN", "default": false, "value": false, "desc": "structurify.json general.prevent_structure_overlap。"},
  {"id": "enable_global_spacing_and_separation_modifier", "group": "Structurify", "name": "启用全局间距倍率", "type": "BOOLEAN", "default": true, "value": true, "desc": "structurify.json general.enable_global_spacing_and_separation_modifier。"},
  {"id": "global_spacing_and_separation_modifier", "group": "Structurify", "name": "全局结构间距倍率", "type": "DOUBLE", "default": 1.5, "value": 1.5, "desc": "数值越大结构越稀疏，越小越密集。", "min": 0.25, "max": 8.0},
  {"id": "generatesmallVillage", "group": "CTOV", "name": "小型村庄", "type": "BOOLEAN", "default": true, "value": true, "desc": "ctov.json structures.generatesmallVillage。"},
  {"id": "generatemediumVillage", "group": "CTOV", "name": "中型村庄", "type": "BOOLEAN", "default": true, "value": true, "desc": "ctov.json structures.generatemediumVillage。"},
  {"id": "generatelargeVillage", "group": "CTOV", "name": "大型村庄", "type": "BOOLEAN", "default": true, "value": true, "desc": "保留大型村庄时这里应保持开启。"},
  {"id": "generatePillagerOutpost", "group": "CTOV", "name": "掠夺者前哨站", "type": "BOOLEAN", "default": true, "value": true, "desc": "ctov.json structures.generatePillagerOutpost。"},
  {"id": "smallVillageWeight", "group": "CTOV", "name": "小型村庄权重", "type": "INT", "default": 10, "value": 10, "desc": "越高越常见。", "min": 0.0, "max": 100.0},
  {"id": "mediumVillageWeight", "group": "CTOV", "name": "中型村庄权重", "type": "INT", "default": 4, "value": 4, "desc": "越高越常见。", "min": 0.0, "max": 100.0},
  {"id": "largeVillageWeight", "group": "CTOV", "name": "大型村庄权重", "type": "INT", "default": 1, "value": 1, "desc": "越高越常见，也会增加结构生成压力。", "min": 0.0, "max": 100.0},
  {"id": "OutpostWeight", "group": "CTOV", "name": "前哨站权重", "type": "INT", "default": 1, "value": 1, "desc": "越高越常见。", "min": 0.0, "max": 100.0}
]
