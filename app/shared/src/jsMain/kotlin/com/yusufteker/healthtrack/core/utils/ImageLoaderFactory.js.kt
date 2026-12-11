package com.yusufteker.healthtrack.core.utils

import coil3.PlatformContext
import coil3.disk.DiskCache
import io.ktor.client.HttpClient

internal actual fun createPlatformDiskCache(context: PlatformContext): DiskCache? = null

internal actual fun createImageHttpClient(): HttpClient = HttpClient()
