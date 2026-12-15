# 来源与改动

- Kotlin 菜单和几何代码、原始 10 项测试取自 [EarStats v2.1.0](https://github.com/aci825223/EarStats/tree/448175b)。EarStats 的 MIT 许可与署名见本包 LICENSE。
- 上游动效参考 [FlClash](https://github.com/concord-net/FlClash) 和 [prism_ui](https://github.com/chen08209/prism_ui)。本包使用 EarStats 的 Kotlin 实现，没有附带 Flutter 工程。
- 背景采样与折射依赖 [AndroidLiquidGlass / Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)。Compose、Material、AndroidX、Backdrop 等依赖由 Gradle 解析。Gradle Wrapper 随源码提供，见 [Gradle 许可](https://github.com/gradle/gradle/blob/master/LICENSE)。
- 本次提取保留几何运算、弹簧参数、路径修复及 AGSL 源码。增加着色器编译兼容性检查。菜单改用 Material 3 颜色，新增全屏宿主、快捷按钮、独立示例和会话边界测试。第三方项目的许可与署名以各自上游为准。
