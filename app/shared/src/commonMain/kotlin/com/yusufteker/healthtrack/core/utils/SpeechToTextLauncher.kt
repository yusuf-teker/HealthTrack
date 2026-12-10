package com.yusufteker.healthtrack.core.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.theme.str

/**
 * Platform-agnostic speech-to-text contract for AI text fields.
 */
interface SpeechToTextLauncher {
    val isAvailable: Boolean
    val isListening: Boolean get() = false
    val partialTranscript: String get() = ""
    fun launch(prompt: String = trEn("Sesinizle söyleyin...", "Speak now..."), onResult: (String) -> Unit)
    fun stop() {}
}

/**
 * Creates and remembers a [SpeechToTextLauncher] instance for the current platform.
 */
@Composable
expect fun rememberSpeechToTextLauncher(): SpeechToTextLauncher

/**
 * Live inline recording status pill shown on platforms that perform in-app audio capture (e.g. iOS).
 */
@Composable
fun VoiceListeningBanner(
    speechLauncher: SpeechToTextLauncher,
    modifier: Modifier = Modifier
) {
    val activeRed = Color(0xFFEF4444)
    AnimatedVisibility(
        visible = speechLauncher.isListening,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "voicePulse")
        val dotAlpha by pulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "voiceDotAlpha"
        )
        val liveText = speechLauncher.partialTranscript.trim()

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = activeRed.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, activeRed.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(activeRed)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (liveText.isBlank()) {
                            str("Dinleniyor... Konuşabilirsiniz", "Listening... Speak now")
                        } else {
                            str("Dinleniyor...", "Listening...")
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = activeRed,
                        maxLines = 1
                    )
                    if (liveText.isNotBlank()) {
                        Text(
                            text = liveText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = activeRed,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { speechLauncher.stop() }
                ) {
                    Text(
                        text = str("Bitir", "Done"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
