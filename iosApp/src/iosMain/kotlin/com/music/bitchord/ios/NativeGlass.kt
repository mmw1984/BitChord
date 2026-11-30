package com.music.bitchord.ios

import androidx.compose.foundation.layout.Box

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSClassFromString
import platform.UIKit.UIBlurEffect
import platform.UIKit.UIBlurEffectStyle
import platform.UIKit.UIGlassEffect
import platform.UIKit.UIGlassEffectStyle
import platform.UIKit.UIVisualEffectView

@OptIn(ExperimentalForeignApi::class)
@Composable
fun NativeGlass(modifier: Modifier = Modifier, cornerRadius: Dp) {
    UIKitView(
        factory = {
            val effect = if (NSClassFromString("UIGlassEffect") != null) {
                UIGlassEffect.effectWithStyle(UIGlassEffectStyle.UIGlassEffectStyleClear)
            } else {
                UIBlurEffect.effectWithStyle(UIBlurEffectStyle.UIBlurEffectStyleSystemMaterialDark)
            }
            UIVisualEffectView(effect = effect).apply {
                layer.cornerRadius = cornerRadius.value.toDouble()
                clipsToBounds = true
            }
        },
        modifier = modifier,
        properties = UIKitInteropProperties(
            isInteractive = false,
            isNativeAccessibilityEnabled = false,
        ),
    )
}

@Composable
fun GlassCapsule(
    shape: Shape,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.clip(shape)) {
        NativeGlass(Modifier.matchParentSize(), cornerRadius)
        content()
    }
}
