plugins {
    id("com.android.application") version "9.5.3"
    checkstyle
}

val engine = file(providers.gradleProperty("engineDir").orElse("../../lionengine").get())
val engineVersion = "11.0.0-SNAPSHOT"
val buildtoolsVersion = "3.0.0-SNAPSHOT"
val frontend = engine.resolve("android/platform-android/src/main")
val touch = engine.resolve("android/input-android/src/main")
val speakers = engine.resolve("android/audio-android/src/main")
val storage = engine.resolve("android/resources-android/src/main")
val launcher = engine.resolve("android/launcher-android/src/main")
for (module in listOf(frontend, touch, speakers, storage, launcher)) {
    require(module.resolve("java").isDirectory) { "Set -PengineDir to a LionEngine main checkout" }
}

android {
    namespace = "com.b3dgs.swellwindow"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "com.b3dgs.swellwindow"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        isCoreLibraryDesugaringEnabled = true
    }
    sourceSets["main"].apply {
        java.directories.add("../game/src/main/java")
        java.directories.addAll(listOf(frontend, touch).map { it.resolve("java").path })
        java.directories.add(speakers.resolve("java").path)
        java.directories.add(storage.resolve("java").path)
        java.directories.add(launcher.resolve("java").path)
        res.directories.add(frontend.resolve("res").path)
        // Game data read from the class path: strings files and the other resources of the game.
        resources.directories.add("../game/src/main/resources")
    }
    // Development data of the game stays out of the APK: asset provenance and playtest scripts.
    packaging {
        resources.excludes += listOf("**/provenance.json", "**/playtests/**")
    }
}

val buildtools = configurations.create("buildtools") { isTransitive = false }

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    // The versions of the engine modules: each is named without one.
    implementation(platform("com.b3dgs.lionengine:lionengine-bom:$engineVersion"))
    for (module in listOf("runtime", "platform-api", "input-api", "camera", "tilemap", "ui", "render-opengl")) {
        implementation("com.b3dgs.lionengine:lionengine-$module")
    }
    for (module in listOf("audio-api", "audio-codec-mp3", "audio-mixer", "composition", "resources")) {
        implementation("com.b3dgs.lionengine:lionengine-$module")
    }
    buildtools("com.b3dgs:b3dgs-buildtools:$buildtoolsVersion")
}

// Same rules, license header and suppressions as the Maven modules, on the Android launcher sources.
checkstyle {
    toolVersion = "14.1.0"
    config = resources.text.fromArchiveEntry(buildtools, "checkstyle-checker.xml")
    configProperties = mapOf(
        "checkstyle.header.file" to resources.text.fromArchiveEntry(buildtools, "checkstyle-header.txt").asFile(),
        "checkstyle.suppressions.file" to
            resources.text.fromArchiveEntry(buildtools, "checkstyle-suppressions.xml").asFile(),
    )
}

val checkstyleMain = tasks.register<Checkstyle>("checkstyleMain") {
    source("src/main/java")
    classpath = files()
}

tasks.named("preBuild") { dependsOn(checkstyleMain) }
