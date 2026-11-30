package com.music.bitchord.ui.haptics

import androidx.compose.runtime.Composable
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

actual class Haptics {
    actual fun play(haptic: Haptic) {
        val style = when (haptic) {
            Haptic.Tick -> UIImpactFeedbackStyle.UIImpactFeedbackStyleLight
            Haptic.Tap, Haptic.Select -> UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium
            else -> UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy
        }
        UIImpactFeedbackGenerator(style).impactOccurred()
    }
}

private val IosHaptics = Haptics()

@Composable
actual fun rememberHaptics(): Haptics = IosHaptics
