import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties().apply {
    require(versionPropsFile.exists()) { "Missing version.properties at ${versionPropsFile.path}" }
    versionPropsFile.inputStream().use(::load)
}

fun Properties.requireNonNegativeInt(key: String): Int {
    val raw = getProperty(key)?.trim() ?: error("Missing $key in version.properties")
    return raw.toIntOrNull()?.takeIf { it >= 0 }
        ?: error("Invalid $key in version.properties: $raw")
}

val appVersionMajor = versionProps.requireNonNegativeInt("VERSION_MAJOR")
val appVersionMinor = versionProps.requireNonNegativeInt("VERSION_MINOR")
val appVersionPatch = versionProps.requireNonNegativeInt("VERSION_PATCH")
val appVersionCode = versionProps.requireNonNegativeInt("VERSION_CODE").also {
    require(it >= 1) { "VERSION_CODE in version.properties must be >= 1" }
}
val appVersionName = "$appVersionMajor.$appVersionMinor.$appVersionPatch"

android {
    namespace = "com.bgm.personal"
    compileSdk = 37

    defaultConfig {
        applicationId = "it.angelinux.bgm"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.9.6")
    implementation("androidx.window:window:1.5.1")
    implementation("androidx.documentfile:documentfile:1.1.0")
    testImplementation("junit:junit:4.13.2")

    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }
