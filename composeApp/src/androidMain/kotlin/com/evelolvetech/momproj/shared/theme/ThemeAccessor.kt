package com.evelolvetech.momproj.shared.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ExtendedColorScheme(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val neutral: Color,
    val onNeutral: Color,
    val neutralContainer: Color,
    val onNeutralContainer: Color,
    val momPink: Color,
    val onMomPink: Color,
    val momPinkContainer: Color,
    val onMomPinkContainer: Color,
    val doctorBlue: Color,
    val onDoctorBlue: Color,
    val doctorBlueContainer: Color,
    val onDoctorBlueContainer: Color,
)

val LocalExtendedColorScheme = staticCompositionLocalOf {
    ExtendedColorScheme(
        success = Color.Unspecified,
        onSuccess = Color.Unspecified,
        successContainer = Color.Unspecified,
        onSuccessContainer = Color.Unspecified,
        warning = Color.Unspecified,
        onWarning = Color.Unspecified,
        warningContainer = Color.Unspecified,
        onWarningContainer = Color.Unspecified,
        info = Color.Unspecified,
        onInfo = Color.Unspecified,
        infoContainer = Color.Unspecified,
        onInfoContainer = Color.Unspecified,
        neutral = Color.Unspecified,
        onNeutral = Color.Unspecified,
        neutralContainer = Color.Unspecified,
        onNeutralContainer = Color.Unspecified,
        momPink = Color.Unspecified,
        onMomPink = Color.Unspecified,
        momPinkContainer = Color.Unspecified,
        onMomPinkContainer = Color.Unspecified,
        doctorBlue = Color.Unspecified,
        onDoctorBlue = Color.Unspecified,
        doctorBlueContainer = Color.Unspecified,
        onDoctorBlueContainer = Color.Unspecified,
    )
}

@Composable
@ReadOnlyComposable
fun extendedColorScheme(): ExtendedColorScheme = LocalExtendedColorScheme.current

object MomProjThemeAccessor {
    
    val colorScheme @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    val typography @Composable @ReadOnlyComposable get() = MaterialTheme.typography
    val shapes @Composable @ReadOnlyComposable get() = MaterialTheme.shapes
    val extended @Composable @ReadOnlyComposable get() = extendedColorScheme()
    
    val colors @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    val icons get() = MomProjIcons
    
    val primary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
    val onPrimary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary
    val primaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimaryContainer
    
    val secondary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondary
    val onSecondary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondary
    val secondaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondaryContainer
    
    val tertiary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiary
    val onTertiary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onTertiary
    val tertiaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onTertiaryContainer
    
    val error @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.error
    val onError @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onError
    val errorContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.errorContainer
    val onErrorContainer @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onErrorContainer
    
    val background @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
    val onBackground @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onBackground
    val surface @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface
    val onSurface @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface
    val surfaceVariant @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
    
    val outline @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
    val outlineVariant @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant
    val scrim @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.scrim
    
    val inverseSurface @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.inverseSurface
    val inverseOnSurface @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.inverseOnSurface
    val inversePrimary @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.inversePrimary
    
    val success @Composable @ReadOnlyComposable get() = extendedColorScheme().success
    val onSuccess @Composable @ReadOnlyComposable get() = extendedColorScheme().onSuccess
    val successContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().successContainer
    val onSuccessContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onSuccessContainer
    
    val warning @Composable @ReadOnlyComposable get() = extendedColorScheme().warning
    val onWarning @Composable @ReadOnlyComposable get() = extendedColorScheme().onWarning
    val warningContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().warningContainer
    val onWarningContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onWarningContainer
    
    val info @Composable @ReadOnlyComposable get() = extendedColorScheme().info
    val onInfo @Composable @ReadOnlyComposable get() = extendedColorScheme().onInfo
    val infoContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().infoContainer
    val onInfoContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onInfoContainer
    
    val neutral @Composable @ReadOnlyComposable get() = extendedColorScheme().neutral
    val onNeutral @Composable @ReadOnlyComposable get() = extendedColorScheme().onNeutral
    val neutralContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().neutralContainer
    val onNeutralContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onNeutralContainer
    
    val momPink @Composable @ReadOnlyComposable get() = extendedColorScheme().momPink
    val onMomPink @Composable @ReadOnlyComposable get() = extendedColorScheme().onMomPink
    val momPinkContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().momPinkContainer
    val onMomPinkContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onMomPinkContainer
    
    val doctorBlue @Composable @ReadOnlyComposable get() = extendedColorScheme().doctorBlue
    val onDoctorBlue @Composable @ReadOnlyComposable get() = extendedColorScheme().onDoctorBlue
    val doctorBlueContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().doctorBlueContainer
    val onDoctorBlueContainer @Composable @ReadOnlyComposable get() = extendedColorScheme().onDoctorBlueContainer
}