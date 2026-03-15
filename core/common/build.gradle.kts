plugins {
    id("ecooia.android.library")
}

android {
    namespace = "com.ecooia.core.common"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
}
