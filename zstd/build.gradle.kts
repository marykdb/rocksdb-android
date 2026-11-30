@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.library")
}

val zstdVersion = providers.gradleProperty("rocksdbZstdVersion").get()
val zstdSha = "2ba599ae2a257976278e7e71e998433a387bfd18aa7b78678229fd5d84f5e9b8"

group = "io.maryk.zstd"
version = zstdVersion

val zstdHome = projectDir.resolve("zstd-$zstdVersion")

android {
    namespace = "zstd"
    compileSdk = 36
    ndkVersion = "29.0.14206865"
    defaultConfig {
        minSdk = 21
        externalNativeBuild {
            cmake {
                targets.add("libzstd_shared")
                arguments.addAll(
                    listOf(
                        "-DZSTD_BUILD_SHARED=ON",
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
            path = zstdHome.resolve("build/cmake/CMakeLists.txt")
            version = "3.31.3"
        }
    }
}

val downloadZstd = tasks.register<Exec>("downloadZstd") {
    workingDir = projectDir
    commandLine("./downloadZstd.sh", zstdVersion, zstdSha)
}

tasks.withType<com.android.build.gradle.tasks.ExternalNativeBuildJsonTask> {
    dependsOn(downloadZstd)
}
