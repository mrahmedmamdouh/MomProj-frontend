package com.evelolvetech.momproj

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.global.error.GlobalErrorBottomSheet
import com.evelolvetech.momproj.navigation.NavigationHost
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel
import com.evelolvetech.momproj.shared.language.domain.Language
import com.evelolvetech.momproj.shared.language.domain.toLocale
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    val languagePreferences: ILanguagePreferences = koinInject()
    val globalErrorViewModel: GlobalErrorViewModel = koinInject()
    val currentLanguage by languagePreferences.observeLanguage()
        .collectAsStateWithLifecycle(initialValue = Language.ENGLISH)
    val globalErrorState by globalErrorViewModel.uiState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current

    val locale = when (currentLanguage) {
        Language.ARABIC -> currentLanguage.toLocale()
        Language.ENGLISH -> currentLanguage.toLocale()
    }

    val newConfiguration = Configuration(configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }

    CompositionLocalProvider(
        LocalConfiguration provides newConfiguration
    ) {
        MaterialTheme {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                NavigationHost()

                LaunchedEffect(globalErrorState.isVisible) {
                    println("App.kt: GlobalErrorState visibility changed - isVisible=${globalErrorState.isVisible}")
                }

                if (globalErrorState.isVisible) {
                    println("App.kt: Showing GlobalErrorBottomSheet")
                    GlobalErrorBottomSheet(
                        viewModel = globalErrorViewModel
                    )
                }
            }
        }
    }
}