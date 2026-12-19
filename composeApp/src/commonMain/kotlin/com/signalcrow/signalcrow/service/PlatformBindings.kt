package com.signalcrow.signalcrow.service

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.Modifier
import io.ktor.client.HttpClient

internal interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun getDouble(key: String): Double?
    fun putDouble(key: String, value: Double)
    fun getLong(key: String): Long?
    fun putLong(key: String, value: Long)
    fun getInt(key: String): Int?
    fun putInt(key: String, value: Int)
    fun remove(key: String)
}

internal interface CacheFileStorage {
    suspend fun readText(fileName: String): String?
    suspend fun writeTextAtomic(fileName: String, content: String)
}

internal expect fun createHttpClient(): HttpClient

internal expect fun currentTimeMillis(): Long

internal expect val keepMapComposedWhenHidden: Boolean

internal expect val supportsMapLibreLayers: Boolean

internal expect fun Modifier.webNativeScroll(
    state: ScrollableState,
    isVertical: Boolean = true,
    invertDelta: Boolean = false,
): Modifier
