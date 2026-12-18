## 变更说明

请简述本次 PR 的改动内容与原因。

## 影响范围

- [ ] Cloth Config 配置项读写（Tectonic / Terralith / Lithostitched / Structurify / CTOV）
- [ ] 创建世界界面注入与横排按钮整理（`CreateWorldGameTabMixin` / `CreateWorldScreenMixin`）
- [ ] 文档 / 构建脚本

## 自检清单

- [ ] 已确认 `.\gradlew.bat clean build -x test --offline` 编译通过
- [ ] 未改动 intermediary 映射方案与 `processResources` 原样拷贝行为（详见 `RECOVERY.md`）
- [ ] 若新增配置映射，已同步更新 `docs/guide/configuration.md`
- [ ] 未提交任何 `build/`、`_jvm/`、日志或个人本地路径
