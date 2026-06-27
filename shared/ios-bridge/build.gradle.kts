plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared:core:common"))
            implementation(project(":shared:core:database"))
            implementation(project(":shared:core:datastore"))
            implementation(project(":shared:core:designsystem"))
            implementation(project(":shared:core:network"))
            implementation(project(":shared:core:security"))
            implementation(project(":shared:core:ui"))
            implementation(project(":shared:core:util"))
            implementation(project(":shared:data"))
            implementation(project(":shared:domain"))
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
            implementation(compose.runtime)
            implementation(compose.ui)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.viewmodel)
        }
    }
}