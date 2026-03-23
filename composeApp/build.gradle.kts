import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.kotlinx.coroutines.android)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.android)
            implementation(libs.coil.compose)
        }
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(projects.shared)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.evelolvetech.momproj"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.evelolvetech.momproj"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Task to generate Android strings from CSV
tasks.register("generateAndroidStrings", Exec::class) {
    group = "localization"
    description = "Generate Android strings.xml files from CSV"
    
    val csvFile = File(project.rootDir, "localization/strings_master.csv")
    val pythonScript = File(project.rootDir, "localization/scripts/generate_android_strings.py")
    val outputDir = File(project.projectDir, "src/androidMain/res")
    
    inputs.file(csvFile)
    inputs.file(pythonScript)
    outputs.dir(outputDir)
    
    workingDir = File(project.rootDir, "localization/scripts")
    commandLine("python3", "generate_android_strings.py")
    
    doFirst {
        println("🔄 Generating Android strings from CSV...")
    }
    
    doLast {
        println("✅ Android strings generated successfully!")
    }
}

// Run string generation before Android compilation
tasks.named("preBuild") {
    dependsOn("generateAndroidStrings")
}

dependencies {
    debugImplementation(compose.uiTooling)
}
