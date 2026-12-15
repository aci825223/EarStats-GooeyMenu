package dev.earstats.gooey

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/** Wrap the whole window once, outside Scaffold padding and scrolling containers. */
@Composable
fun GooeyMenuHost(
    modifier: Modifier = Modifier,
    animationSpeed: Float = 0.75f,
    glass: Boolean = true,
    state: GooeyPopupHostState = rememberGooeyPopupHostState(),
    content: @Composable BoxScope.() -> Unit
) {
    val background = MaterialTheme.colorScheme.background
    val backdrop = if (glass) rememberLayerBackdrop {
        drawRect(background)
        drawContent()
    } else null
    Box(modifier.fillMaxSize()) {
        val layer = if (backdrop == null) Modifier else Modifier.layerBackdrop(backdrop)
        CompositionLocalProvider(LocalGooeyPopupHost provides state) {
            Box(Modifier.fillMaxSize().then(layer), content = content)
        }
        // The overlay must stay outside the captured layer to avoid sampling itself.
        GooeyPopupHostOverlay(state, backdrop, animationSpeed)
    }
}

/** Give each visible button in a host a stable, unique triggerId. */
@Composable
fun GooeyMenuButton(
    triggerId: String,
    items: List<GooeyMenuItem>,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.MoreVert,
    contentDescription: String = "更多操作",
    alignment: GooeyMenuAlignment = GooeyMenuAlignment.End
) {
    val colors = MaterialTheme.colorScheme
    val tint = colors.onSurface
    GooeyPopupTriggerAnchor(triggerId, modifier, anchorCornerRadius = 24.dp) { open, hidden ->
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(colors.surfaceContainerHigh)
                .clickable(enabled = items.isNotEmpty() && !hidden, role = Role.Button) {
                    open(items, icon, tint, null, alignment)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription, Modifier.size(20.dp), tint)
        }
    }
}
