package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.feature.body.presentation.BodyMeasurementZone
import com.yusufteker.healthtrack.feature.body.presentation.BodyState
import com.yusufteker.healthtrack.feature.body.presentation.BodyVisualMode
import kotlin.math.roundToInt

/**
 * Interactive 3D WebGL human body viewer backed by Blender/MPFB `human_body.glb`
 * with 19 real-time morph targets and 360° touch orbit.
 *
 * Falls back gracefully to [AnatomicalBodyCanvas] inside Compose `@Preview` or
 * platforms where WebGL WebView embedding is not active.
 */
@Composable
expect fun Body3DViewer(
    state: BodyState,
    isDark: Boolean,
    accentHex: String,
    modifier: Modifier = Modifier
)

internal fun buildBody3DStateJson(
    state: BodyState,
    isDark: Boolean,
    accentHex: String
): String {
    val modeIdx = when (state.visualMode) {
        BodyVisualMode.SCULPT -> 0
        BodyVisualMode.MUSCLE -> 1
        BodyVisualMode.SCAN -> 2
    }
    val zone = state.activeMeasurementZone?.id ?: ""
    fun f(v: Float): String {
        val scaled = (v * 1000f).roundToInt() / 1000f
        return scaled.toString()
    }
    val isTr = LocalizationManager.currentLanguage == AppLanguage.TR
    fun zoneLabel(z: BodyMeasurementZone): String = if (isTr) z.labelTr else z.labelEn
    fun cm1(v: Float): String {
        val tenths = (v * 10f).roundToInt()
        return "${tenths / 10}.${kotlin.math.abs(tenths % 10)}"
    }
    return buildString {
        append("{")
        append("\"dark\":").append(isDark).append(",")
        append("\"mode\":").append(modeIdx).append(",")
        append("\"accent\":\"").append(accentHex).append("\",")
        append("\"water\":").append(f(state.waterProgress)).append(",")
        append("\"activeZone\":\"").append(zone).append("\",")
        append("\"zones\":{")
        append("\"CHEST\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.CHEST)).append("\",\"cm\":").append(cm1(state.chestCm)).append("},")
        append("\"WAIST\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.WAIST)).append("\",\"cm\":").append(cm1(state.waistCm)).append("},")
        append("\"HIP\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.HIP)).append("\",\"cm\":").append(cm1(state.hipCm)).append("},")
        append("\"ARM\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.ARM)).append("\",\"cm\":").append(cm1(state.armCm)).append("},")
        append("\"THIGH\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.THIGH)).append("\",\"cm\":").append(cm1(state.thighCm)).append("},")
        append("\"CALF\":{\"label\":\"").append(zoneLabel(BodyMeasurementZone.CALF)).append("\",\"cm\":").append(cm1(state.calfCm)).append("}")
        append("},")
        append("\"female\":").append(f(state.femaleMorph)).append(",")
        append("\"fat\":").append(f(state.fatMorph)).append(",")
        append("\"muscle\":").append(f(state.muscleMorph)).append(",")
        append("\"height\":").append(f(state.heightMorph)).append(",")
        append("\"chest\":").append(f(state.chestMorph)).append(",")
        append("\"waist\":").append(f(state.waistMorph)).append(",")
        append("\"hip\":").append(f(state.hipMorph)).append(",")
        append("\"arm\":").append(f(state.armMorph)).append(",")
        append("\"thigh\":").append(f(state.thighMorph)).append(",")
        append("\"calf\":").append(f(state.calfMorph)).append(",")
        append("\"belly\":").append(f(state.bellyMorph)).append(",")
        append("\"torsoDepth\":").append(f(state.torsoDepthMorph)).append(",")
        append("\"torsoWide\":").append(f(state.torsoWideMorph)).append(",")
        append("\"scaleX\":").append(f(state.scaleX3D)).append(",")
        append("\"scaleY\":").append(f(state.scaleY3D)).append(",")
        append("\"scaleZ\":").append(f(state.scaleZ3D))
        append("}")
    }
}
