package org.rocksdb

import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

private const val JNI_LOADED = "RocksDB JNI loaded"
private const val EXIT_STATUS = "RocksDB JNI exit="

@RunWith(AndroidJUnit4::class)
class RocksDBJniExitTest {
    @Test(timeout = 60_000)
    fun nativeCleanupCompletesOnProcessExit() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.context.applicationInfo
        val abi = Build.SUPPORTED_ABIS.first()
        val appProcess = if (abi.contains("64")) "/system/bin/app_process64" else "/system/bin/app_process32"
        val libraryPath = "${app.nativeLibraryDir}:${app.sourceDir}!/lib/$abi"

        // The shell-side launcher observes a normal process exit. The instrumentation
        // process itself is force-stopped after the runner returns its results.
        val command = "/system/bin/env CLASSPATH=${app.sourceDir} $appProcess -Xmx128m " +
            "/system/bin ${RocksDBJniExitProbe::class.java.name} $appProcess $libraryPath"
        val output = ParcelFileDescriptor.AutoCloseInputStream(
            instrumentation.uiAutomation.executeShellCommand(command),
        ).bufferedReader().use { it.readText() }

        assertTrue("The child did not load the packaged JNI library:\n$output",
            output.lineSequence().any { it == JNI_LOADED })
        assertTrue("The child did not exit cleanly after loading JNI:\n$output",
            output.lineSequence().any { it == "${EXIT_STATUS}0" })
    }
}

object RocksDBJniExitProbe {
    @JvmStatic
    fun main(args: Array<String>) {
        if (args.isEmpty()) {
            RocksDB.loadLibrary()
            println(JNI_LOADED)
            return
        }

        val (appProcess, libraryPath) = args
        val builder = ProcessBuilder(
            appProcess, "-Xmx128m", "-Djava.library.path=$libraryPath",
            "/system/bin", RocksDBJniExitProbe::class.java.name,
        ).redirectErrorStream(true)
        builder.environment()["LD_LIBRARY_PATH"] = libraryPath
        val child = builder.start()
        try {
            child.inputStream.bufferedReader().useLines { it.forEach(::println) }
            println("$EXIT_STATUS${child.waitFor()}")
        } finally {
            child.destroy()
        }
    }
}
