package com.evelolvetech.momproj.shared.localization

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import shared.localization.LocalizedColor

fun getAndroidColor(key: String, colorScheme: ColorScheme): Color {
    return when (key) {
        LocalizedColor.MD_THEME_LIGHT_PRIMARY.key -> colorScheme.primary
        LocalizedColor.MD_THEME_LIGHT_ONPRIMARY.key -> colorScheme.onPrimary
        LocalizedColor.MD_THEME_LIGHT_PRIMARYCONTAINER.key -> colorScheme.primaryContainer
        LocalizedColor.MD_THEME_LIGHT_ONPRIMARYCONTAINER.key -> colorScheme.onPrimaryContainer
        LocalizedColor.MD_THEME_LIGHT_SECONDARY.key -> colorScheme.secondary
        LocalizedColor.MD_THEME_LIGHT_ONSECONDARY.key -> colorScheme.onSecondary
        LocalizedColor.MD_THEME_LIGHT_SECONDARYCONTAINER.key -> colorScheme.secondaryContainer
        LocalizedColor.MD_THEME_LIGHT_ONSECONDARYCONTAINER.key -> colorScheme.onSecondaryContainer
        LocalizedColor.MD_THEME_LIGHT_TERTIARY.key -> colorScheme.tertiary
        LocalizedColor.MD_THEME_LIGHT_ONTERTIARY.key -> colorScheme.onTertiary
        LocalizedColor.MD_THEME_LIGHT_TERTIARYCONTAINER.key -> colorScheme.tertiaryContainer
        LocalizedColor.MD_THEME_LIGHT_ONTERTIARYCONTAINER.key -> colorScheme.onTertiaryContainer
        LocalizedColor.MD_THEME_LIGHT_ERROR.key -> colorScheme.error
        LocalizedColor.MD_THEME_LIGHT_ERRORCONTAINER.key -> colorScheme.errorContainer
        LocalizedColor.MD_THEME_LIGHT_ONERROR.key -> colorScheme.onError
        LocalizedColor.MD_THEME_LIGHT_ONERRORCONTAINER.key -> colorScheme.onErrorContainer
        LocalizedColor.MD_THEME_LIGHT_BACKGROUND.key -> colorScheme.background
        LocalizedColor.MD_THEME_LIGHT_ONBACKGROUND.key -> colorScheme.onBackground
        LocalizedColor.MD_THEME_LIGHT_SURFACE.key -> colorScheme.surface
        LocalizedColor.MD_THEME_LIGHT_ONSURFACE.key -> colorScheme.onSurface
        LocalizedColor.MD_THEME_LIGHT_SURFACEVARIANT.key -> colorScheme.surfaceVariant
        LocalizedColor.MD_THEME_LIGHT_ONSURFACEVARIANT.key -> colorScheme.onSurfaceVariant
        LocalizedColor.MD_THEME_LIGHT_OUTLINE.key -> colorScheme.outline
        LocalizedColor.MD_THEME_LIGHT_INVERSEONSURFACE.key -> colorScheme.inverseOnSurface
        LocalizedColor.MD_THEME_LIGHT_INVERSESURFACE.key -> colorScheme.inverseSurface
        LocalizedColor.MD_THEME_LIGHT_INVERSEPRIMARY.key -> colorScheme.inversePrimary
        LocalizedColor.MD_THEME_LIGHT_OUTLINEVARIANT.key -> colorScheme.outlineVariant
        LocalizedColor.MD_THEME_LIGHT_SCRIM.key -> colorScheme.scrim
        LocalizedColor.SUCCESS.key -> Color("#4CAF50".toColorInt())
        LocalizedColor.SUCCESS_CONTAINER.key -> Color("#C8E6C9".toColorInt())
        LocalizedColor.ON_SUCCESS.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_SUCCESS_CONTAINER.key -> Color("#1B5E20".toColorInt())
        LocalizedColor.WARNING.key -> Color("#FF9800".toColorInt())
        LocalizedColor.WARNING_CONTAINER.key -> Color("#FFE0B2".toColorInt())
        LocalizedColor.ON_WARNING.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_WARNING_CONTAINER.key -> Color("#E65100".toColorInt())
        LocalizedColor.INFO.key -> Color("#2196F3".toColorInt())
        LocalizedColor.INFO_CONTAINER.key -> Color("#BBDEFB".toColorInt())
        LocalizedColor.ON_INFO.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_INFO_CONTAINER.key -> Color("#0D47A1".toColorInt())
        LocalizedColor.NEUTRAL.key -> Color("#9E9E9E".toColorInt())
        LocalizedColor.NEUTRAL_CONTAINER.key -> Color("#F5F5F5".toColorInt())
        LocalizedColor.ON_NEUTRAL.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_NEUTRAL_CONTAINER.key -> Color("#424242".toColorInt())
        LocalizedColor.MOM_PINK.key -> Color("#E91E63".toColorInt())
        LocalizedColor.MOM_PINK_CONTAINER.key -> Color("#FCE4EC".toColorInt())
        LocalizedColor.ON_MOM_PINK.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_MOM_PINK_CONTAINER.key -> Color("#880E4F".toColorInt())
        LocalizedColor.DOCTOR_BLUE.key -> Color("#2196F3".toColorInt())
        LocalizedColor.DOCTOR_BLUE_CONTAINER.key -> Color("#E3F2FD".toColorInt())
        LocalizedColor.ON_DOCTOR_BLUE.key -> Color("#FFFFFF".toColorInt())
        LocalizedColor.ON_DOCTOR_BLUE_CONTAINER.key -> Color("#0D47A1".toColorInt())
        LocalizedColor.ERROR_SYSTEM_COLOR.key -> Color("#FF5722".toColorInt())
        LocalizedColor.ERROR_AUTH_COLOR.key -> Color("#F44336".toColorInt())
        LocalizedColor.ERROR_USER_COLOR.key -> Color("#E91E63".toColorInt())
        LocalizedColor.ERROR_VALIDATION_COLOR.key -> Color("#FF9800".toColorInt())
        LocalizedColor.ERROR_ECOMMERCE_COLOR.key -> Color("#9C27B0".toColorInt())
        LocalizedColor.ERROR_CART_COLOR.key -> Color("#673AB7".toColorInt())
        LocalizedColor.ERROR_ORDER_COLOR.key -> Color("#3F51B5".toColorInt())
        LocalizedColor.ERROR_PAYMENT_COLOR.key -> Color("#F44336".toColorInt())
        else -> colorScheme.primary
    }
}
