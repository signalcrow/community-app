package com.signalcrow.signalcrow.service

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import kotlinx.browser.localStorage
import kotlinx.browser.window
import org.w3c.dom.events.Event
import org.w3c.dom.events.WheelEvent
import kotlin.js.Date
import kotlin.math.abs

internal class WebKeyValueStorage(
    private val prefix: String = "signalcrow_kv_",
) : KeyValueStorage {
    private val memoryFallback = mutableMapOf<String, String>()

    private fun readRaw(key: String): String? {
        val fullKey = "$prefix$key"
        return runCatching { localStorage.getItem(fullKey) }.getOrNull() ?: memoryFallback[fullKey]
    }

    private fun writeRaw(key: String, value: String) {
        val fullKey = "$prefix$key"
        memoryFallback[fullKey] = value
        runCatching { localStorage.setItem(fullKey, value) }
    }

    override fun getString(key: String): String? = readRaw(key)

    override fun putString(key: String, value: String) {
        writeRaw(key, value)
    }

    override fun getDouble(key: String): Double? = readRaw(key)?.toDoubleOrNull()

    override fun putDouble(key: String, value: Double) {
        writeRaw(key, value.toString())
    }

    override fun getLong(key: String): Long? = readRaw(key)?.toLongOrNull()

    override fun putLong(key: String, value: Long) {
        writeRaw(key, value.toString())
    }

    override fun getInt(key: String): Int? = readRaw(key)?.toIntOrNull()

    override fun putInt(key: String, value: Int) {
        writeRaw(key, value.toString())
    }

    override fun remove(key: String) {
        val fullKey = "$prefix$key"
        memoryFallback.remove(fullKey)
        runCatching { localStorage.removeItem(fullKey) }
    }
}

internal class WebCacheFileStorage(
    private val prefix: String = "signalcrow_file_",
) : CacheFileStorage {
    private val memoryCache = mutableMapOf<String, String>()

    override suspend fun readText(fileName: String): String? {
        memoryCache[fileName]?.let { return it }
        return runCatching { localStorage.getItem("$prefix$fileName") }.getOrNull()
    }

    override suspend fun writeTextAtomic(fileName: String, content: String) {
        memoryCache[fileName] = content
        if (content.length < 512_000) {
            runCatching { localStorage.setItem("$prefix$fileName", content) }
        }
    }
}

internal fun createWebAntennaCacheService(): AntennaCacheService = AntennaCacheService(
    kv = WebKeyValueStorage(),
    files = WebCacheFileStorage(),
)

internal actual fun createHttpClient(): HttpClient = HttpClient(Js)

internal actual fun currentTimeMillis(): Long = Date.now().toLong()

internal actual val keepMapComposedWhenHidden: Boolean = false

internal actual val supportsMapLibreLayers: Boolean = false

internal actual fun Modifier.webNativeScroll(
    state: ScrollableState,
    isVertical: Boolean,
    invertDelta: Boolean,
): Modifier = composed {
    val density = LocalDensity.current.density
    var bounds by remember { mutableStateOf(Rect.Zero) }

    DisposableEffect(state, isVertical, invertDelta, density) {
        val listener: (Event) -> Unit = listener@{ rawEvent ->
            val wheelEvent = rawEvent as? WheelEvent ?: return@listener
            if (wheelEvent.ctrlKey) return@listener
            if (bounds.isEmpty) return@listener

            val px = wheelEvent.clientX.toFloat() * density
            val py = wheelEvent.clientY.toFloat() * density
            if (!bounds.contains(Offset(px, py))) return@listener

            val scale = when (wheelEvent.deltaMode) {
                WheelEvent.DOM_DELTA_LINE -> 32f
                WheelEvent.DOM_DELTA_PAGE -> window.innerHeight.toFloat().coerceAtLeast(320f)
                else -> 1f
            }

            val rawDx = wheelEvent.deltaX.toFloat() * scale
            val rawDy = wheelEvent.deltaY.toFloat() * scale

            val primaryDelta = if (isVertical) {
                if (rawDy != 0f && abs(rawDx) <= abs(rawDy) * 2.5f) rawDy else 0f
            } else {
                if (rawDx != 0f && abs(rawDx) > abs(rawDy) * 1.25f) rawDx else 0f
            }

            if (primaryDelta == 0f) return@listener

            wheelEvent.preventDefault()
            wheelEvent.stopImmediatePropagation()

            val signedDelta = if (invertDelta) -primaryDelta * density else primaryDelta * density
            state.dispatchRawDelta(signedDelta)
        }

        val options = js("({ capture: true, passive: false })")
        window.asDynamic().addEventListener("wheel", listener, options)

        onDispose {
            window.asDynamic().removeEventListener("wheel", listener, options)
        }
    }

    this.onGloballyPositioned { coords ->
        bounds = coords.boundsInWindow()
    }
}
