import com.google.firebase.appdistribution.gradle.AppDistributionExtension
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

val parameters = AppEnvironmentParameters.from(envFilePath = "/home/vald3nir/Documentos/GitHub/environments/app-smart-house/param.env")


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
    setupSigningConfigs(parameters = parameters)
    buildTypes.configureEach {
        extensions.configure<CrashlyticsExtension> {
            mappingFileUploadEnabled = false
        }
        if (name == "release") {
            configure<AppDistributionExtension> {
                serviceCredentialsFile = parameters.firebaseServiceCredentialsFilePath
                groups = "grupo-de-teste"
            }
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

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register("buildProdVersion") {
    dependsOn("appDistributionUploadProdRelease")
    doLast {
        println("✓ Build prod release .aab gerado e enviado para Firebase App Distribution com sucesso!")
    }
}
