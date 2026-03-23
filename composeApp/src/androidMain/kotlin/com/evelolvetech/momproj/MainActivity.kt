package com.evelolvetech.momproj

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.shared.language.domain.Language
import com.evelolvetech.momproj.shared.language.domain.toLocale
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import org.koin.compose.koinInject
import org.koin.java.KoinJavaComponent.inject
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val languagePreferences: ILanguagePreferences by inject(ILanguagePreferences::class.java)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        applyLanguageToActivity()
        
        setContent {
            AppWithLanguageHandling()
        }
    }

    override fun onResume() {
        super.onResume()
        applyLanguageToActivity()
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase?.let { updateContextLocale(it) })
    }

    private fun updateContextLocale(context: Context): Context {
        val currentLanguage = languagePreferences.getLanguageSync()
        val locale = currentLanguage.toLocale()

        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }

    private fun applyLanguageToActivity() {
        val currentLanguage = languagePreferences.getLanguageSync()
        val locale = currentLanguage.toLocale()

        Locale.setDefault(locale)
        val configuration = Configuration(resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }
    
    fun updateLanguageConfiguration(language: Language) {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        
        val configuration = Configuration(resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }
}

@Composable
fun AppWithLanguageHandling() {
    val languagePreferences: ILanguagePreferences = koinInject()
    val currentLanguage by languagePreferences.observeLanguage().collectAsStateWithLifecycle(initialValue = Language.ENGLISH)
    val context = LocalContext.current
    
    LaunchedEffect(currentLanguage) {
        val activity = context as? MainActivity
        activity?.updateLanguageConfiguration(currentLanguage)
    }
    
    val layoutDirection = when (currentLanguage) {
        Language.ARABIC -> LayoutDirection.Rtl
        Language.ENGLISH -> LayoutDirection.Ltr
    }
    
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        App()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}