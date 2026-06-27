plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.library)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "17"
            }
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared:core:common"))
            implementation(project(":shared:feature:onboarding"))
            implementation(project(":shared:feature:home"))
            implementation(project(":shared:feature:providers"))
            implementation(project(":shared:feature:settings"))
            implementation(project(":shared:feature:summarize"))
            implementation(project(":shared:feature:history"))
            implementation(project(":shared:feature:search"))
            implementation(project(":shared:feature:favorites"))
            implementation(project(":shared:feature:collections"))
            implementation(project(":shared:feature:profile"))
            implementation(compose.runtime)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

android {
    namespace = "com.sumuptool.navigation"
    compileSdk = libs.versions.androidCompile.get().toInt()
    defaultConfig { minSdk = libs.versions.androidMin.get().toInt() }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}