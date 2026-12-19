package com.signalcrow.signalcrow.service

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.Modifier
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile

internal class IosKeyValueStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : KeyValueStorage {
    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun getDouble(key: String): Double? {
        if (defaults.objectForKey(key) == null) return null
        return defaults.doubleForKey(key)
    }

    override fun putDouble(key: String, value: Double) {
        defaults.setDouble(value, forKey = key)
    }

    override fun getLong(key: String): Long? {
        if (defaults.objectForKey(key) == null) return null
        return defaults.integerForKey(key).toLong()
    }

    override fun putLong(key: String, value: Long) {
        defaults.setInteger(value, forKey = key)
    }

    override fun getInt(key: String): Int? {
        if (defaults.objectForKey(key) == null) return null
        return defaults.integerForKey(key).toInt()
    }

    override fun putInt(key: String, value: Int) {
        defaults.setInteger(value.toLong(), forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}

@OptIn(ExperimentalForeignApi::class)
internal class IosCacheFileStorage : CacheFileStorage {
    private fun appSupportDirPath(): String {
        val fm = NSFileManager.defaultManager
        val url: NSURL? = fm.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
        return url?.path ?: "/tmp"
    }

    override suspend fun readText(fileName: String): String? = withContext(Dispatchers.IO) {
        val path = "${appSupportDirPath()}/$fileName"
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return@withContext null
        NSString.stringWithContentsOfFile(path, encoding = NSUTF8StringEncoding, error = null)
    }

    override suspend fun writeTextAtomic(fileName: String, content: String) = withContext(Dispatchers.IO) {
        val path = "${appSupportDirPath()}/$fileName"
        val nsString = NSString.create(string = content)
        nsString.writeToFile(
            path = path,
            atomically = true,
            encoding = NSUTF8StringEncoding,
            error = null,
        )
        Unit
    }
}

internal fun createIosAntennaCacheService(): AntennaCacheService = AntennaCacheService(
    kv = IosKeyValueStorage(),
    files = IosCacheFileStorage(),
)

internal actual fun createHttpClient(): HttpClient = HttpClient(Darwin) {
    engine {
        configureRequest {
            setTimeoutInterval(45.0)
        }
    }
}

internal actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

internal actual val keepMapComposedWhenHidden: Boolean = true

internal actual val supportsMapLibreLayers: Boolean = true

internal actual fun Modifier.webNativeScroll(
    state: ScrollableState,
    isVertical: Boolean,
    invertDelta: Boolean,
): Modifier = this
