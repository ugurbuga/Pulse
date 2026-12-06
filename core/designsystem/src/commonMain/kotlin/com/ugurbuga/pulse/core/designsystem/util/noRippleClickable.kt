package com.ugurbuga.pulse.core.designsystem.util

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalFocusManager

fun Modifier.noRippleClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    this.then(
        Modifier.clickable(
            enabled = enabled,
            indication = null,
            interactionSource = interactionSource
        ) {
            focusManager.clearFocus()
            onClick()
        }
    )
}
