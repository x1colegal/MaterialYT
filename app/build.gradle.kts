import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.x1colegal.materialyt"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.x1colegal.materialyt"
        minSdk = 21
        targetSdk = 36
        versionCode = 228
        versionName = "9.0"
    }
    signingConfigs {
        getByName("debug") {
            val customKeystore = file("${System.getProperty("user.home")}/.android/debug.keystore")
            if (customKeystore.exists()) {
                storeFile = customKeystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    packaging { resources.excludes += listOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/LICENSE*", "/META-INF/NOTICE*") }
}

val generateEjsAssets by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/ejsAssets")
    outputs.dir(outputDir)
    doLast {
        val target = outputDir.get().asFile.apply { mkdirs() }
        val files = mapOf(
            "yt.solver.lib.min.js" to Pair("https://github.com/yt-dlp/ejs/releases/download/0.9.0/yt.solver.lib.min.js", "e6fe4b2737342acc9d89fa5f92d396327f70e4eb440502559dd10698db4eeb92"),
            "yt.solver.core.min.js" to Pair("https://github.com/yt-dlp/ejs/releases/download/0.9.0/yt.solver.core.min.js", "0d53402acfb7633a0cef0f7721a4c6afcaf535e69b9929b3735cd91d86b4d304")
        )
        files.forEach { (name, source) ->
            val destination = target.resolve(name)
            val existingDigest = if (destination.exists()) {
                MessageDigest.getInstance("SHA-256").digest(destination.readBytes()).joinToString("") { "%02x".format(it) }
            } else ""
            if (existingDigest != source.second) URI(source.first).toURL().openStream().use { input -> destination.outputStream().use(input::copyTo) }
            val digest = MessageDigest.getInstance("SHA-256").digest(destination.readBytes()).joinToString("") { "%02x".format(it) }
            check(digest == source.second) { "Unexpected SHA-256 for $name: $digest" }
        }
    }
}

android.sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generated/ejsAssets"))
tasks.named("preBuild").configure { dependsOn(generateEjsAssets) }

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs_nio:2.1.2")
    implementation("com.eclipsesource.j2v8:j2v8:6.2.1@aar")
    // This Compose line retains Android 5.0 (API 21) support.
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.media:media:1.7.0")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.okhttp3:okhttp:5.4.0")
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    implementation("org.bouncycastle:bctls-jdk18on:1.87")
    implementation(project(":sabr"))
    implementation("org.jsoup:jsoup:1.18.3")
    
    implementation("com.google.android.exoplayer:exoplayer:2.19.1")
    implementation("com.google.android.exoplayer:extension-okhttp:2.19.1")
    implementation("com.jakewharton.timber:timber:5.0.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
