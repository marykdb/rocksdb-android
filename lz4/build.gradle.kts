@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.library")
}

val lz4Version = providers.gradleProperty("rocksdbLz4Version").get()
val lz4Sha = "683fed08a844ad012196381e40badf80c0bbe4962959761416d41c9e67d77ec7"

group = "io.maryk.lz4"
version = lz4Version

val lz4Home = projectDir.resolve("lz4/lz4-$lz4Version")

android {
    namespace = "lz4"
    compileSdk = 37
    ndkVersion = "30.0.16248370"
    defaultConfig {
        minSdk = 21
        externalNativeBuild {
            cmake {
                targets.add("liblz4")
                arguments.addAll(
                    listOf(
                        "-DLZ4_PATH=${lz4Home.absolutePath}/lib/",
                        "-DCMAKE_WARN_DEPRECATED=FALSE",
                        "-Wno-dev",
                    )
                )
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    externalNativeBuild {
        cmake {
            path = File("$projectDir/CMakeLists.txt")
            version = "4.1.2"
        }
    }
}

val downloadLz4 = tasks.register<Exec>("downloadLz4") {
    workingDir = projectDir
    commandLine("./downloadLz4.sh", lz4Version, lz4Sha)
}

tasks.withType<com.android.build.gradle.tasks.ExternalNativeBuildJsonTask> {
    dependsOn(downloadLz4)
}
