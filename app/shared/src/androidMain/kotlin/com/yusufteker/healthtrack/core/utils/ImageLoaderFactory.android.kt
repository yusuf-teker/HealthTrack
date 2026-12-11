package com.yusufteker.healthtrack.core.utils

import coil3.PlatformContext
import coil3.disk.DiskCache
import io.ktor.client.HttpClient
import okio.Path.Companion.toOkioPath

internal actual fun createPlatformDiskCache(context: PlatformContext): DiskCache? {
    return DiskCache.Builder()
        .directory(context.cacheDir.resolve("coil3_image_cache").toOkioPath())
        .maxSizeBytes(128L * 1024L * 1024L)
        .build()
}

internal actual fun createImageHttpClient(): HttpClient = HttpClient()
