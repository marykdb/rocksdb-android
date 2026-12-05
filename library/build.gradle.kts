@file:Suppress("UnstableApiUsage")

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "io.maryk.rocksdb"
version = "11.14.0"

val lz4Version = providers.gradleProperty("rocksdbLz4Version").get()
val lz4Home = rootDir.resolve("lz4/lz4/lz4-$lz4Version")
val zstdVersion = providers.gradleProperty("rocksdbZstdVersion").get()
val zstdHeaders = rootDir.resolve("zstd/zstd-$zstdVersion/lib")

android {
    namespace = "org.rocksdb"
    compileSdk = 37
    testBuildType = "release"
    ndkVersion = "30.0.16248370"
    defaultConfig {
        minSdk = 21
        aarMetadata {
            minCompileSdk = 36
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        externalNativeBuild {
            cmake {
                arguments.addAll(
                    arrayOf(
                        "-DWITH_GFLAGS=NO",
                        "-DCMAKE_SYSTEM_NAME=Android",
                        "-DCMAKE_POSITION_INDEPENDENT_CODE=ON",
                        "-DWITH_TESTS=OFF",
                        "-DANDROID_STL=c++_shared",
                        "-DPORTABLE=ON",
                        "-DWITH_ZLIB=ON",
                        "-DWITH_LZ4=ON",
                        "-Dlz4_ROOT_DIR=$lz4Home",
                        "-DWITH_ZSTD=ON",
                        "-DZSTD_INCLUDE_DIRS=$zstdHeaders",
                        "-DWITH_SNAPPY=ON",
                        "-DWITH_BZ2=ON",
                        "-DWITH_TESTS=OFF",
                        "-DWITH_TOOLS=OFF",
                        "-DWITH_JNI=ON",
                        "-Wno-error",
                        "-DCMAKE_WARN_DEPRECATED=FALSE",
                        "-Wno-dev",
                    )
                )
                targets.add("rocksdbjni")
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
        isCoreLibraryDesugaringEnabled = true
    }
    lint {
        lintConfig = file("lint.xml")
    }
    sourceSets {
        this["main"].run {
            java.directories.add("../rocksdb/java/src/main/java")
        }
        this["androidTest"].run {
            java.directories.add("src/androidTest/kotlin")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_1_8)
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}

tasks.whenTaskAdded {
    if(name.startsWith("configureCMake")) {
        dependsOn(":lz4:copyReleaseJniLibsProjectAndLocalJars")
        dependsOn(":snappy:copyReleaseJniLibsProjectAndLocalJars")
        dependsOn(":bz2:copyReleaseJniLibsProjectAndLocalJars")
        dependsOn(":zstd:copyReleaseJniLibsProjectAndLocalJars")
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
}

mavenPublishing {
    coordinates(artifactId = "rocksdb-android")

    pom {
        name.set("rocksdb-android")
        description.set("Android RocksDB library")
        inceptionYear.set("2019")
        url.set("https://github.com/marykdb/rocksdb-android")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }

        developers {
            developer {
                id.set("jurmous")
                name.set("Jurriaan Mous")
                url.set("https://github.com/jurmous/")
            }
        }

        scm {
            url.set("https://github.com/marykdb/rocksdb-android")
            connection.set("scm:git:git://github.com/marykdb/rocksdb-android.git")
            developerConnection.set("scm:git:ssh://git@github.com/marykdb/rocksdb-android.git")
        }
    }
}
