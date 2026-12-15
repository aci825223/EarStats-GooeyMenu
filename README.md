# EarStats Gooey Menu · 液滴菜单

Android Jetpack Compose 弹出菜单，提取自 [耳迹 EarStats](https://github.com/aci825223/EarStats)。点击按钮时，菜单从按钮边缘拉伸展开。轻点空白处，菜单沿原路收回。

**[下载演示 APK](https://github.com/aci825223/EarStats-GooeyMenu/releases/download/v1.0.0/EarStats-GooeyMenu-1.0.0-demo.apk)** · [接入示例](#接入自己的应用) · [组件源码](gooey/src/main/java/dev/earstats/gooey/) · [v1.0.0 发布页与校验值](https://github.com/aci825223/EarStats-GooeyMenu/releases/tag/v1.0.0)

<p align="center">
  <img src="./menu-preview.gif" alt="菜单从右上角按钮展开，进入动画速度子菜单，再返回并收回按钮" width="480">
</p>

上图由演示工程在 Robolectric 中逐帧渲染，展示兼容模式的轮廓和回弹。完整玻璃折射请在支持 AGSL 的 Android 13 或更高版本设备上体验。

- 支持多级菜单，系统返回键逐层返回。按钮靠近屏幕底部时，菜单自动向上展开。
- 支持图标、勾选、彩色圆点、副标题、长列表滚动和 Material 3 深浅配色。
- 运行最低要求为 Android 8.0（API 26），无需 EarStats、Root 或额外业务服务。

## 先跑示例

在 Android Studio 中打开含 settings.gradle.kts 的根目录，等待同步完成，选择 demo 运行。首次构建需要下载依赖。验证环境为 JDK 21、Android SDK 37.2、Build Tools 37.0.0，目标设备为 Android 8.0（API 26）及以上。示例包名为 dev.earstats.gooey.demo，独立于 EarStats。

- 右上角点三点，进入「动画速度」，查看当前勾选项。点「返回」或系统返回键逐级退回，点菜单外直接关闭。
- 在「界面主题」切换深浅色。「收藏效果」用于演示即时回调。
- 点左下角按钮向上弹出，选 0.4× 可慢看拉伸和回吸。速度在收起后更新。
- 关闭「背景折射」可只看形变。开启时，支持运行时着色器的 Android 13 及以上设备使用 AGSL 折射。较旧系统或不支持该着色器的渲染器保留轮廓和弹簧动画，实际模糊能力取决于系统。初始化时若着色器编译失败，Logcat 中会出现 GooeyMenu 警告。

Windows PowerShell 构建命令如下。macOS 或 Linux 可将命令开头换成 ./gradlew。

```powershell
.\gradlew.bat :gooey:testDebugUnitTest :gooey:assembleRelease :demo:assembleDebug
```

演示安装包在 `demo/build/outputs/apk/debug/demo-debug.apk`，组件库在 `gooey/build/outputs/aar/gooey-release.aar`。AAR 不包含传递依赖，使用时需自行添加 [库模块声明的依赖](gooey/build.gradle.kts)。建议优先接入源码模块。

## 接入自己的应用

1. 把整个 `gooey/` 复制到已有 Android Compose 项目根目录。保留原项目的 app、Gradle Wrapper 和设置。模块使用 AGP 9 的内置 Kotlin 与 Kotlin Compose 插件，示例根工程锁定 AGP 9.5.3、Kotlin 2.4.21。已有工程需提供兼容的 Android Library、Compose 插件和 Google、Maven Central 仓库。
2. 在现有 `settings.gradle.kts` 加 `include(":gooey")`，在应用模块的 `dependencies` 中加 `implementation(project(":gooey"))`，再同步 Gradle。
3. 在页面最外层放一个 `GooeyMenuHost`。它需要铺满可用窗口，放在 Scaffold、滚动列表和安全区内边距外面。把以下代码放在 Kotlin 文件的 package 声明之后，在 MaterialTheme 中调用 ExampleScreen()。

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.earstats.gooey.*

@Composable
fun ExampleScreen() {
    var selected by remember { mutableStateOf("蓝色") }
    GooeyMenuHost {
        GooeyMenuButton(
            triggerId = "toolbar.more",
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp),
            items = listOf(
                GooeyMenuItem(
                    id = "color", label = "选择颜色", subtitle = selected,
                    submenuItems = listOf("蓝色", "紫色").map { name ->
                        GooeyMenuItem(
                            id = name, label = name, selected = name == selected,
                            onClick = { selected = name }
                        )
                    }
                )
            )
        )
    }
}
```

完整交互请看 [MainActivity.kt](demo/src/main/java/dev/earstats/gooey/demo/MainActivity.kt)。自定义按钮时，让锚点贴合按钮本身，避免把整行空白计入起始轮廓。

## 常用调整

| 想改什么 | 改哪里 |
| --- | --- |
| 整体速度 | GooeyMenuHost(animationSpeed = 0.75f)，范围 0.4 到 1.5，数值越大越快 |
| 关闭背景采样 | GooeyMenuHost(glass = false)，仍保留黏连动画 |
| 替换图标、调整菜单与按钮的对齐方式 | GooeyMenuButton 的 icon、contentDescription 和 alignment 参数 |
| 收起后再导航、打开对话框 | 叶子项设置 runImmediately = false。若按钮提前离开页面，未执行的延迟回调会被取消 |
| 换成文字或自绘按钮 | 在 GooeyPopupTriggerAnchor 中绘制控件，点击时调用 open(items, icon, tint, label, alignment)。参数中的图标、文本会用于过渡动画 |
| 控制回弹、液滴粗细 | GooeyMorphGeometry.kt 内的 OpenSpring、CornersSpring、DropletSpring 和 dropletBlendDp，默认融合宽度 28dp |
| 调整折射 | GooeyPopupMenu.kt 内的 DropletGlass 和 GOOEY_LIQUID_GLASS_AGSL。几何函数和着色器中的平滑并集要保持一致 |

同一宿主内每个 triggerId 要唯一且稳定。同一层的菜单项 id 也应唯一。菜单打开时保存当次条目，下一次展开时读取新状态。有子项的条目用于进入下一层，业务回调放在叶子项上。对话框等独立窗口要各自包一层宿主。

## 只取算法或手工接入

三个文件在 `gooey/src/main/java/dev/earstats/gooey/`。几何部分只用 Compose 的动画与图形类型，输入坐标为像素，时间为秒。需要完整菜单时请一起复制三个文件，并按 `gooey/build.gradle.kts` 引入依赖。含下拉操作、返回处理和玻璃层的完整示例无需耳迹、Root、LSPosed 或数据库。此工程面向 Android Jetpack Compose，其他 UI 框架需移植绘制与输入逻辑。

## 源码导读

| 文件 | 用途 |
| --- | --- |
| [GooeyMenu.kt](gooey/src/main/java/dev/earstats/gooey/GooeyMenu.kt) | 全屏宿主、快捷按钮与背景采样 |
| [GooeyPopupMenu.kt](gooey/src/main/java/dev/earstats/gooey/GooeyPopupMenu.kt) | 锚点定位、菜单层级、返回处理、AGSL 折射及兼容绘制 |
| [GooeyMorphGeometry.kt](gooey/src/main/java/dev/earstats/gooey/GooeyMorphGeometry.kt) | 弹簧、液滴轮廓与展开和收回的几何计算 |

## 许可与致谢

本项目沿用 EarStats 的 [MIT 许可](LICENSE)。动效参考 FlClash 和 prism_ui，背景折射使用 Kyant0 的 Backdrop。详见 [来源与改动](NOTICE.md)。
