package com.yusufteker.healthtrack.feature.challenge.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.utils.rememberCameraPhotoLauncher
import kotlinx.coroutines.Dispatchers
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ChallengeScreenRoot(
    pendingFriendIdToChallenge: Int? = null,
    onConsumePendingFriendId: () -> Unit = {},
    pendingChallengeIdToOpen: String? = null,
    onConsumePendingChallengeId: () -> Unit = {},
    onOpenGuestAuth: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ChallengeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val cameraLauncher = rememberCameraPhotoLauncher()

    LaunchedEffect(pendingFriendIdToChallenge) {
        if (pendingFriendIdToChallenge != null && !state.isGuest) {
            viewModel.openCreateWithFriend(pendingFriendIdToChallenge)
            onConsumePendingFriendId()
        }
    }

    LaunchedEffect(pendingChallengeIdToOpen) {
        if (!pendingChallengeIdToOpen.isNullOrBlank() && !state.isGuest) {
            viewModel.openDetailById(pendingChallengeIdToOpen)
            onConsumePendingChallengeId()
        }
    }

    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            onShowToast(it)
            viewModel.onIntent(ChallengeIntent.OnDismissInfoMessage)
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            onShowToast(it)
            viewModel.onIntent(ChallengeIntent.OnDismissErrorMessage)
        }
    }

    ChallengeScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenGuestAuth = onOpenGuestAuth,
        onRequestCameraProof = { challengeId, date ->
            if (!cameraLauncher.isCameraAvailable) {
                onShowToast(
                    trEn(
                        "Bu cihazda kamera kullanılamıyor.",
                        "Camera is not available on this device."
                    )
                )
            } else {
                cameraLauncher.launchCameraProof(
                    maxDimensionPx = 640,
                    jpegQuality = 62
                ) { captured ->
                    val base64 = captured.base64
                    if (!base64.isNullOrBlank()) {
                        viewModel.onIntent(
                            ChallengeIntent.OnUploadChallengePhoto(
                                challengeId = challengeId,
                                date = date,
                                imageBase64 = base64
                            )
                        )
                    } else {
                        onShowToast(
                            trEn(
                                "Fotoğraf işlenemedi, lütfen tekrar dene.",
                                "Could not process photo, please try again."
                            )
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}
