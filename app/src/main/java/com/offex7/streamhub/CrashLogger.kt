package com.offex7.streamhub

import android.content.Context
import android.os.Process
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

object CrashLogger {
    private const val TAG = "RadioTvCrashLogger"
    private const val FILE_NAME = "crash_log.txt"

    @Volatile private var applicationContext: Context? = null
    @Volatile private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appContext = context.applicationContext
            applicationContext = appContext
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, error ->
                runCatching { writeCrashEntry(appContext, thread, error) }
                    .onFailure { Log.e(TAG, "Could not write crash log", it) }
                runCatching {
                    runBlocking(Dispatchers.IO) {
                        val count = SettingsStore(appContext).recordUncaughtCrash()
                        LogExporter.log("Uncaught exception recorded; consecutive_crashes=$count")
                    }
                }.onFailure { Log.e(TAG, "Could not persist crash counter", it) }
                if (previousHandler != null) {
                    previousHandler.uncaughtException(thread, error)
                } else {
                    Process.killProcess(Process.myPid())
                    exitProcess(10)
                }
            }
            installed = true
        }
    }

    fun logHandled(message: String, error: Throwable) {
        Log.e(TAG, message, error)
        LogExporter.log("$message: \${error.message ?: error.javaClass.simpleName}")
        val context = applicationContext ?: return
        runCatching {
            val writer = StringWriter()
            error.printStackTrace(PrintWriter(writer))
            File(context.filesDir, FILE_NAME).appendText(
                "\n[Radio.TV] handled exception\n$message\n" + writer.toString()
            )
        }.onFailure { Log.e(TAG, "Could not append handled exception", it) }
    }

    fun lastCrashText(context: Context): String? = runCatching {
        File(context.applicationContext.filesDir, FILE_NAME)
            .takeIf { it.isFile && it.length() > 0L }
            ?.readText(Charsets.UTF_8)
            ?.takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun writeCrashEntry(context: Context, thread: Thread, error: Throwable) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val stack = StringWriter().also { writer ->
            error.printStackTrace(PrintWriter(writer))
        }.toString()
        val contents = buildString {
            appendLine("[Radio.TV] crash log")
            appendLine("versionName=\${BuildConfig.VERSION_NAME}")
            appendLine("versionCode=\${BuildConfig.VERSION_CODE}")
            appendLine("timestamp=$timestamp")
            appendLine("thread=\${thread.name}")
            appendLine("stacktrace:")
            append(stack)
        }
        File(context.filesDir, FILE_NAME).writeText(contents, Charsets.UTF_8)
    }
}
