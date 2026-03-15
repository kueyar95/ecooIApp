# EcooIA Android — Plan 1: Foundation & Auth

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Set up the multi-module Gradle project with core infrastructure (networking, database, DI, theme) and the first user-facing feature (authentication with login, register, verification, and biometric unlock).

**Architecture:** MVVM + Clean Architecture. 4 core modules (`core:common`, `core:network`, `core:database`, `core:ui`) provide shared infrastructure. `feature:auth` is the first feature module. `:app` wires everything with Hilt and Compose Navigation. Single source of truth pattern: UI reads from Room, API writes to Room.

**Tech Stack:** Kotlin 2.2, Jetpack Compose, Material3, Hilt, Retrofit + OkHttp, Room, kotlinx.serialization, Compose Navigation, DataStore, EncryptedSharedPreferences, BiometricPrompt.

---

## Plan Breakdown (Full Project)

This is Plan 1 of 6:

1. **Foundation & Auth** (this plan)
2. **Dashboard & Notifications** — Dashboard home, FCM, push notifications
3. **Chat** — Assistants, conversations, streaming
4. **Core Builder & Packs** — CORE editor, sections, scraping, interview, packs
5. **Agents, Workflows & Approvals** — Agents, executions, workflows, canvas, approval queue
6. **Admin, Tools & CRM** — Settings, users, monitoring, tools, CRM

---

## File Structure

```
ecooiApp/
├── build-logic/
│   └── convention/
│       ├── build.gradle.kts
│       └── src/main/kotlin/
│           ├── AndroidLibraryConventionPlugin.kt
│           ├── AndroidFeatureConventionPlugin.kt
│           └── AndroidApplicationConventionPlugin.kt
├── core/
│   ├── common/
│   │   ├── build.gradle.kts
│   │   └── src/main/kotlin/com/ecooia/core/common/
│   │       ├── model/
│   │       │   ├── Result.kt
│   │       │   ├── User.kt
│   │       │   └── Organization.kt
│   │       └── util/
│   │           └── Extensions.kt
│   ├── network/
│   │   ├── build.gradle.kts
│   │   └── src/main/kotlin/com/ecooia/core/network/
│   │       ├── di/NetworkModule.kt
│   │       ├── interceptor/
│   │       │   ├── AuthInterceptor.kt
│   │       │   └── TokenAuthenticator.kt
│   │       ├── token/TokenManager.kt
│   │       ├── connectivity/ConnectivityMonitor.kt
│   │       └── api/AuthApiService.kt
│   ├── database/
│   │   ├── build.gradle.kts
│   │   └── src/main/kotlin/com/ecooia/core/database/
│   │       ├── di/DatabaseModule.kt
│   │       ├── EcooiaDatabase.kt
│   │       ├── entity/UserEntity.kt
│   │       ├── dao/UserDao.kt
│   │       └── converter/Converters.kt
│   └── ui/
│       ├── build.gradle.kts
│       └── src/main/kotlin/com/ecooia/core/ui/
│           ├── theme/
│           │   ├── Color.kt
│           │   ├── Type.kt
│           │   ├── Theme.kt
│           │   └── Shape.kt
│           └── component/
│               ├── EcooiaTopBar.kt
│               ├── EcooiaButton.kt
│               ├── EcooiaTextField.kt
│               ├── EcooiaLoadingState.kt
│               └── EcooiaErrorState.kt
├── feature/
│   └── auth/
│       ├── build.gradle.kts
│       └── src/
│           ├── main/kotlin/com/ecooia/feature/auth/
│           │   ├── data/
│           │   │   ├── dto/AuthDtos.kt
│           │   │   ├── repository/AuthRepositoryImpl.kt
│           │   │   └── di/AuthDataModule.kt
│           │   ├── domain/
│           │   │   ├── model/AuthModels.kt
│           │   │   ├── repository/AuthRepository.kt
│           │   │   └── usecase/
│           │   │       ├── LoginUseCase.kt
│           │   │       ├── RegisterUseCase.kt
│           │   │       ├── VerifyCodeUseCase.kt
│           │   │       └── ValidateSessionUseCase.kt
│           │   └── ui/
│           │       ├── login/
│           │       │   ├── LoginScreen.kt
│           │       │   └── LoginViewModel.kt
│           │       ├── register/
│           │       │   ├── RegisterScreen.kt
│           │       │   └── RegisterViewModel.kt
│           │       ├── verify/
│           │       │   ├── VerifyCodeScreen.kt
│           │       │   └── VerifyCodeViewModel.kt
│           │       └── navigation/AuthNavigation.kt
│           └── test/kotlin/com/ecooia/feature/auth/
│               ├── domain/usecase/
│               │   ├── LoginUseCaseTest.kt
│               │   ├── RegisterUseCaseTest.kt
│               │   └── ValidateSessionUseCaseTest.kt
│               └── data/repository/AuthRepositoryImplTest.kt
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/com/ecooia/app/
│       │   ├── EcooiaApplication.kt
│       │   ├── MainActivity.kt
│       │   ├── MainViewModel.kt
│       │   └── navigation/
│       │       ├── EcooiaNavHost.kt
│       │       └── TopLevelDestination.kt
│       └── AndroidManifest.xml
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Chunk 1: Build Infrastructure

### Task 1: Update version catalog

**Files:**
- Modify: `gradle/libs.versions.toml`

- [ ] **Step 1: Replace version catalog with full dependency set**

```toml
[versions]
agp = "9.1.0"
kotlin = "2.2.10"
ksp = "2.2.10-1.0.31"
composeBom = "2025.05.01"
hilt = "2.56.2"
room = "2.7.1"
retrofit = "2.11.0"
okhttp = "4.12.0"
kotlinxSerialization = "1.8.1"
navigationCompose = "2.9.0"
lifecycleRuntimeKtx = "2.9.0"
activityCompose = "1.10.1"
coreKtx = "1.16.0"
datastore = "1.1.4"
securityCrypto = "1.1.0-alpha06"
biometric = "1.2.0-alpha05"
coil = "3.1.0"
coroutines = "1.10.2"
junit5 = "5.11.4"
mockk = "1.13.16"
turbine = "1.2.0"
espressoCore = "3.6.1"
androidxJunit = "1.2.1"
kotlinxSerializationConverter = "1.0.0"

[libraries]
# AndroidX Core
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Compose
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }

# Navigation
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.2.0" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# Network
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
retrofit-kotlinx-serialization = { group = "com.jakewharton.retrofit", name = "retrofit2-kotlinx-serialization-converter", version.ref = "kotlinxSerializationConverter" }

# DataStore & Security
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
security-crypto = { group = "androidx.security", name = "security-crypto", version.ref = "securityCrypto" }
biometric = { group = "androidx.biometric", name = "biometric", version.ref = "biometric" }

# Images
coil-compose = { group = "io.coil-kt.coil3", name = "coil-compose", version.ref = "coil" }

# Coroutines
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }

# Testing
junit5-api = { group = "org.junit.jupiter", name = "junit-jupiter-api", version.ref = "junit5" }
junit5-engine = { group = "org.junit.jupiter", name = "junit-jupiter-engine", version.ref = "junit5" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidxJunit" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
room = { id = "androidx.room", version.ref = "room" }
```

- [ ] **Step 2: Verify catalog parses**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew --dry-run help`
Expected: BUILD SUCCESSFUL (no syntax errors in catalog)

- [ ] **Step 3: Commit**

```bash
git add gradle/libs.versions.toml
git commit -m "build: update version catalog with full dependency set for multi-module architecture"
```

---

### Task 2: Create convention plugins (build-logic)

**Files:**
- Create: `build-logic/convention/build.gradle.kts`
- Create: `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt`
- Create: `build-logic/convention/src/main/kotlin/AndroidFeatureConventionPlugin.kt`
- Create: `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
- Create: `build-logic/settings.gradle.kts`
- Modify: `settings.gradle.kts`

- [ ] **Step 1: Create build-logic settings**

File: `build-logic/settings.gradle.kts`
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
```

- [ ] **Step 2: Create convention module build file**

File: `build-logic/convention/build.gradle.kts`
```kotlin
plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.bundles.plugins) // Will define below — or reference directly:
    compileOnly("com.android.tools.build:gradle:${libs.versions.agp.get()}")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:${libs.versions.kotlin.get()}")
}
```

- [ ] **Step 3: Create AndroidLibraryConventionPlugin**

File: `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt`
```kotlin
import com.android.build.gradle.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
            }

            extensions.configure<LibraryExtension> {
                compileSdk = 36
                defaultConfig {
                    minSdk = 28
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = org.gradle.api.JavaVersion.VERSION_11
                    targetCompatibility = org.gradle.api.JavaVersion.VERSION_11
                }
            }
        }
    }
}
```

- [ ] **Step 4: Create AndroidFeatureConventionPlugin**

File: `build-logic/convention/src/main/kotlin/AndroidFeatureConventionPlugin.kt`
```kotlin
import com.android.build.gradle.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("com.google.dagger.hilt.android")
                apply("com.google.devtools.ksp")
            }

            extensions.configure<LibraryExtension> {
                compileSdk = 36
                defaultConfig {
                    minSdk = 28
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = org.gradle.api.JavaVersion.VERSION_11
                    targetCompatibility = org.gradle.api.JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                }
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            dependencies {
                add("implementation", project(":core:common"))
                add("implementation", project(":core:ui"))
                add("implementation", libs.findLibrary("hilt-android").get())
                add("ksp", libs.findLibrary("hilt-compiler").get())
                add("implementation", libs.findLibrary("hilt-navigation-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-runtime-compose").get())
                add("implementation", libs.findLibrary("androidx-navigation-compose").get())
                add("implementation", libs.findLibrary("androidx-compose-material3").get())
                add("implementation", platform(libs.findLibrary("androidx-compose-bom").get()))
                add("implementation", libs.findLibrary("androidx-compose-ui").get())
                add("implementation", libs.findLibrary("androidx-compose-ui-tooling-preview").get())
                add("debugImplementation", libs.findLibrary("androidx-compose-ui-tooling").get())

                // Testing
                add("testImplementation", libs.findLibrary("junit5-api").get())
                add("testRuntimeOnly", libs.findLibrary("junit5-engine").get())
                add("testImplementation", libs.findLibrary("mockk").get())
                add("testImplementation", libs.findLibrary("turbine").get())
                add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
            }
        }
    }
}
```

- [ ] **Step 5: Create AndroidApplicationConventionPlugin**

File: `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
```kotlin
import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("com.google.dagger.hilt.android")
                apply("com.google.devtools.ksp")
            }

            extensions.configure<ApplicationExtension> {
                compileSdk = 36
                defaultConfig {
                    minSdk = 28
                    targetSdk = 36
                    versionCode = 1
                    versionName = "1.0.0"
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = org.gradle.api.JavaVersion.VERSION_11
                    targetCompatibility = org.gradle.api.JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                    buildConfig = true
                }
                buildTypes {
                    debug {
                        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:4000/api/v1\"")
                    }
                    release {
                        isMinifyEnabled = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                        buildConfigField("String", "API_BASE_URL", "\"https://app.ecooia.com/api/v1\"")
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 6: Register convention plugins via gradlePlugin block**

Add to `build-logic/convention/build.gradle.kts`:
```kotlin
gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "ecooia.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "ecooia.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidApplication") {
            id = "ecooia.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
    }
}
```

- [ ] **Step 7: Update root settings.gradle.kts**

File: `settings.gradle.kts`
```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "EcooIA"

include(":app")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:ui")
include(":feature:auth")
```

- [ ] **Step 8: Update root build.gradle.kts**

File: `build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
}
```

- [ ] **Step 9: Verify project syncs**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew projects`
Expected: Lists `:app`, `:core:common`, `:core:network`, `:core:database`, `:core:ui`, `:feature:auth`

- [ ] **Step 10: Commit**

```bash
git add build-logic/ settings.gradle.kts build.gradle.kts
git commit -m "build: add convention plugins and multi-module structure"
```

---

### Task 3: Create module build files (scaffolding)

**Files:**
- Create: `core/common/build.gradle.kts`
- Create: `core/network/build.gradle.kts`
- Create: `core/database/build.gradle.kts`
- Create: `core/ui/build.gradle.kts`
- Create: `feature/auth/build.gradle.kts`
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: core:common build file**

File: `core/common/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ecooia.core.common"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)
}
```

- [ ] **Step 2: core:network build file**

File: `core/network/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.ecooia.core.network"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.retrofit)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.kotlinx.serialization)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.datastore.preferences)
    implementation(libs.security.crypto)
    implementation(libs.androidx.core.ktx)
}
```

- [ ] **Step 3: core:database build file**

File: `core/database/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.library")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "com.ecooia.core.database"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
}
```

- [ ] **Step 4: core:ui build file**

File: `core/ui/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.ecooia.core.ui"
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core:common"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.coil.compose)
}
```

- [ ] **Step 5: feature:auth build file**

File: `feature/auth/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ecooia.feature.auth"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:database"))

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.biometric)
    implementation(libs.security.crypto)
}
```

- [ ] **Step 6: Update app/build.gradle.kts**

File: `app/build.gradle.kts`
```kotlin
plugins {
    id("ecooia.android.application")
}

android {
    namespace = "com.ecooia.app"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(project(":core:ui"))
    implementation(project(":feature:auth"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)

    testImplementation(libs.junit5.api)
    testRuntimeOnly(libs.junit5.engine)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
```

- [ ] **Step 7: Create empty source dirs for each module**

Run:
```bash
cd /home/jcuellar/Desarrollos/ecooiApp
mkdir -p core/common/src/main/kotlin/com/ecooia/core/common
mkdir -p core/network/src/main/kotlin/com/ecooia/core/network
mkdir -p core/database/src/main/kotlin/com/ecooia/core/database
mkdir -p core/ui/src/main/kotlin/com/ecooia/core/ui
mkdir -p feature/auth/src/main/kotlin/com/ecooia/feature/auth
mkdir -p feature/auth/src/test/kotlin/com/ecooia/feature/auth
```

- [ ] **Step 8: Add placeholder files so Gradle sees modules**

Create empty `.gitkeep` or a placeholder in each module's source dir so Gradle can resolve them.

- [ ] **Step 9: Verify full project syncs**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew projects`
Expected: All 6 modules listed

- [ ] **Step 10: Commit**

```bash
git add core/ feature/ app/build.gradle.kts
git commit -m "build: scaffold all module build files and source directories"
```

---

## Chunk 2: Core Modules

### Task 4: core:common — Shared models and utilities

**Files:**
- Create: `core/common/src/main/kotlin/com/ecooia/core/common/model/Result.kt`
- Create: `core/common/src/main/kotlin/com/ecooia/core/common/model/User.kt`
- Create: `core/common/src/main/kotlin/com/ecooia/core/common/model/Organization.kt`
- Create: `core/common/src/main/kotlin/com/ecooia/core/common/model/SystemRole.kt`
- Create: `core/common/src/main/kotlin/com/ecooia/core/common/util/Extensions.kt`

- [ ] **Step 1: Create Result wrapper**

File: `core/common/src/main/kotlin/com/ecooia/core/common/model/Result.kt`
```kotlin
package com.ecooia.core.common.model

sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val cause: Throwable? = null
    ) : Result<Nothing>
}

inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Error -> this
}

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onError(action: (Result.Error) -> Unit): Result<T> {
    if (this is Result.Error) action(this)
    return this
}

fun <T> Result<T>.getOrNull(): T? = when (this) {
    is Result.Success -> data
    is Result.Error -> null
}
```

- [ ] **Step 2: Create SystemRole enum**

File: `core/common/src/main/kotlin/com/ecooia/core/common/model/SystemRole.kt`
```kotlin
package com.ecooia.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SystemRole {
    @SerialName("super_admin") SuperAdmin,
    @SerialName("admin") Admin,
    @SerialName("editor") Editor,
    @SerialName("viewer") Viewer,
    @SerialName("external_consultant") ExternalConsultant;

    val canManageOrg: Boolean
        get() = this == SuperAdmin || this == Admin

    val canEdit: Boolean
        get() = this != Viewer

    val canSwitchOrg: Boolean
        get() = this == SuperAdmin || this == ExternalConsultant
}
```

- [ ] **Step 3: Create User domain model**

File: `core/common/src/main/kotlin/com/ecooia/core/common/model/User.kt`
```kotlin
package com.ecooia.core.common.model

data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val orgId: String,
    val role: SystemRole,
    val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    val isActive: Boolean = true,
    val emailVerified: Boolean = false,
    val assignedModules: List<String> = emptyList()
)
```

- [ ] **Step 4: Create Organization domain model**

File: `core/common/src/main/kotlin/com/ecooia/core/common/model/Organization.kt`
```kotlin
package com.ecooia.core.common.model

data class Organization(
    val id: String,
    val name: String,
    val plan: OrgPlan = OrgPlan.Free
)

enum class OrgPlan {
    Free, Core, Connect, Evolution
}
```

- [ ] **Step 5: Create utility extensions**

File: `core/common/src/main/kotlin/com/ecooia/core/common/util/Extensions.kt`
```kotlin
package com.ecooia.core.common.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (_: Exception) {
    null
}

fun Instant.toRelativeTime(): String {
    val now = Instant.now()
    val diff = now.epochSecond - this.epochSecond
    return when {
        diff < 60 -> "Hace un momento"
        diff < 3600 -> "Hace ${diff / 60} min"
        diff < 86400 -> "Hace ${diff / 3600}h"
        diff < 604800 -> "Hace ${diff / 86400}d"
        else -> DateTimeFormatter.ofPattern("dd/MM/yyyy")
            .withZone(ZoneId.systemDefault())
            .format(this)
    }
}
```

- [ ] **Step 6: Verify core:common compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :core:common:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add core/common/
git commit -m "feat(core:common): add Result wrapper, domain models, and utility extensions"
```

---

### Task 5: core:network — Token management

**Files:**
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/token/TokenManager.kt`
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/token/TokenManagerImpl.kt`

- [ ] **Step 1: Create TokenManager interface**

File: `core/network/src/main/kotlin/com/ecooia/core/network/token/TokenManager.kt`
```kotlin
package com.ecooia.core.network.token

import kotlinx.coroutines.flow.Flow

interface TokenManager {
    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Int)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun clearTokens()
    fun isLoggedIn(): Flow<Boolean>
}
```

- [ ] **Step 2: Create TokenManagerImpl with EncryptedSharedPreferences**

File: `core/network/src/main/kotlin/com/ecooia/core/network/token/TokenManagerImpl.kt`
```kotlin
package com.ecooia.core.network.token

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : TokenManager {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "ecooia_auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _isLoggedIn = MutableStateFlow(prefs.getString(KEY_ACCESS_TOKEN, null) != null)

    override suspend fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Int) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_EXPIRES_IN, expiresIn)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
        _isLoggedIn.value = true
    }

    override suspend fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    override suspend fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    override suspend fun clearTokens() {
        prefs.edit().clear().apply()
        _isLoggedIn.value = false
    }

    override fun isLoggedIn(): Flow<Boolean> = _isLoggedIn

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_EXPIRES_IN = "expires_in"
        const val KEY_SAVED_AT = "saved_at"
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add core/network/src/main/kotlin/com/ecooia/core/network/token/
git commit -m "feat(core:network): add TokenManager with encrypted storage"
```

---

### Task 6: core:network — Interceptors and Retrofit setup

**Files:**
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/interceptor/AuthInterceptor.kt`
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/interceptor/TokenAuthenticator.kt`
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/api/AuthApiService.kt`
- Create: `core/network/src/main/kotlin/com/ecooia/core/network/di/NetworkModule.kt`

- [ ] **Step 1: Create AuthInterceptor**

File: `core/network/src/main/kotlin/com/ecooia/core/network/interceptor/AuthInterceptor.kt`
```kotlin
package com.ecooia.core.network.interceptor

import com.ecooia.core.network.token.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // Skip auth for public endpoints
        if (request.header("No-Auth") != null) {
            return chain.proceed(
                request.newBuilder().removeHeader("No-Auth").build()
            )
        }

        val token = runBlocking { tokenManager.getAccessToken() }
        val authenticatedRequest = request.newBuilder()
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
```

- [ ] **Step 2: Create TokenAuthenticator**

File: `core/network/src/main/kotlin/com/ecooia/core/network/interceptor/TokenAuthenticator.kt`
```kotlin
package com.ecooia.core.network.interceptor

import com.ecooia.core.network.api.AuthApiService
import com.ecooia.core.network.api.RefreshRequest
import com.ecooia.core.network.token.TokenManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApiServiceProvider: dagger.Lazy<AuthApiService>
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        return runBlocking {
            mutex.withLock {
                // Check if token was already refreshed by another thread
                val currentToken = tokenManager.getAccessToken()
                val requestToken = response.request.header("Authorization")
                    ?.removePrefix("Bearer ")

                if (currentToken != null && currentToken != requestToken) {
                    // Token was already refreshed, retry with new token
                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                // Try to refresh
                val refreshToken = tokenManager.getRefreshToken()
                    ?: run {
                        tokenManager.clearTokens()
                        return@runBlocking null
                    }

                try {
                    val refreshResponse = authApiServiceProvider.get()
                        .refresh(RefreshRequest(refreshToken))

                    tokenManager.saveTokens(
                        accessToken = refreshResponse.accessToken,
                        refreshToken = refreshResponse.refreshToken,
                        expiresIn = refreshResponse.expiresIn
                    )

                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${refreshResponse.accessToken}")
                        .build()
                } catch (_: Exception) {
                    tokenManager.clearTokens()
                    null
                }
            }
        }
    }
}
```

- [ ] **Step 3: Create AuthApiService (Retrofit interface)**

File: `core/network/src/main/kotlin/com/ecooia/core/network/api/AuthApiService.kt`
```kotlin
package com.ecooia.core.network.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    @Headers("No-Auth: true")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    @Headers("No-Auth: true")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/refresh")
    @Headers("No-Auth: true")
    suspend fun refresh(@Body request: RefreshRequest): RefreshResponse

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest)

    @GET("auth/me")
    suspend fun getProfile(): ProfileResponse

    @POST("auth/verify-code")
    @Headers("No-Auth: true")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): LoginResponse

    @POST("auth/resend-verification")
    @Headers("No-Auth: true")
    suspend fun resendVerification(@Body request: ResendVerificationRequest): MessageResponse

    @POST("auth/forgot-password")
    @Headers("No-Auth: true")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): MessageResponse
}

// --- Request DTOs ---

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    @SerialName("org_name") val orgName: String,
    val email: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val plan: String = "free"
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class LogoutRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class VerifyCodeRequest(
    val email: String,
    val code: String
)

@Serializable
data class ResendVerificationRequest(
    val email: String
)

@Serializable
data class ForgotPasswordRequest(
    val email: String
)

// --- Response DTOs ---

@Serializable
data class LoginResponse(
    val user: UserDto,
    val tokens: TokensDto
)

@Serializable
data class RegisterResponse(
    val user: RegisterUserDto,
    val message: String? = null
)

@Serializable
data class RefreshResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class MessageResponse(
    val message: String
)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("org_id") val orgId: String,
    val role: String
)

@Serializable
data class RegisterUserDto(
    val email: String,
    @SerialName("full_name") val fullName: String
)

@Serializable
data class TokensDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class ProfileResponse(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("org_id") val orgId: String,
    val role: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("email_verified") val emailVerified: Boolean = false,
    @SerialName("assigned_modules") val assignedModules: List<String> = emptyList(),
    val organization: OrganizationDto? = null
)

@Serializable
data class OrganizationDto(
    val id: String,
    val name: String,
    val plan: String = "free"
)
```

- [ ] **Step 4: Create NetworkModule (Hilt DI)**

File: `core/network/src/main/kotlin/com/ecooia/core/network/di/NetworkModule.kt`
```kotlin
package com.ecooia.core.network.di

import com.ecooia.core.network.api.AuthApiService
import com.ecooia.core.network.interceptor.AuthInterceptor
import com.ecooia.core.network.interceptor.TokenAuthenticator
import com.ecooia.core.network.token.TokenManager
import com.ecooia.core.network.token.TokenManagerImpl
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TokenModule {
    @Binds
    @Singleton
    abstract fun bindTokenManager(impl: TokenManagerImpl): TokenManager
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        )
        .authenticator(tokenAuthenticator)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:4000/api/v1/") // Override via BuildConfig in :app
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)
}
```

- [ ] **Step 5: Create ConnectivityMonitor**

File: `core/network/src/main/kotlin/com/ecooia/core/network/connectivity/ConnectivityMonitor.kt`
```kotlin
package com.ecooia.core.network.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

enum class NetworkStatus { Online, Offline }

@Singleton
class ConnectivityMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val networkStatus: Flow<NetworkStatus> = callbackFlow {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(NetworkStatus.Online)
            }

            override fun onLost(network: Network) {
                trySend(NetworkStatus.Offline)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities
            ) {
                val hasInternet = capabilities
                    .hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                trySend(if (hasInternet) NetworkStatus.Online else NetworkStatus.Offline)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        // Emit initial state
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        val isOnline = capabilities
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        trySend(if (isOnline) NetworkStatus.Online else NetworkStatus.Offline)

        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
```

- [ ] **Step 6: Verify core:network compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :core:network:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add core/network/
git commit -m "feat(core:network): add Retrofit, OkHttp, auth interceptors, token management, and connectivity monitor"
```

---

### Task 7: core:database — Room setup

**Files:**
- Create: `core/database/src/main/kotlin/com/ecooia/core/database/entity/UserEntity.kt`
- Create: `core/database/src/main/kotlin/com/ecooia/core/database/dao/UserDao.kt`
- Create: `core/database/src/main/kotlin/com/ecooia/core/database/converter/Converters.kt`
- Create: `core/database/src/main/kotlin/com/ecooia/core/database/EcooiaDatabase.kt`
- Create: `core/database/src/main/kotlin/com/ecooia/core/database/di/DatabaseModule.kt`

- [ ] **Step 1: Create UserEntity**

File: `core/database/src/main/kotlin/com/ecooia/core/database/entity/UserEntity.kt`
```kotlin
package com.ecooia.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    @ColumnInfo(name = "org_id") val orgId: String,
    val role: String,
    @ColumnInfo(name = "avatar_url") val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "email_verified") val emailVerified: Boolean = false,
    @ColumnInfo(name = "assigned_modules") val assignedModules: String = "[]",
    @ColumnInfo(name = "cached_at") val cachedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 2: Create UserDao**

File: `core/database/src/main/kotlin/com/ecooia/core/database/dao/UserDao.kt`
```kotlin
package com.ecooia.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ecooia.core.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserEntity?

    @Upsert
    suspend fun upsertUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}
```

- [ ] **Step 3: Create Converters**

File: `core/database/src/main/kotlin/com/ecooia/core/database/converter/Converters.kt`
```kotlin
package com.ecooia.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = try {
        json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }
}
```

- [ ] **Step 4: Create EcooiaDatabase**

File: `core/database/src/main/kotlin/com/ecooia/core/database/EcooiaDatabase.kt`
```kotlin
package com.ecooia.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ecooia.core.database.converter.Converters
import com.ecooia.core.database.dao.UserDao
import com.ecooia.core.database.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class EcooiaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
```

- [ ] **Step 5: Create DatabaseModule**

File: `core/database/src/main/kotlin/com/ecooia/core/database/di/DatabaseModule.kt`
```kotlin
package com.ecooia.core.database.di

import android.content.Context
import androidx.room.Room
import com.ecooia.core.database.EcooiaDatabase
import com.ecooia.core.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EcooiaDatabase =
        Room.databaseBuilder(
            context,
            EcooiaDatabase::class.java,
            "ecooia.db"
        ).build()

    @Provides
    fun provideUserDao(database: EcooiaDatabase): UserDao = database.userDao()
}
```

- [ ] **Step 6: Verify core:database compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :core:database:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add core/database/
git commit -m "feat(core:database): add Room database with UserEntity, UserDao, and DI module"
```

---

## Chunk 3: Core UI & Design System

### Task 8: core:ui — Theme and colors

**Files:**
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Color.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Type.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Shape.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Theme.kt`

- [ ] **Step 1: Create Color.kt with EcooIA palette**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Color.kt`
```kotlin
package com.ecooia.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Material3 light
val PrimaryLight = Color(0xFF1A5276)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFD1E4FF)
val OnPrimaryContainerLight = Color(0xFF001D36)
val SecondaryLight = Color(0xFF7B2D8E)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFF2DAFF)
val OnSecondaryContainerLight = Color(0xFF2E004E)
val TertiaryLight = Color(0xFF28A745)
val OnTertiaryLight = Color(0xFFFFFFFF)
val ErrorLight = Color(0xFFDC3545)
val OnErrorLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF1C1B1F)
val SurfaceVariantLight = Color(0xFFF0F0F5)
val OnSurfaceVariantLight = Color(0xFF44474F)
val BackgroundLight = Color(0xFFF8F9FA)
val OnBackgroundLight = Color(0xFF1C1B1F)
val OutlineLight = Color(0xFF74777F)

// Material3 dark
val PrimaryDark = Color(0xFF4A9BD9)
val OnPrimaryDark = Color(0xFFFFFFFF)
val PrimaryContainerDark = Color(0xFF1A5276)
val OnPrimaryContainerDark = Color(0xFFD1E4FF)
val SecondaryDark = Color(0xFFB06CC5)
val OnSecondaryDark = Color(0xFFFFFFFF)
val SecondaryContainerDark = Color(0xFF7B2D8E)
val OnSecondaryContainerDark = Color(0xFFF2DAFF)
val TertiaryDark = Color(0xFF5DD97E)
val OnTertiaryDark = Color(0xFF003910)
val ErrorDark = Color(0xFFFF6B7A)
val OnErrorDark = Color(0xFF690005)
val SurfaceDark = Color(0xFF1A1A2E)
val OnSurfaceDark = Color(0xFFE3E2E6)
val SurfaceVariantDark = Color(0xFF252538)
val OnSurfaceVariantDark = Color(0xFFC4C6D0)
val BackgroundDark = Color(0xFF121220)
val OnBackgroundDark = Color(0xFFE3E2E6)
val OutlineDark = Color(0xFF8E9099)

// Custom semantic colors
@Immutable
data class EcooiaCustomColors(
    val warning: Color,
    val onWarning: Color,
    val riskLow: Color,
    val riskMedium: Color,
    val riskHigh: Color,
    val riskCritical: Color,
    val aiAccent: Color
)

val LightCustomColors = EcooiaCustomColors(
    warning = Color(0xFFFFC107),
    onWarning = Color(0xFF1C1B1F),
    riskLow = Color(0xFF28A745),
    riskMedium = Color(0xFFFFC107),
    riskHigh = Color(0xFFDC3545),
    riskCritical = Color(0xFF8B0000),
    aiAccent = Color(0xFF7B2D8E)
)

val DarkCustomColors = EcooiaCustomColors(
    warning = Color(0xFFFFD54F),
    onWarning = Color(0xFF1C1B1F),
    riskLow = Color(0xFF5DD97E),
    riskMedium = Color(0xFFFFD54F),
    riskHigh = Color(0xFFFF6B7A),
    riskCritical = Color(0xFFFF4444),
    aiAccent = Color(0xFFB06CC5)
)

val LocalEcooiaColors = staticCompositionLocalOf { LightCustomColors }
```

- [ ] **Step 2: Create Type.kt with Inter and JetBrains Mono**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Type.kt`
```kotlin
package com.ecooia.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ecooia.core.ui.R

val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium)
)

val EcooiaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

// Monospace style for IDs, logs, JSON, code, token counts
val MonospaceStyle = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 18.sp
)
```

**Note:** Font files (`inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf`, `jetbrains_mono_regular.ttf`, `jetbrains_mono_medium.ttf`) must be placed in `core/ui/src/main/res/font/`. Download from Google Fonts and JetBrains. If fonts are not available yet, temporarily replace `InterFontFamily` and `JetBrainsMonoFamily` with `FontFamily.Default`.

- [ ] **Step 3: Create Shape.kt**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Shape.kt`
```kotlin
package com.ecooia.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val EcooiaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)
```

- [ ] **Step 4: Create Theme.kt**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/theme/Theme.kt`
```kotlin
package com.ecooia.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    error = ErrorLight,
    onError = OnErrorLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    error = ErrorDark,
    onError = OnErrorDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    outline = OutlineDark
)

@Composable
fun EcooiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val customColors = if (darkTheme) DarkCustomColors else LightCustomColors

    CompositionLocalProvider(LocalEcooiaColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EcooiaTypography,
            shapes = EcooiaShapes,
            content = content
        )
    }
}

// Extension for easy access to custom colors
object EcooiaTheme {
    val customColors: EcooiaCustomColors
        @Composable get() = LocalEcooiaColors.current
}
```

- [ ] **Step 5: Commit**

```bash
git add core/ui/src/main/kotlin/com/ecooia/core/ui/theme/
git commit -m "feat(core:ui): add EcooIA design system with Material3 theme, custom colors, and typography"
```

---

### Task 9: core:ui — Shared components

**Files:**
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaTopBar.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaButton.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaTextField.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaLoadingState.kt`
- Create: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaErrorState.kt`

- [ ] **Step 1: Create EcooiaTopBar**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaTopBar.kt`
```kotlin
package com.ecooia.core.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcooiaTopBar(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            onNavigateBack?.let { onBack ->
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}
```

- [ ] **Step 2: Create EcooiaButton**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaButton.kt`
```kotlin
package com.ecooia.core.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class EcooiaButtonStyle { Primary, Secondary, Danger, Text }

@Composable
fun EcooiaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: EcooiaButtonStyle = EcooiaButtonStyle.Primary,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    val isEnabled = enabled && !isLoading

    when (style) {
        EcooiaButtonStyle.Primary -> Button(
            onClick = onClick,
            enabled = isEnabled,
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) {
            ButtonContent(text, isLoading)
        }

        EcooiaButtonStyle.Secondary -> OutlinedButton(
            onClick = onClick,
            enabled = isEnabled,
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) {
            ButtonContent(text, isLoading)
        }

        EcooiaButtonStyle.Danger -> Button(
            onClick = onClick,
            enabled = isEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) {
            ButtonContent(text, isLoading)
        }

        EcooiaButtonStyle.Text -> TextButton(
            onClick = onClick,
            enabled = isEnabled,
            modifier = modifier
        ) {
            ButtonContent(text, isLoading)
        }
    }
}

@Composable
private fun ButtonContent(text: String, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = Color.White
        )
        Spacer(Modifier.width(8.dp))
    }
    Text(text)
}
```

- [ ] **Step 3: Create EcooiaTextField**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaTextField.kt`
```kotlin
package com.ecooia.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun EcooiaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = error != null,
            enabled = enabled,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailingIcon,
            modifier = Modifier.fillMaxWidth()
        )
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
```

- [ ] **Step 4: Create EcooiaLoadingState and EcooiaErrorState**

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaLoadingState.kt`
```kotlin
package com.ecooia.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun EcooiaLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
```

File: `core/ui/src/main/kotlin/com/ecooia/core/ui/component/EcooiaErrorState.kt`
```kotlin
package com.ecooia.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EcooiaErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        onRetry?.let {
            Spacer(Modifier.height(24.dp))
            EcooiaButton(
                text = "Reintentar",
                onClick = it,
                style = EcooiaButtonStyle.Secondary
            )
        }
    }
}
```

- [ ] **Step 5: Verify core:ui compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :core:ui:compileDebugKotlin`
Expected: BUILD SUCCESSFUL (may need font files — use FontFamily.Default as temporary fallback)

- [ ] **Step 6: Commit**

```bash
git add core/ui/
git commit -m "feat(core:ui): add shared components — TopBar, Button, TextField, LoadingState, ErrorState"
```

---

## Chunk 4: Auth Feature

### Task 10: feature:auth — Domain layer

**Files:**
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/model/AuthModels.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/repository/AuthRepository.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/LoginUseCase.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/RegisterUseCase.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/VerifyCodeUseCase.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/ValidateSessionUseCase.kt`

- [ ] **Step 1: Create auth domain models**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/model/AuthModels.kt`
```kotlin
package com.ecooia.feature.auth.domain.model

import com.ecooia.core.common.model.User

data class AuthResult(
    val user: User,
    val requiresVerification: Boolean = false
)

data class LoginParams(
    val email: String,
    val password: String
)

data class RegisterParams(
    val orgName: String,
    val email: String,
    val password: String,
    val fullName: String
)

data class VerifyCodeParams(
    val email: String,
    val code: String
)

enum class SessionStatus {
    Authenticated,
    RequiresVerification,
    Expired,
    NotAuthenticated
}
```

- [ ] **Step 2: Create AuthRepository interface**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/repository/AuthRepository.kt`
```kotlin
package com.ecooia.feature.auth.domain.repository

import com.ecooia.core.common.model.Result
import com.ecooia.core.common.model.User
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.model.VerifyCodeParams

interface AuthRepository {
    suspend fun login(params: LoginParams): Result<AuthResult>
    suspend fun register(params: RegisterParams): Result<AuthResult>
    suspend fun verifyCode(params: VerifyCodeParams): Result<AuthResult>
    suspend fun resendVerification(email: String): Result<Unit>
    suspend fun validateSession(): Result<SessionStatus>
    suspend fun getProfile(): Result<User>
    suspend fun logout(): Result<Unit>
}
```

- [ ] **Step 3: Write LoginUseCase test**

File: `feature/auth/src/test/kotlin/com/ecooia/feature/auth/domain/usecase/LoginUseCaseTest.kt`
```kotlin
package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.core.common.model.SystemRole
import com.ecooia.core.common.model.User
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LoginUseCaseTest {

    private val repository = mockk<AuthRepository>()
    private val useCase = LoginUseCase(repository)

    private val testUser = User(
        id = "user-1",
        email = "test@ecooia.com",
        fullName = "Test User",
        orgId = "org-1",
        role = SystemRole.Admin
    )

    @Test
    fun `returns error when email is blank`() = runTest {
        val result = useCase(LoginParams(email = "", password = "password123"))
        assertTrue(result is Result.Error)
        assertEquals("El email es requerido", (result as Result.Error).message)
    }

    @Test
    fun `returns error when password is blank`() = runTest {
        val result = useCase(LoginParams(email = "test@ecooia.com", password = ""))
        assertTrue(result is Result.Error)
        assertEquals("La contraseña es requerida", (result as Result.Error).message)
    }

    @Test
    fun `returns success on valid credentials`() = runTest {
        val authResult = AuthResult(user = testUser)
        coEvery { repository.login(any()) } returns Result.Success(authResult)

        val result = useCase(LoginParams(email = "test@ecooia.com", password = "password123"))
        assertTrue(result is Result.Success)
        assertEquals(testUser, (result as Result.Success).data.user)
    }

    @Test
    fun `propagates repository error`() = runTest {
        coEvery { repository.login(any()) } returns Result.Error("Credenciales inválidas", 401)

        val result = useCase(LoginParams(email = "test@ecooia.com", password = "wrong"))
        assertTrue(result is Result.Error)
        assertEquals(401, (result as Result.Error).code)
    }
}
```

- [ ] **Step 4: Run test to verify it fails**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :feature:auth:test`
Expected: FAIL — `LoginUseCase` class not found

- [ ] **Step 5: Implement LoginUseCase**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/LoginUseCase.kt`
```kotlin
package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: LoginParams): Result<AuthResult> {
        if (params.email.isBlank()) {
            return Result.Error("El email es requerido")
        }
        if (params.password.isBlank()) {
            return Result.Error("La contraseña es requerida")
        }
        return repository.login(params)
    }
}
```

- [ ] **Step 6: Run test to verify it passes**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :feature:auth:test`
Expected: ALL TESTS PASSED

- [ ] **Step 7: Implement RegisterUseCase, VerifyCodeUseCase, ValidateSessionUseCase**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/RegisterUseCase.kt`
```kotlin
package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: RegisterParams): Result<AuthResult> {
        if (params.email.isBlank()) return Result.Error("El email es requerido")
        if (params.fullName.isBlank()) return Result.Error("El nombre es requerido")
        if (params.orgName.isBlank()) return Result.Error("El nombre de la organización es requerido")
        if (params.password.length < 8) return Result.Error("La contraseña debe tener al menos 8 caracteres")

        val passwordRegex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$")
        if (!passwordRegex.matches(params.password)) {
            return Result.Error("La contraseña debe incluir mayúscula, minúscula, número y carácter especial")
        }

        return repository.register(params)
    }
}
```

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/VerifyCodeUseCase.kt`
```kotlin
package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyCodeUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: VerifyCodeParams): Result<AuthResult> {
        if (params.email.isBlank()) return Result.Error("El email es requerido")
        if (params.code.length != 6 || !params.code.all { it.isDigit() }) {
            return Result.Error("El código debe ser de 6 dígitos")
        }
        return repository.verifyCode(params)
    }
}
```

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/usecase/ValidateSessionUseCase.kt`
```kotlin
package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ValidateSessionUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<SessionStatus> {
        return repository.validateSession()
    }
}
```

- [ ] **Step 8: Commit**

```bash
git add feature/auth/src/main/kotlin/com/ecooia/feature/auth/domain/ feature/auth/src/test/
git commit -m "feat(feature:auth): add domain layer — models, repository interface, use cases with tests"
```

---

### Task 11: feature:auth — Data layer (repository implementation)

**Files:**
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/repository/AuthRepositoryImpl.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/mapper/AuthMapper.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/di/AuthDataModule.kt`

- [ ] **Step 1: Create AuthMapper**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/mapper/AuthMapper.kt`
```kotlin
package com.ecooia.feature.auth.data.mapper

import com.ecooia.core.common.model.OrgPlan
import com.ecooia.core.common.model.Organization
import com.ecooia.core.common.model.SystemRole
import com.ecooia.core.common.model.User
import com.ecooia.core.database.entity.UserEntity
import com.ecooia.core.network.api.ProfileResponse
import com.ecooia.core.network.api.UserDto

fun UserDto.toDomain(): User = User(
    id = id,
    email = email,
    fullName = fullName,
    orgId = orgId,
    role = parseRole(role)
)

fun ProfileResponse.toDomain(): User = User(
    id = id,
    email = email,
    fullName = fullName,
    orgId = orgId,
    role = parseRole(role),
    avatarUrl = avatarUrl,
    position = position,
    department = department,
    isActive = isActive,
    emailVerified = emailVerified,
    assignedModules = assignedModules
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    email = email,
    fullName = fullName,
    orgId = orgId,
    role = role.name,
    avatarUrl = avatarUrl,
    position = position,
    department = department,
    isActive = isActive,
    emailVerified = emailVerified,
    assignedModules = assignedModules.joinToString(","),
    cachedAt = System.currentTimeMillis()
)

fun UserEntity.toDomain(): User = User(
    id = id,
    email = email,
    fullName = fullName,
    orgId = orgId,
    role = try { SystemRole.valueOf(role) } catch (_: Exception) { SystemRole.Viewer },
    avatarUrl = avatarUrl,
    position = position,
    department = department,
    isActive = isActive,
    emailVerified = emailVerified,
    assignedModules = assignedModules.split(",").filter { it.isNotBlank() }
)

fun ProfileResponse.toOrganization(): Organization? = organization?.let {
    Organization(
        id = it.id,
        name = it.name,
        plan = try { OrgPlan.valueOf(it.plan.replaceFirstChar { c -> c.uppercase() }) }
               catch (_: Exception) { OrgPlan.Free }
    )
}

private fun parseRole(role: String): SystemRole = when (role) {
    "super_admin" -> SystemRole.SuperAdmin
    "admin" -> SystemRole.Admin
    "editor" -> SystemRole.Editor
    "viewer" -> SystemRole.Viewer
    "external_consultant" -> SystemRole.ExternalConsultant
    else -> SystemRole.Viewer
}
```

- [ ] **Step 2: Create AuthRepositoryImpl**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/repository/AuthRepositoryImpl.kt`
```kotlin
package com.ecooia.feature.auth.data.repository

import com.ecooia.core.common.model.Result
import com.ecooia.core.common.model.User
import com.ecooia.core.database.dao.UserDao
import com.ecooia.core.network.api.AuthApiService
import com.ecooia.core.network.api.LoginRequest
import com.ecooia.core.network.api.LogoutRequest
import com.ecooia.core.network.api.RegisterRequest
import com.ecooia.core.network.api.ResendVerificationRequest
import com.ecooia.core.network.api.VerifyCodeRequest
import com.ecooia.core.network.token.TokenManager
import com.ecooia.feature.auth.data.mapper.toDomain
import com.ecooia.feature.auth.data.mapper.toEntity
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApiService,
    private val tokenManager: TokenManager,
    private val userDao: UserDao
) : AuthRepository {

    override suspend fun login(params: LoginParams): Result<AuthResult> = apiCall {
        val response = authApi.login(
            LoginRequest(email = params.email, password = params.password)
        )
        tokenManager.saveTokens(
            accessToken = response.tokens.accessToken,
            refreshToken = response.tokens.refreshToken,
            expiresIn = response.tokens.expiresIn
        )
        val user = response.user.toDomain()
        userDao.upsertUser(user.toEntity())
        AuthResult(user = user)
    }

    override suspend fun register(params: RegisterParams): Result<AuthResult> = apiCall {
        val response = authApi.register(
            RegisterRequest(
                orgName = params.orgName,
                email = params.email,
                password = params.password,
                fullName = params.fullName
            )
        )
        val user = User(
            id = "",
            email = response.user.email,
            fullName = response.user.fullName,
            orgId = "",
            role = com.ecooia.core.common.model.SystemRole.Admin
        )
        AuthResult(user = user, requiresVerification = true)
    }

    override suspend fun verifyCode(params: VerifyCodeParams): Result<AuthResult> = apiCall {
        val response = authApi.verifyCode(
            VerifyCodeRequest(email = params.email, code = params.code)
        )
        tokenManager.saveTokens(
            accessToken = response.tokens.accessToken,
            refreshToken = response.tokens.refreshToken,
            expiresIn = response.tokens.expiresIn
        )
        val user = response.user.toDomain()
        userDao.upsertUser(user.toEntity())
        AuthResult(user = user)
    }

    override suspend fun resendVerification(email: String): Result<Unit> = apiCall {
        authApi.resendVerification(ResendVerificationRequest(email))
    }

    override suspend fun validateSession(): Result<SessionStatus> {
        val accessToken = tokenManager.getAccessToken()
            ?: return Result.Success(SessionStatus.NotAuthenticated)

        return try {
            val profile = authApi.getProfile()
            val user = profile.toDomain()
            userDao.upsertUser(user.toEntity())
            if (!profile.emailVerified) {
                Result.Success(SessionStatus.RequiresVerification)
            } else {
                Result.Success(SessionStatus.Authenticated)
            }
        } catch (e: retrofit2.HttpException) {
            when (e.code()) {
                401 -> {
                    tokenManager.clearTokens()
                    Result.Success(SessionStatus.Expired)
                }
                else -> Result.Error(e.message ?: "Error validando sesión", e.code())
            }
        } catch (e: Exception) {
            // Offline — check if we have cached user data
            val cachedUser = userDao.getUser("") // Will check below
            if (accessToken.isNotBlank()) {
                Result.Success(SessionStatus.Authenticated) // Trust cached state
            } else {
                Result.Success(SessionStatus.NotAuthenticated)
            }
        }
    }

    override suspend fun getProfile(): Result<User> = apiCall {
        val profile = authApi.getProfile()
        val user = profile.toDomain()
        userDao.upsertUser(user.toEntity())
        user
    }

    override suspend fun logout(): Result<Unit> = try {
        val refreshToken = tokenManager.getRefreshToken()
        refreshToken?.let {
            try { authApi.logout(LogoutRequest(it)) } catch (_: Exception) { }
        }
        tokenManager.clearTokens()
        userDao.deleteAll()
        Result.Success(Unit)
    } catch (e: Exception) {
        tokenManager.clearTokens()
        userDao.deleteAll()
        Result.Success(Unit)
    }

    private inline fun <T> apiCall(block: () -> T): Result<T> = try {
        Result.Success(block())
    } catch (e: retrofit2.HttpException) {
        Result.Error(
            message = parseHttpError(e),
            code = e.code()
        )
    } catch (e: java.io.IOException) {
        Result.Error("Sin conexión a internet")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error desconocido")
    }

    private fun parseHttpError(e: retrofit2.HttpException): String = when (e.code()) {
        401 -> "Credenciales inválidas"
        403 -> "No tenés permisos para esta acción"
        404 -> "Recurso no encontrado"
        422 -> "Datos inválidos"
        429 -> "Demasiados intentos. Esperá un momento."
        else -> "Error del servidor (${e.code()})"
    }
}
```

- [ ] **Step 3: Create AuthDataModule (Hilt DI)**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/di/AuthDataModule.kt`
```kotlin
package com.ecooia.feature.auth.data.di

import com.ecooia.feature.auth.data.repository.AuthRepositoryImpl
import com.ecooia.feature.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
```

- [ ] **Step 4: Verify feature:auth compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :feature:auth:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add feature/auth/src/main/kotlin/com/ecooia/feature/auth/data/
git commit -m "feat(feature:auth): add data layer — repository implementation, mappers, DI module"
```

---

### Task 12: feature:auth — UI layer (ViewModels)

**Files:**
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/login/LoginViewModel.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/register/RegisterViewModel.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/verify/VerifyCodeViewModel.kt`

- [ ] **Step 1: Create LoginViewModel**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/login/LoginViewModel.kt`
```kotlin
package com.ecooia.feature.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isSuccess: Boolean = false,
    val requiresVerification: Boolean = false,
    val verificationEmail: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, error = null) }
    }

    fun onLoginClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = loginUseCase(LoginParams(_uiState.value.email, _uiState.value.password))) {
                is Result.Success -> {
                    if (result.data.requiresVerification) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                requiresVerification = true,
                                verificationEmail = it.email
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun onErrorDismissed() {
        _uiState.update { it.copy(error = null) }
    }
}
```

- [ ] **Step 2: Create RegisterViewModel**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/register/RegisterViewModel.kt`
```kotlin
package com.ecooia.feature.auth.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val orgName: String = "",
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val verificationEmail: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onOrgNameChange(value: String) { _uiState.update { it.copy(orgName = value, error = null) } }
    fun onFullNameChange(value: String) { _uiState.update { it.copy(fullName = value, error = null) } }
    fun onEmailChange(value: String) { _uiState.update { it.copy(email = value, error = null) } }
    fun onPasswordChange(value: String) { _uiState.update { it.copy(password = value, error = null) } }

    fun onRegisterClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val params = RegisterParams(
                orgName = _uiState.value.orgName,
                email = _uiState.value.email,
                password = _uiState.value.password,
                fullName = _uiState.value.fullName
            )

            when (val result = registerUseCase(params)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, isSuccess = true, verificationEmail = it.email)
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }
}
```

- [ ] **Step 3: Create VerifyCodeViewModel**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/verify/VerifyCodeViewModel.kt`
```kotlin
package com.ecooia.feature.auth.ui.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import com.ecooia.feature.auth.domain.usecase.VerifyCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyCodeUiState(
    val email: String = "",
    val code: String = "",
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val resendMessage: String? = null
)

@HiltViewModel
class VerifyCodeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyCodeUseCase: VerifyCodeUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VerifyCodeUiState(email = savedStateHandle.get<String>("email") ?: "")
    )
    val uiState: StateFlow<VerifyCodeUiState> = _uiState.asStateFlow()

    fun onCodeChange(code: String) {
        if (code.length <= 6 && code.all { it.isDigit() }) {
            _uiState.update { it.copy(code = code, error = null) }
        }
    }

    fun onVerifyClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val params = VerifyCodeParams(
                email = _uiState.value.email,
                code = _uiState.value.code
            )

            when (val result = verifyCodeUseCase(params)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onResendClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true) }
            when (authRepository.resendVerification(_uiState.value.email)) {
                is Result.Success -> _uiState.update {
                    it.copy(isResending = false, resendMessage = "Código reenviado")
                }
                is Result.Error -> _uiState.update {
                    it.copy(isResending = false, error = "No se pudo reenviar el código")
                }
            }
        }
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/
git commit -m "feat(feature:auth): add ViewModels for login, register, and verification"
```

---

### Task 13: feature:auth — UI layer (Screens)

**Files:**
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/login/LoginScreen.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/register/RegisterScreen.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/verify/VerifyCodeScreen.kt`
- Create: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/navigation/AuthNavigation.kt`

- [ ] **Step 1: Create LoginScreen**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/login/LoginScreen.kt`
```kotlin
package com.ecooia.feature.auth.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecooia.core.ui.component.EcooiaButton
import com.ecooia.core.ui.component.EcooiaButtonStyle
import com.ecooia.core.ui.component.EcooiaTextField

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToVerify: (email: String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onLoginSuccess()
    }

    LaunchedEffect(uiState.requiresVerification) {
        if (uiState.requiresVerification) {
            uiState.verificationEmail?.let { onNavigateToVerify(it) }
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "EcooIA",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Iniciá sesión en tu cuenta",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(32.dp))

            EcooiaTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                error = uiState.emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(Modifier.height(16.dp))

            EcooiaTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Contraseña",
                error = uiState.passwordError,
                visualTransformation = if (isPasswordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { viewModel.onLoginClick() }
                ),
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            if (isPasswordVisible) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = if (isPasswordVisible) "Ocultar contraseña"
                            else "Mostrar contraseña"
                        )
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            EcooiaButton(
                text = "Iniciar sesión",
                onClick = viewModel::onLoginClick,
                isLoading = uiState.isLoading
            )

            Spacer(Modifier.height(16.dp))

            EcooiaButton(
                text = "Crear cuenta",
                onClick = onNavigateToRegister,
                style = EcooiaButtonStyle.Text
            )
        }
    }
}
```

- [ ] **Step 2: Create RegisterScreen**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/register/RegisterScreen.kt`
```kotlin
package com.ecooia.feature.auth.ui.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecooia.core.ui.component.EcooiaButton
import com.ecooia.core.ui.component.EcooiaButtonStyle
import com.ecooia.core.ui.component.EcooiaTextField
import com.ecooia.core.ui.component.EcooiaTopBar

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToVerify: (email: String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            uiState.verificationEmail?.let { onNavigateToVerify(it) }
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = { EcooiaTopBar(title = "Crear cuenta", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                text = "Registrá tu organización",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(24.dp))

            EcooiaTextField(
                value = uiState.orgName,
                onValueChange = viewModel::onOrgNameChange,
                label = "Nombre de la organización",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(Modifier.height(12.dp))

            EcooiaTextField(
                value = uiState.fullName,
                onValueChange = viewModel::onFullNameChange,
                label = "Tu nombre completo",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(Modifier.height(12.dp))

            EcooiaTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(Modifier.height(12.dp))

            EcooiaTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Contraseña",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Mínimo 8 caracteres: mayúscula, minúscula, número y carácter especial",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            EcooiaButton(
                text = "Crear cuenta",
                onClick = viewModel::onRegisterClick,
                isLoading = uiState.isLoading
            )

            Spacer(Modifier.height(16.dp))

            EcooiaButton(
                text = "Ya tengo cuenta",
                onClick = onNavigateBack,
                style = EcooiaButtonStyle.Text
            )
        }
    }
}
```

- [ ] **Step 3: Create VerifyCodeScreen**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/verify/VerifyCodeScreen.kt`
```kotlin
package com.ecooia.feature.auth.ui.verify

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecooia.core.ui.component.EcooiaButton
import com.ecooia.core.ui.component.EcooiaButtonStyle
import com.ecooia.core.ui.component.EcooiaTextField
import com.ecooia.core.ui.component.EcooiaTopBar

@Composable
fun VerifyCodeScreen(
    onVerifySuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: VerifyCodeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onVerifySuccess()
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(uiState.resendMessage) {
        uiState.resendMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = { EcooiaTopBar(title = "Verificar email", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Ingresá el código de 6 dígitos que enviamos a",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = uiState.email,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            EcooiaTextField(
                value = uiState.code,
                onValueChange = viewModel::onCodeChange,
                label = "Código de verificación",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(Modifier.height(24.dp))

            EcooiaButton(
                text = "Verificar",
                onClick = viewModel::onVerifyClick,
                isLoading = uiState.isLoading,
                enabled = uiState.code.length == 6
            )

            Spacer(Modifier.height(16.dp))

            EcooiaButton(
                text = if (uiState.isResending) "Reenviando..." else "Reenviar código",
                onClick = viewModel::onResendClick,
                style = EcooiaButtonStyle.Text,
                enabled = !uiState.isResending
            )
        }
    }
}
```

- [ ] **Step 4: Create AuthNavigation**

File: `feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/navigation/AuthNavigation.kt`
```kotlin
package com.ecooia.feature.auth.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.ecooia.feature.auth.ui.login.LoginScreen
import com.ecooia.feature.auth.ui.register.RegisterScreen
import com.ecooia.feature.auth.ui.verify.VerifyCodeScreen

const val AUTH_GRAPH_ROUTE = "auth"
const val LOGIN_ROUTE = "auth/login"
const val REGISTER_ROUTE = "auth/register"
const val VERIFY_ROUTE = "auth/verify/{email}"

fun NavGraphBuilder.authGraph(
    navController: NavController,
    onLoginSuccess: () -> Unit
) {
    navigation(startDestination = LOGIN_ROUTE, route = AUTH_GRAPH_ROUTE) {
        composable(LOGIN_ROUTE) {
            LoginScreen(
                onLoginSuccess = onLoginSuccess,
                onNavigateToRegister = { navController.navigate(REGISTER_ROUTE) },
                onNavigateToVerify = { email ->
                    navController.navigate("auth/verify/$email")
                }
            )
        }

        composable(REGISTER_ROUTE) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToVerify = { email ->
                    navController.navigate("auth/verify/$email") {
                        popUpTo(LOGIN_ROUTE)
                    }
                }
            )
        }

        composable(
            route = VERIFY_ROUTE,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) {
            VerifyCodeScreen(
                onVerifySuccess = onLoginSuccess,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
```

- [ ] **Step 5: Verify feature:auth compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew :feature:auth:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

```bash
git add feature/auth/src/main/kotlin/com/ecooia/feature/auth/ui/
git commit -m "feat(feature:auth): add screens (Login, Register, VerifyCode) and navigation graph"
```

---

## Chunk 5: App Shell & Navigation

### Task 14: App module — Hilt setup and Application class

**Files:**
- Create: `app/src/main/kotlin/com/ecooia/app/EcooiaApplication.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Delete old file: `app/src/main/java/com/ecooia/app/MainActivity.kt` (will recreate in kotlin dir)
- Delete old theme files: `app/src/main/java/com/ecooia/app/ui/theme/` (moved to core:ui)

- [ ] **Step 1: Create EcooiaApplication**

File: `app/src/main/kotlin/com/ecooia/app/EcooiaApplication.kt`
```kotlin
package com.ecooia.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EcooiaApplication : Application()
```

- [ ] **Step 2: Create MainViewModel**

File: `app/src/main/kotlin/com/ecooia/app/MainViewModel.kt`
```kotlin
package com.ecooia.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.usecase.ValidateSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AppState {
    data object Loading : AppState
    data object Authenticated : AppState
    data object RequiresVerification : AppState
    data object NotAuthenticated : AppState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val validateSessionUseCase: ValidateSessionUseCase
) : ViewModel() {

    private val _appState = MutableStateFlow<AppState>(AppState.Loading)
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            _appState.value = AppState.Loading
            when (val result = validateSessionUseCase()) {
                is Result.Success -> {
                    _appState.value = when (result.data) {
                        SessionStatus.Authenticated -> AppState.Authenticated
                        SessionStatus.RequiresVerification -> AppState.RequiresVerification
                        SessionStatus.Expired, SessionStatus.NotAuthenticated -> AppState.NotAuthenticated
                    }
                }
                is Result.Error -> _appState.value = AppState.NotAuthenticated
            }
        }
    }

    fun onLoginSuccess() {
        _appState.value = AppState.Authenticated
    }

    fun onLogout() {
        _appState.value = AppState.NotAuthenticated
    }
}
```

- [ ] **Step 3: Create TopLevelDestination**

File: `app/src/main/kotlin/com/ecooia/app/navigation/TopLevelDestination.kt`
```kotlin
package com.ecooia.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    Home(route = "home", icon = Icons.Default.Home, label = "Inicio"),
    Core(route = "core", icon = Icons.Default.MenuBook, label = "CORE"),
    Chat(route = "chat", icon = Icons.Default.Chat, label = "Chat"),
    Agents(route = "agents", icon = Icons.Default.SmartToy, label = "Agentes"),
    More(route = "more", icon = Icons.Default.MoreHoriz, label = "Más");
}
```

- [ ] **Step 4: Create EcooiaNavHost**

File: `app/src/main/kotlin/com/ecooia/app/navigation/EcooiaNavHost.kt`
```kotlin
package com.ecooia.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ecooia.feature.auth.ui.navigation.AUTH_GRAPH_ROUTE
import com.ecooia.feature.auth.ui.navigation.authGraph

@Composable
fun EcooiaNavHost(
    navController: NavHostController,
    startDestination: String,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        authGraph(
            navController = navController,
            onLoginSuccess = onLoginSuccess
        )

        // Placeholder screens for main app — will be replaced in Plans 2-6
        composable(TopLevelDestination.Home.route) {
            PlaceholderScreen("Dashboard")
        }
        composable(TopLevelDestination.Core.route) {
            PlaceholderScreen("CORE Builder")
        }
        composable(TopLevelDestination.Chat.route) {
            PlaceholderScreen("Chat")
        }
        composable(TopLevelDestination.Agents.route) {
            PlaceholderScreen("Agentes")
        }
        composable(TopLevelDestination.More.route) {
            PlaceholderScreen("Más")
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}
```

- [ ] **Step 5: Create new MainActivity with Hilt and navigation**

File: `app/src/main/kotlin/com/ecooia/app/MainActivity.kt`
```kotlin
package com.ecooia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ecooia.app.navigation.EcooiaNavHost
import com.ecooia.app.navigation.TopLevelDestination
import com.ecooia.core.ui.component.EcooiaLoadingState
import com.ecooia.core.ui.theme.EcooiaTheme
import com.ecooia.feature.auth.ui.navigation.AUTH_GRAPH_ROUTE
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcooiaTheme {
                val appState by viewModel.appState.collectAsStateWithLifecycle()
                EcooiaApp(
                    appState = appState,
                    onLoginSuccess = viewModel::onLoginSuccess
                )
            }
        }
    }
}

@Composable
private fun EcooiaApp(
    appState: AppState,
    onLoginSuccess: () -> Unit
) {
    when (appState) {
        AppState.Loading -> EcooiaLoadingState()
        else -> {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            // Show bottom bar only when authenticated and not in auth flow
            val isInAuthFlow = currentDestination?.hierarchy?.any {
                it.route == AUTH_GRAPH_ROUTE
            } == true
            val showBottomBar = appState == AppState.Authenticated && !isInAuthFlow

            val startDestination = when (appState) {
                AppState.Authenticated -> TopLevelDestination.Home.route
                else -> AUTH_GRAPH_ROUTE
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    AnimatedVisibility(
                        visible = showBottomBar,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        NavigationBar {
                            TopLevelDestination.entries.forEach { destination ->
                                val isSelected = currentDestination?.hierarchy?.any {
                                    it.route == destination.route
                                } == true

                                NavigationBarItem(
                                    icon = {
                                        Icon(destination.icon, contentDescription = destination.label)
                                    },
                                    label = { Text(destination.label) },
                                    selected = isSelected,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(TopLevelDestination.Home.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                EcooiaNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    onLoginSuccess = {
                        onLoginSuccess()
                        navController.navigate(TopLevelDestination.Home.route) {
                            popUpTo(AUTH_GRAPH_ROUTE) { inclusive = true }
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
```

- [ ] **Step 6: Update AndroidManifest.xml**

File: `app/src/main/AndroidManifest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:name=".EcooiaApplication"
        android:allowBackup="false"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.EcooIA">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.EcooIA">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

- [ ] **Step 7: Remove old source files from app/src/main/java/**

```bash
rm -rf app/src/main/java/com/ecooia/app/
```

The code is now in `app/src/main/kotlin/com/ecooia/app/`.

- [ ] **Step 8: Verify full project compiles**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 9: Commit**

```bash
git add app/ -A
git commit -m "feat(app): add Hilt setup, MainActivity with bottom navigation, and auth integration"
```

---

### Task 15: Verify end-to-end and run tests

- [ ] **Step 1: Run all unit tests**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew test`
Expected: ALL TESTS PASSED

- [ ] **Step 2: Run lint**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew lint`
Expected: No critical issues

- [ ] **Step 3: Verify app installs on emulator (manual)**

Run: `cd /home/jcuellar/Desarrollos/ecooiApp && ./gradlew installDebug`
Expected: App installs, shows login screen

- [ ] **Step 4: Final commit with all fixes**

If any compilation or lint issues were found, fix them and commit:
```bash
git add -A
git commit -m "fix: resolve compilation and lint issues from foundation setup"
```

---

## Summary

Plan 1 creates the complete foundation:

| Module | What it provides |
|--------|-----------------|
| `build-logic` | Convention plugins for consistent module configuration |
| `:core:common` | Result wrapper, domain models (User, Organization, SystemRole), utilities |
| `:core:network` | Retrofit + OkHttp, auth interceptors, token management (encrypted), connectivity monitor |
| `:core:database` | Room database with UserEntity and UserDao |
| `:core:ui` | EcooIA Material3 theme (light/dark), custom colors, shared components |
| `:feature:auth` | Full auth flow: login, register, verify code (domain + data + UI layers) |
| `:app` | Hilt application, MainActivity with bottom navigation, auth flow integration |

**Next:** Plan 2 (Dashboard & Notifications) builds on this foundation to add the dashboard home screen, notification system, and FCM integration.
