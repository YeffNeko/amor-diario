package com.example.amordiario.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.foundation.clickable
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager

@Composable
fun rememberPlaySound(): (AppSoundEffect) -> Unit {
    val soundManager = LocalSoundManager.current
    return remember(soundManager) {
        { effect -> soundManager?.play(effect) }
    }
}

fun Modifier.soundClickable(
    effect: AppSoundEffect = AppSoundEffect.TAP,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val soundManager = LocalSoundManager.current
    clickable(enabled = enabled) {
        soundManager?.play(effect)
        onClick()
    }
}
