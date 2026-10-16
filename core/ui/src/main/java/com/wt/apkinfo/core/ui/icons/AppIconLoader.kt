package com.wt.apkinfo.core.ui.icons

import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads application icons straight from the PackageManager and keeps them in a memory cache.
 * Icons are rasterized at the requested size, so the cache does not hold oversized bitmaps.
 */
class AppIconLoader(
	context: Context,
	private val dispatcher: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(4),
) {
	private val pm = context.applicationContext.packageManager

	private val cache = object : LruCache<String, ImageBitmap>(cacheSizeBytes()) {
		override fun sizeOf(key: String, value: ImageBitmap): Int = value.asAndroidBitmap().byteCount
	}

	fun cached(packageName: String, sizePx: Int, version: Long): ImageBitmap? =
		cache.get(key(packageName, sizePx, version))

	suspend fun load(packageName: String, sizePx: Int, version: Long): ImageBitmap? {
		val key = key(packageName, sizePx, version)
		cache.get(key)?.let { return it }
		return withContext(dispatcher) {
			runCatching {
				pm.getApplicationIcon(packageName).toBitmap(sizePx, sizePx).asImageBitmap()
			}.getOrNull()?.also { cache.put(key, it) }
		}
	}

	private fun key(packageName: String, sizePx: Int, version: Long) = "$packageName|$sizePx|$version"

	private companion object {
		fun cacheSizeBytes(): Int =
			(Runtime.getRuntime().maxMemory() / 8).coerceAtMost(32L * 1024 * 1024).toInt()
	}
}
