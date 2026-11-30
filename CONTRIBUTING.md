# 贡献指南

感谢你考虑为 PocketKit 做贡献！

## 原则

1. **不引入网络权限**：任何新功能都必须能在完全离线状态下工作。
2. **不引入广告、统计、崩溃上报 SDK**。
3. **保持轻量**：优先使用平台标准库与 Jetpack 官方组件。
4. **本地化优先**：用户数据不得离开设备。

## 提交工具

1. 在 `app/src/main/java/com/pocketkit/app/tools/<category>/` 下新增 Composable 页面。
2. 在 `ToolCatalog.kt` 中注册工具元数据（id、标题、描述、分类、图标、主题色）。
3. 在 `AppNavigation.kt` 中把 id 映射到新页面。
4. 更新 `README.md` 与 `README_EN.md` 的工具清单。

## 代码风格

- 遵循 Kotlin 官方编码规范。
- 所有面向用户的文案默认使用中文，关键术语保留英文。
- 提交前执行 `./gradlew assembleDebug` 确认构建通过。

## Pull Request

- 一个 PR 只做一件事。
- 描述清楚"为什么改"以及"如何验证"。
- 涉及 UI 变更时请附上截图或录屏。

## Issue

提交 Bug 时请提供：设备型号、Android 版本、复现步骤、期望行为。
