package com.raintegration.core.designsystem.theme

import androidx.compose.ui.graphics.Color

enum class ButtonTone(val main: Color, val deep: Color) {
    PRIMARY(main = RaColors.Primary, deep = RaColors.PrimaryDeep),
    DANGER(main = RaColors.ErrorText, deep = RaColors.ErrorDeep),
}
