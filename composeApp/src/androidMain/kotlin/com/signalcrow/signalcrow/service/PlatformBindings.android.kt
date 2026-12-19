package com.signalcrow.signalcrow.service

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.Modifier
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

internal class AndroidKeyValueStorage(
    private val prefs: SharedPreferences,
) : KeyValueStorage {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun getDouble(key: String): Double? {
        if (!prefs.contains(key)) return null
        return Double.fromBits(prefs.getLong(key, 0L))
    }

    override fun putDouble(key: String, value: Double) {
        prefs.edit().putLong(key, value.toRawBits()).apply()
    }

    override fun getLong(key: String): Long? {
        if (!prefs.contains(key)) return null
        return prefs.getLong(key, 0L)
    }

    override fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    override fun getInt(key: String): Int? {
        if (!prefs.contains(key)) return null
        return prefs.getInt(key, 0)
    }

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}

internal class AndroidCacheFileStorage(
    private val baseDir: File,
) : CacheFileStorage {
    override suspend fun readText(fileName: String): String? = withContext(Dispatchers.IO) {
        val file = File(baseDir, fileName)
        if (!file.exists()) return@withContext null
        file.readText()
    }

    override suspend fun writeTextAtomic(fileName: String, content: String) = withContext(Dispatchers.IO) {
        if (!baseDir.exists()) baseDir.mkdirs()
        val file = File(baseDir, fileName)
        val tmpFile = File(baseDir, "$fileName.tmp")
        tmpFile.writeText(content)
        if (!tmpFile.renameTo(file)) {
            tmpFile.copyTo(file, overwrite = true)
            tmpFile.delete()
        }
    }
}

internal fun createAndroidAntennaCacheService(context: Context): AntennaCacheService {
    val appContext = context.applicationContext
    val prefs = appContext.getSharedPreferences("signalcrow_prefs", Context.MODE_PRIVATE)
    return AntennaCacheService(
        kv = AndroidKeyValueStorage(prefs),
        files = AndroidCacheFileStorage(appContext.filesDir),
    )
}

internal actual fun createHttpClient(): HttpClient = HttpClient(OkHttp) {
    engine {
        config {
            connectTimeout(45, TimeUnit.SECONDS)
            readTimeout(45, TimeUnit.SECONDS)
            writeTimeout(45, TimeUnit.SECONDS)
        }
    }
}

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual val keepMapComposedWhenHidden: Boolean = true

internal actual val supportsMapLibreLayers: Boolean = true

internal actual fun Modifier.webNativeScroll(
    state: ScrollableState,
    isVertical: Boolean,
    invertDelta: Boolean,
): Modifier = this
