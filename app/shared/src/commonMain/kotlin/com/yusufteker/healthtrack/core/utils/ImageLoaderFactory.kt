package com.yusufteker.healthtrack.core.utils

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.disk.DiskCache
import coil3.intercept.Interceptor
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageResult
import coil3.request.crossfade
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient

internal expect fun createPlatformDiskCache(context: PlatformContext): DiskCache?

internal expect fun createImageHttpClient(): HttpClient

/**
 * Builds the singleton Coil 3 [ImageLoader] with:
 * - Platform-persistent disk cache (NSCachesDirectory on iOS instead of volatile NSTemporaryDirectory).
 * - Dedicated Ktor client (bypassing iOS NSURLCache so it cannot conflict with Coil's DiskCache).
 * - Self-healing disk-cache interceptor that evicts corrupted/0-byte cached entries and retries once from network.
 */
fun createAppImageLoader(context: PlatformContext): ImageLoader {
    val diskCache = createPlatformDiskCache(context)
    return ImageLoader.Builder(context)
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, percent = 0.25)
                .build()
        }
        .apply {
            if (diskCache != null) {
                diskCache(diskCache)
            }
        }
        .components {
            add(SelfHealingDiskCacheInterceptor { diskCache })
            add(KtorNetworkFetcherFactory(httpClient = { createImageHttpClient() }))
        }
        .crossfade(true)
        .build()
}

private class SelfHealingDiskCacheInterceptor(
    private val diskCacheProvider: () -> DiskCache?
) : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val result = chain.proceed()
        if (result !is ErrorResult) return result

        val request = chain.request
        val dataString = request.data.toString()
        Napier.w(
            message = "Image load failed for $dataString (diskRead=${request.diskCachePolicy.readEnabled})",
            throwable = result.throwable,
            tag = "CoilImageLoader"
        )

        // If this request may have read a stale, 0-byte, or undecodable entry from disk cache,
        // evict that key and retry once directly from network (writing a fresh copy back to disk).
        if (request.diskCachePolicy.readEnabled &&
            (dataString.startsWith("http://") || dataString.startsWith("https://"))
        ) {
            val key = request.diskCacheKey ?: dataString
            try {
                diskCacheProvider()?.remove(key)
            } catch (_: Throwable) {
                // Best-effort cache eviction
            }
            val retryRequest = request.newBuilder()
                .diskCachePolicy(CachePolicy.WRITE_ONLY)
                .build()
            return chain.withRequest(retryRequest).proceed()
        }

        return result
    }
}
