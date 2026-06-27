plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.sumuptool.android"
    compileSdk = libs.versions.androidCompile.get().toInt()

    defaultConfig {
        applicationId = "com.sumuptool.android"
        minSdk = libs.versions.androidMin.get().toInt()
        targetSdk = libs.versions.androidTarget.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
        )
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":shared:core:common"))
    implementation(project(":shared:core:database"))
    implementation(project(":shared:core:datastore"))
    implementation(project(":shared:core:designsystem"))
    implementation(project(":shared:core:network"))
    implementation(project(":shared:core:security"))
    implementation(project(":shared:core:ui"))
    implementation(project(":shared:core:util"))
    implementation(project(":shared:domain"))
    implementation(project(":shared:data"))
    implementation(project(":shared:navigation"))
    implementation(project(":shared:feature:onboarding"))
    implementation(project(":shared:feature:home"))
    implementation(project(":shared:feature:summarize"))
    implementation(project(":shared:feature:history"))
    implementation(project(":shared:feature:search"))
    implementation(project(":shared:feature:favorites"))
    implementation(project(":shared:feature:collections"))
    implementation(project(":shared:feature:settings"))
    implementation(project(":shared:feature:providers"))
    implementation(project(":shared:feature:profile"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation("androidx.compose.foundation:foundation")
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.viewmodel)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}