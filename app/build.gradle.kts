import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import com.toolkit.plugs.AppEnvironmentParameters
import com.toolkit.plugs.setupSigningConfigs

plugins {
    alias(libs.plugins.toolkit.application)
    alias(libs.plugins.toolkit.di.hilt)
    alias(libs.plugins.toolkit.room)
    alias(libs.plugins.toolkit.network)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.gms)
    alias(libs.plugins.toolkit.firebase)
    alias(libs.plugins.toolkit.supabase)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.firebase.appdistribution)
}

android {
    namespace = "com.vald3nir.cici"
    defaultConfig {
        applicationId = namespace
        versionCode = 1
        versionName = "2026.1.0"
        buildConfigField("int", "DB_VERSION", versionCode.toString())
        buildConfigField("boolean", "ENABLE_API_MOCK", false.toString())
        buildConfigField("String", "BASE_API", "\"http://192.168.1.29:17020/api/\"")
    }
    val parameters = AppEnvironmentParameters.from(envFilePath = "/home/vald3nir/Documentos/GitHub/environments/app-smart-house/param.env")
    setupSigningConfigs(parameters = parameters)
    buildTypes.configureEach {
        extensions.configure<CrashlyticsExtension> {
            mappingFileUploadEnabled = false
        }
    }
}

dependencies {
    implementation(project(":toolkit:core"))
    implementation(project(":toolkit:libs:auth"))
}

baselineProfile {
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}