package com.yusufteker.healthtrack.core.utils

import coil3.PlatformContext
import coil3.disk.DiskCache
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

internal actual fun createPlatformDiskCache(context: PlatformContext): DiskCache? {
    val cachesDir = NSSearchPathForDirectoriesInDomains(
        directory = NSCachesDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true
    ).firstOrNull() as? String

    val cachePath = if (!cachesDir.isNullOrBlank()) {
        "$cachesDir/coil3_image_cache".toPath()
    } else {
        FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "coil3_image_cache"
    }

    return DiskCache.Builder()
        .directory(cachePath)
        .maxSizeBytes(128L * 1024L * 1024L)
        .build()
}

internal actual fun createImageHttpClient(): HttpClient = HttpClient(Darwin) {
    engine {
        configureRequest {
            // Avoid double-caching / 304 empty-body conflicts between iOS NSURLCache and Coil's DiskCache.
            setCachePolicy(NSURLRequestReloadIgnoringLocalCacheData)
            setTimeoutInterval(20.0)
        }
        configureSession {
            setURLCache(null)
        }
    }
}
