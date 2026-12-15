package dev.earstats.gooey.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.earstats.gooey.*
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Sample() }
    }
}

@Composable
private fun Sample() {
    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    var glass by rememberSaveable { mutableStateOf(true) }
    var favorite by rememberSaveable { mutableStateOf(false) }
    var speed by rememberSaveable { mutableFloatStateOf(0.75f) }
    val schemes = if (dark) darkColorScheme(
        primary = Color(0xFFB3A3FF), background = Color(0xFF10101B),
        surface = Color(0xFF1C1A28), surfaceContainerHigh = Color(0xFF312E44)
    ) else lightColorScheme(
        primary = Color(0xFF5642C6), background = Color(0xFFF5F4FF),
        surface = Color(0xFFFCFAFF), surfaceContainerHigh = Color.White
    )
    MaterialTheme(colorScheme = schemes) {
        GooeyMenuHost(animationSpeed = speed, glass = glass) {
            val speeds = listOf(0.4f, 0.75f, 1f, 1.5f).map { factor ->
                GooeyMenuItem("speed-$factor", "${factor}×", selected = speed == factor,
                    runImmediately = false, onClick = { speed = factor })
            }
            val menu = listOf(
                GooeyMenuItem("speed", "动画速度", icon = Icons.Rounded.Settings,
                    subtitle = "当前 ${speed}×", submenuItems = speeds),
                GooeyMenuItem("theme", "界面主题", accentDot = schemes.primary,
                    submenuItems = listOf(
                        GooeyMenuItem("light", "浅色", selected = !dark, onClick = { dark = false }),
                        GooeyMenuItem("dark", "深色", selected = dark, onClick = { dark = true })
                    )),
                GooeyMenuItem("favorite", if (favorite) "取消收藏" else "收藏效果",
                    icon = Icons.Rounded.Favorite, selected = favorite, onClick = { favorite = !favorite })
            )
            Column(Modifier.fillMaxSize().background(schemes.background)
                .safeDrawingPadding().padding(horizontal = 24.dp, vertical = 20.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("EarStats", fontWeight = FontWeight.Bold, fontSize = 22.sp,
                        color = schemes.onSurface, modifier = Modifier.weight(1f))
                    GooeyMenuButton("top", menu, contentDescription = "打开液滴菜单")
                }
                Spacer(Modifier.height(28.dp))
                Text("液滴菜单", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = schemes.onSurface)
                Text("点击右上角，试试二级菜单。", fontSize = 16.sp, color = schemes.onSurfaceVariant)
                Canvas(Modifier.weight(1f).fillMaxWidth()) {
                    val radius = size.minDimension * 0.45f
                    val shade = Brush.linearGradient(listOf(Color(0xFF3CC9E6), Color(0xFF7355FF), Color(0xFFFF6CB8)))
                    repeat(96) { i ->
                        val a = (Math.PI * i / 48).toFloat()
                        val dir = Offset(cos(a), sin(a))
                        val len = 0.72f + 0.18f * sin(4*a) + 0.08f * sin(9*a)
                        drawLine(shade, center + dir * (radius * 0.41f),
                            center + dir * (radius * len), radius * 0.019f, StrokeCap.Round)
                    }
                }
                if (favorite) Text("已收藏", color = schemes.primary, fontWeight = FontWeight.Medium)
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("背景折射", color = schemes.onSurface, modifier = Modifier.weight(1f))
                    Switch(checked = glass, onCheckedChange = { glass = it })
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    GooeyMenuButton("bottom", speeds, icon = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "从底部选择速度", alignment = GooeyMenuAlignment.Start)
                    Spacer(Modifier.width(12.dp))
                    Text("动画速度  ${speed}×", color = schemes.onSurface)
                }
            }
        }
    }
}
