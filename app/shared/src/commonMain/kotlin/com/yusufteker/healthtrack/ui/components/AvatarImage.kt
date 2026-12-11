package com.yusufteker.healthtrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

/**
 * Optimizes Cloudinary avatar URLs for crisp circular thumbnail rendering.
 * Uses `f_jpg` instead of `f_auto` so iOS SkiaImageDecoder never receives an
 * unsupported AVIF/HEIC variant.
 */
fun getOptimizedCloudinaryUrl(url: String, sizePx: Int = 200): String {
    if (!url.contains("res.cloudinary.com") || !url.contains("/upload/")) return url
    if (url.contains("/upload/w_")) return url
    return url.replaceFirst("/upload/", "/upload/w_$sizePx,h_$sizePx,c_fill,q_auto,f_jpg/")
}

/**
 * Renders a user's remote [profileImageUrl] via Coil 3 if available,
 * falling back to an initial-letter avatar badge while loading or on error.
 */
@Composable
fun AvatarImage(
    profileImageUrl: String?,
    fallbackInitial: String,
    modifier: Modifier = Modifier,
    fallbackColor: Color = MaterialTheme.colorScheme.primary,
    fallbackBackgroundBrush: Brush? = null,
    fallbackBackgroundColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
    textStyle: TextStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
    imageSizePx: Int = 200
) {
    val cleanUrl = profileImageUrl?.trim()?.takeIf { it.isNotEmpty() }
    val optimizedUrl = remember(cleanUrl, imageSizePx) {
        cleanUrl?.let { getOptimizedCloudinaryUrl(it, sizePx = imageSizePx) }
    }
    var imageLoaded by remember(optimizedUrl) { mutableStateOf(false) }

    val baseMod = modifier.clip(CircleShape)
    val bgMod = if (fallbackBackgroundBrush != null) {
        baseMod.background(fallbackBackgroundBrush)
    } else {
        baseMod.background(fallbackBackgroundColor)
    }

    Box(
        modifier = bgMod,
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            Text(
                text = fallbackInitial.take(1).uppercase().ifBlank { "?" },
                style = textStyle,
                color = fallbackColor
            )
        }
        if (optimizedUrl != null) {
            AsyncImage(
                model = optimizedUrl,
                contentDescription = "Profile Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onState = { state ->
                    imageLoaded = state is AsyncImagePainter.State.Success
                }
            )
        }
    }
}

