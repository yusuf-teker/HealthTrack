package com.yusufteker.healthtrack.core.network

import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.*
import io.github.aakira.napier.Napier
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt

@Serializable
data class FoodAiRequestDto(
    val text: String,
    val date: String,
    val imageBase64: String? = null,
    val imageMimeType: String? = "image/jpeg",
    val mode: String? = null
)

@Serializable
data class WorkoutAiRequestDto(
    val text: String,
    val userWeightKg: Double? = null,
    val date: String
)

@Serializable
data class FoodAiResultDto(
    val summary: String,
    val totalCalories: Int,
    val items: List<FoodItem>,
    val disclaimer: String = trEn(
        "Besin değerleri tahmini yaklaşık değerlerdir.",
        "Nutritional values are estimated approximations."
    ),
    val healthScore: Int? = null
)

fun FoodAiResultDto.evaluateMealHealth(): MealHealthEvaluation = MealHealthEvaluator.evaluate(
    items = items,
    totalCalories = totalCalories,
    summary = summary,
    explicitScore = healthScore
)

@Serializable
data class WorkoutAiResultDto(
    val title: String? = null,
    val summary: String,
    val caloriesBurned: Int,
    val durationMinutes: Int,
    val disclaimer: String = trEn(
        "Yakılan kalori tahmini olarak hesaplanmıştır.",
        "Calories burned are calculated as an estimate."
    )
)

@Serializable
data class HealthAiQuotaDto(
    val isPremium: Boolean = false,
    val dailyRemaining: Int = 3,
    val dailyLimit: Int = 3
)

@Serializable
data class HealthAiErrorDto(
    val error: String = "",
    val code: String = "",
    val quota: HealthAiQuotaDto? = null
)

class AiQuotaExceededException(
    override val message: String,
    val quota: HealthAiQuotaDto? = null
) : RuntimeException(message)

@Serializable
data class FoodSyncPayload(
    val id: String,
    val date: String,
    val rawText: String,
    val summary: String? = null,
    val totalCalories: Int = 0,
    val itemsJson: String = "[]",
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class NutritionGoalSyncPayload(
    val id: String,
    val calories: Int = 2000,
    val proteinG: Double = 80.0,
    val carbsG: Double = 250.0,
    val fatG: Double = 65.0,
    val fiberG: Double = 30.0,
    val vitaminCMg: Double = 90.0,
    val vitaminDUg: Double = 15.0,
    val vitaminB12Ug: Double = 2.4,
    val ironMg: Double = 14.0,
    val calciumMg: Double = 1000.0,
    val magnesiumMg: Double = 350.0,
    val fitnessGoal: String? = null,
    val heightCm: Double? = null,
    val age: Int? = null,
    val gender: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WorkoutSyncPayload(
    val id: String,
    val date: String,
    val rawText: String,
    val caloriesBurned: Int = 0,
    val durationMinutes: Int = 0,
    val targetCalories: Int = 300,
    val targetDurationMinutes: Int = 45,
    val aiAnalysis: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WeightSyncPayload(
    val id: String,
    val date: String,
    val weightKg: Double,
    val targetWeightKg: Double? = null,
    val bodyFatPercent: Double? = null,
    val muscleMassKg: Double? = null,
    val musclePercent: Double? = null,
    val note: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WaterSyncPayload(
    val date: String,
    val amountMl: Int,
    val targetMl: Int = 2500,
    val updatedAt: Long = 0L
)

@Serializable
data class PushRequestPayload(
    val foods: List<FoodSyncPayload> = emptyList(),
    val nutritionGoals: NutritionGoalSyncPayload? = null,
    val workouts: List<WorkoutSyncPayload> = emptyList(),
    val weights: List<WeightSyncPayload> = emptyList(),
    val waters: List<WaterSyncPayload> = emptyList()
)

@Serializable
data class RegisterFcmTokenPayload(
    val token: String,
    val platform: String
)

@Serializable
data class UnregisterFcmTokenPayload(
    val token: String
)

@Serializable
data class PushResponsePayload(
    val syncedFoodIds: List<String> = emptyList(),
    val syncedNutritionGoalId: String? = null,
    val syncedWorkoutIds: List<String> = emptyList(),
    val syncedWeightIds: List<String> = emptyList(),
    val syncedWaterDates: List<String> = emptyList(),
    val serverTimestamp: Long = 0L
)

@Serializable
data class PullResponsePayload(
    val foods: List<FoodSyncPayload> = emptyList(),
    val nutritionGoals: NutritionGoalSyncPayload? = null,
    val workouts: List<WorkoutSyncPayload> = emptyList(),
    val weights: List<WeightSyncPayload> = emptyList(),
    val waters: List<WaterSyncPayload> = emptyList(),
    val serverTimestamp: Long = 0L
)

object HealthTrackRuntimeConfig {
    var isDebugLoggingEnabled: Boolean = false
}

class HealthApiClient(
    private val tokenStorage: TokenStorage,
    private val baseUrl: String = "https://pulse-7b4z.onrender.com" // Planora Render backend
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val publicHttpClient: HttpClient by lazy {
        HttpClient {
            install(ContentNegotiation) {
                json(this@HealthApiClient.json)
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 15_000
            }
        }
    }

    val httpClient: HttpClient by lazy {
        HttpClient {
            install(ContentNegotiation) {
                json(this@HealthApiClient.json)
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 45_000
                connectTimeoutMillis = 20_000
                socketTimeoutMillis = 45_000
            }
            defaultRequest {
                url(baseUrl)
            }
            if (HealthTrackRuntimeConfig.isDebugLoggingEnabled) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            Napier.d(message = message, tag = "HTTP_LOG")
                        }
                    }
                    level = LogLevel.INFO
                    sanitizeHeader { header ->
                        header.equals(HttpHeaders.Authorization, ignoreCase = true) ||
                        header.equals(HttpHeaders.Cookie, ignoreCase = true) ||
                        header.equals("X-Gemini-Api-Key", ignoreCase = true)
                    }
                }
            }
            install(Auth) {
                bearer {
                    sendWithoutRequest { request ->
                        val path = request.url.encodedPath
                        !path.contains("auth/login") && !path.contains("auth/register") && !path.contains("auth/send-register-code") && !path.contains("auth/refresh")
                    }

                    loadTokens {
                        val accessToken = tokenStorage.getAccessToken()
                        val refreshToken = tokenStorage.getRefreshToken()
                        if (!accessToken.isNullOrBlank()) {
                            BearerTokens(accessToken, refreshToken ?: "")
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        val refreshToken = tokenStorage.getRefreshToken() ?: return@refreshTokens null
                        try {
                            val response = client.post("/auth/refresh") {
                                markAsRefreshTokenRequest()
                                contentType(ContentType.Application.Json)
                                setBody(RefreshTokenRequest(refreshToken))
                            }
                            if (response.status.isSuccess()) {
                                val authResponse = response.body<AuthResponse>()
                                tokenStorage.saveTokens(authResponse.accessToken, authResponse.refreshToken)
                                BearerTokens(authResponse.accessToken, authResponse.refreshToken)
                            } else {
                                if (response.status == HttpStatusCode.Unauthorized || response.status == HttpStatusCode.Forbidden) {
                                    Napier.w("Refresh token geçersiz (${response.status.value}), oturum kapatılıyor.", tag = "AUTH_LOG")
                                    tokenStorage.clearSession()
                                }
                                null
                            }
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            null
                        }
                    }
                }
            }
        }.also { client ->
            client.requestPipeline.intercept(HttpRequestPipeline.State) {
                val langCode = LocalizationManager.currentLanguage.code
                context.headers.remove(HttpHeaders.AcceptLanguage)
                context.headers.append(HttpHeaders.AcceptLanguage, langCode)
                context.headers.remove("X-App-Source")
                context.headers.append("X-App-Source", "healthtrack")
                val path = context.url.buildString()
                val isAuthEndpoint = path.contains("auth/login") || path.contains("auth/register") || path.contains("auth/send-register-code") || path.contains("auth/refresh")
                if (!isAuthEndpoint) {
                    val token = tokenStorage.getAccessToken()
                    if (!token.isNullOrBlank()) {
                        context.headers.remove(HttpHeaders.Authorization)
                        context.headers.append(HttpHeaders.Authorization, "Bearer $token")
                    }
                }
                if (path.contains("/health/ai/")) {
                    val customGeminiKey = tokenStorage.getCustomGeminiApiKey()
                    if (!customGeminiKey.isNullOrBlank()) {
                        context.headers.remove("X-Gemini-Api-Key")
                        context.headers.append("X-Gemini-Api-Key", customGeminiKey)
                    }
                }
            }
        }
    }

    suspend fun login(req: LoginRequest): Result<AuthResponse> = safeApiCall {
        val response = httpClient.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (response.status.isSuccess()) {
            response.body<AuthResponse>()
        } else {
            throw response.toHttpApiException("Giriş başarısız", "Sign in failed", json)
        }
    }

    suspend fun sendRegisterCode(req: SendRegisterCodeRequest): Result<Unit> = safeApiCall {
        val response = httpClient.post("/auth/send-register-code") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Doğrulama kodu gönderilemedi", "Could not send verification code", json)
        }
    }

    suspend fun register(req: RegisterRequest): Result<AuthResponse> = safeApiCall {
        val response = httpClient.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (response.status.isSuccess()) {
            response.body<AuthResponse>()
        } else {
            throw response.toHttpApiException("Kayıt başarısız", "Registration failed", json)
        }
    }

    suspend fun getAiQuota(): Result<HealthAiQuotaDto> = safeApiCall {
        val response = httpClient.get("/health/ai/quota")
        if (response.status.isSuccess()) {
            response.body<HealthAiQuotaDto>()
        } else {
            throw response.toHttpApiException("Kota bilgisi alınamadı", "Could not fetch quota info", json)
        }
    }

    suspend fun lookupProductByBarcode(barcode: String): Result<FoodAiResultDto> = safeApiCall {
        val cleanCode = barcode.filter(Char::isDigit)
        if (cleanCode.length < 8) {
            throw IllegalArgumentException(
                trEn("Geçersiz barkod formatı.", "Invalid barcode format.")
            )
        }

        val url =
            "https://world.openfoodfacts.org/api/v2/product/$cleanCode.json?fields=product_name,product_name_tr,brands,serving_size,serving_quantity,nutriments"
        val response = publicHttpClient.get(url) {
            header(HttpHeaders.UserAgent, "HealthTrack/1.0 (https://healthtrack.app)")
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                trEn(
                    "Bu barkod ($cleanCode) ürün veritabanında bulunamadı. Besin etiketinin fotoğrafını çekerek AI ile ekleyebilirsin.",
                    "Barcode ($cleanCode) was not found in the product database. Snap the nutrition label to add it with AI."
                )
            )
        }

        val root = json.parseToJsonElement(response.bodyAsText()).jsonObject
        val status = (root["status"] as? JsonPrimitive)?.intOrNull ?: 0
        val product = root["product"] as? JsonObject
        if (status != 1 || product == null) {
            throw IllegalStateException(
                trEn(
                    "Bu barkod ($cleanCode) ürün veritabanında bulunamadı. Besin etiketinin fotoğrafını çekerek AI ile ekleyebilirsin.",
                    "Barcode ($cleanCode) was not found in the product database. Snap the nutrition label to add it with AI."
                )
            )
        }

        fun JsonObject.str(key: String): String? =
            (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim()?.takeIf { it.isNotBlank() }

        fun JsonObject.num(key: String): Double? =
            (this[key] as? JsonPrimitive)?.doubleOrNull

        val rawName = product.str("product_name_tr")
            ?: product.str("product_name")
            ?: trEn("Paketli Ürün ($cleanCode)", "Packaged Product ($cleanCode)")
        val primaryBrand = product.str("brands")
            ?.split(",")
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        val displayName = if (primaryBrand != null && !rawName.contains(primaryBrand, ignoreCase = true)) {
            "$primaryBrand $rawName"
        } else {
            rawName
        }

        val nutriments = product["nutriments"] as? JsonObject
        val servingSize = product.str("serving_size")
        val kcalServing = nutriments?.num("energy-kcal_serving")
            ?: nutriments?.num("energy-kj_serving")?.div(4.184)
        val kcal100g = nutriments?.num("energy-kcal_100g")
            ?: nutriments?.num("energy-kj_100g")?.div(4.184)

        val useServing = kcalServing != null && kcalServing > 0.0 && servingSize != null
        val suffix = if (useServing) "_serving" else "_100g"
        val calories = ((if (useServing) kcalServing else kcal100g) ?: 0.0).roundToInt().coerceAtLeast(0)
        val protein = ((nutriments?.num("proteins$suffix") ?: 0.0) * 10.0).roundToInt() / 10.0
        val carbs = ((nutriments?.num("carbohydrates$suffix") ?: 0.0) * 10.0).roundToInt() / 10.0
        val fat = ((nutriments?.num("fat$suffix") ?: 0.0) * 10.0).roundToInt() / 10.0
        val fiber = ((nutriments?.num("fiber$suffix") ?: 0.0) * 10.0).roundToInt() / 10.0

        if (calories == 0 && protein == 0.0 && carbs == 0.0 && fat == 0.0) {
            throw IllegalStateException(
                trEn(
                    "$displayName bulundu ancak besin değerleri eksik. Besin etiketinin fotoğrafını çekerek AI ile ekleyebilirsin.",
                    "$displayName was found, but its nutrition values are missing. Snap the nutrition label to add it with AI."
                )
            )
        }

        val portion = if (useServing && servingSize != null) servingSize else "100g"
        val item = FoodItem(
            id = "barcode_$cleanCode",
            name = displayName,
            formattedPortion = portion,
            calories = calories,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
            fiberG = fiber,
            iconKey = "meal"
        )

        FoodAiResultDto(
            summary = trEn("Barkod ile bulundu ($cleanCode)", "Found via barcode ($cleanCode)"),
            totalCalories = calories,
            items = listOf(item),
            disclaimer = trEn(
                "OpenFoodFacts ürün veritabanından alındı (AI kotası kullanılmadı).",
                "Loaded from OpenFoodFacts database (no AI quota used)."
            )
        )
    }

    suspend fun analyzeFood(
        text: String,
        date: String,
        imageBase64: String? = null,
        imageMimeType: String? = "image/jpeg",
        mode: String? = null
    ): Result<FoodAiResultDto> = safeApiCall {
        val response = httpClient.post("/health/ai/food") {
            contentType(ContentType.Application.Json)
            setBody(FoodAiRequestDto(text, date, imageBase64, imageMimeType, mode))
        }
        if (response.status.isSuccess()) {
            response.body<FoodAiResultDto>()
        } else if (response.status == HttpStatusCode.TooManyRequests) {
            val errDto = runCatching { response.body<HealthAiErrorDto>() }.getOrNull()
            throw AiQuotaExceededException(
                message = errDto?.error?.takeIf { it.isNotBlank() }
                    ?: trEn("Günlük ücretsiz AI hakkınız doldu.", "Daily free AI quota exceeded."),
                quota = errDto?.quota
            )
        } else {
            throw response.toHttpApiException("Yemek AI analizi başarısız", "Food AI analysis failed", json)
        }
    }

    suspend fun analyzeWorkout(text: String, userWeightKg: Double?, date: String): Result<WorkoutAiResultDto> = safeApiCall {
        val response = httpClient.post("/health/ai/workout") {
            contentType(ContentType.Application.Json)
            setBody(WorkoutAiRequestDto(text, userWeightKg, date))
        }
        if (response.status.isSuccess()) {
            response.body<WorkoutAiResultDto>()
        } else if (response.status == HttpStatusCode.TooManyRequests) {
            val errDto = runCatching { response.body<HealthAiErrorDto>() }.getOrNull()
            throw AiQuotaExceededException(
                message = errDto?.error?.takeIf { it.isNotBlank() }
                    ?: trEn("Günlük ücretsiz AI hakkınız doldu.", "Daily free AI quota exceeded."),
                quota = errDto?.quota
            )
        } else {
            throw response.toHttpApiException("Spor AI analizi başarısız", "Workout AI analysis failed", json)
        }
    }

    suspend fun pushSync(req: PushRequestPayload): Result<PushResponsePayload> = safeApiCall {
        val response = httpClient.post("/health/sync/push") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (response.status.isSuccess()) {
            response.body<PushResponsePayload>()
        } else {
            throw response.toHttpApiException("Senkronizasyon (push) başarısız", "Sync (push) failed", json)
        }
    }

    suspend fun pullSync(since: Long): Result<PullResponsePayload> = safeApiCall {
        val response = httpClient.get("/health/sync/pull") {
            parameter("since", since)
        }
        if (response.status.isSuccess()) {
            response.body<PullResponsePayload>()
        } else {
            throw response.toHttpApiException("Senkronizasyon (pull) başarısız", "Sync (pull) failed", json)
        }
    }

    suspend fun deleteAccount(): Result<Unit> = safeApiCall {
        val response = httpClient.delete("/users/me")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Hesap silme başarısız", "Account deletion failed", json)
        }
    }

    suspend fun fetchAppVersionConfig(): Result<AppVersionConfigDto> = safeApiCall {
        val response = httpClient.get("/api/app-config") {
            parameter("app", "healthtrack")
        }
        if (response.status.isSuccess()) {
            response.body<AppVersionConfigDto>()
        } else {
            throw response.toHttpApiException("Versiyon bilgisi alınamadı", "Could not fetch version info", json)
        }
    }

    suspend fun fetchSubscriptionPlans(offer: String? = null): Result<List<SubscriptionPlan>> = safeApiCall {
        val response = httpClient.get("/api/subscriptions/plans") {
            parameter("app", "healthtrack")
            if (!offer.isNullOrBlank()) {
                parameter("offer", offer)
            }
        }
        if (response.status.isSuccess()) {
            response.body<List<SubscriptionPlan>>()
        } else {
            throw response.toHttpApiException("Abonelik planları alınamadı", "Could not fetch subscription plans", json)
        }
    }

    suspend fun fetchSubscriptionStatus(): Result<SubscriptionStatusResponse> = safeApiCall {
        val response = httpClient.get("/api/subscriptions/status")
        if (response.status.isSuccess()) {
            response.body<SubscriptionStatusResponse>()
        } else {
            throw response.toHttpApiException("Abonelik durumu alınamadı", "Could not fetch subscription status", json)
        }
    }

    suspend fun verifySubscriptionPurchase(req: VerifyPurchaseRequest): Result<VerifyPurchaseResponse> = safeApiCall {
        val response = httpClient.post("/api/subscriptions/verify") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (response.status.isSuccess() || response.status == HttpStatusCode.ServiceUnavailable) {
            response.body<VerifyPurchaseResponse>()
        } else {
            throw response.toHttpApiException("Satın alma doğrulama hatası", "Purchase verification error", json)
        }
    }

    suspend fun restoreSubscriptionPurchases(req: RestorePurchaseRequest): Result<SubscriptionStatusResponse> = safeApiCall {
        val response = httpClient.post("/api/subscriptions/restore") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (response.status.isSuccess()) {
            response.body<SubscriptionStatusResponse>()
        } else {
            throw response.toHttpApiException("Satın alma geri yükleme hatası", "Purchase restore error", json)
        }
    }

    suspend fun getLeaderboard(
        period: LeaderboardPeriod,
        scope: LeaderboardScope,
        category: LeaderboardCategory,
        dateIso: String
    ): Result<LeaderboardResponseDto> = safeApiCall {
        val response = httpClient.get("/health/leaderboard") {
            parameter("period", period.id)
            parameter("scope", scope.id)
            parameter("category", category.id)
            parameter("date", dateIso)
        }
        if (response.status.isSuccess()) {
            response.body<LeaderboardResponseDto>()
        } else {
            throw response.toHttpApiException("Lider tablosu alınamadı", "Could not fetch leaderboard", json)
        }
    }

    suspend fun searchUsers(query: String): Result<List<FriendUserDto>> = safeApiCall {
        val response = httpClient.get("/users/search") {
            parameter("q", query)
        }
        if (response.status.isSuccess()) {
            response.body<SearchUsersResponseDto>().users
        } else {
            throw response.toHttpApiException("Kullanıcı araması başarısız", "User search failed", json)
        }
    }

    suspend fun toggleFollowUser(userId: Int): Result<Unit> = safeApiCall {
        val response = httpClient.post("/users/$userId/follow")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Takip işlemi başarısız", "Follow action failed", json)
        }
    }

    suspend fun getFollowRequests(): Result<List<FollowRequestItemDto>> = safeApiCall {
        val response = httpClient.get("/users/follow-requests")
        if (response.status.isSuccess()) {
            response.body<List<FollowRequestItemDto>>()
        } else {
            throw response.toHttpApiException("Takip istekleri alınamadı", "Could not fetch follow requests", json)
        }
    }

    suspend fun acceptFollowRequest(requestId: Int): Result<Unit> = safeApiCall {
        val response = httpClient.post("/users/follow-requests/$requestId/accept")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("İstek kabul edilemedi", "Could not accept request", json)
        }
    }

    suspend fun rejectFollowRequest(requestId: Int): Result<Unit> = safeApiCall {
        val response = httpClient.post("/users/follow-requests/$requestId/reject")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("İstek reddedilemedi", "Could not reject request", json)
        }
    }

    suspend fun registerFcmToken(token: String, platform: String): Result<Unit> = safeApiCall {
        val response = httpClient.post("/fcm/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterFcmTokenPayload(token = token, platform = platform))
        }
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Push token kaydedilemedi", "Could not register push token", json)
        }
    }

    suspend fun unregisterFcmToken(token: String): Result<Unit> = safeApiCall {
        val response = httpClient.post("/fcm/unregister") {
            contentType(ContentType.Application.Json)
            setBody(UnregisterFcmTokenPayload(token = token))
        }
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Push token kaldırılamadı", "Could not unregister push token", json)
        }
    }

    suspend fun getMyProfile(): Result<UserProfileDetailDto> = safeApiCall {
        val response = httpClient.get("/users/me/profile")
        if (response.status.isSuccess()) {
            response.body<UserProfileDetailDto>()
        } else {
            throw response.toHttpApiException("Profil bilgisi alınamadı", "Could not fetch profile", json)
        }
    }

    suspend fun uploadProfileImage(imageBytes: ByteArray): Result<String> = safeApiCall {
        val response = httpClient.post("/users/profile-image") {
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append(
                            "image",
                            imageBytes,
                            Headers.build {
                                append(HttpHeaders.ContentType, "image/jpeg")
                                append(HttpHeaders.ContentDisposition, "filename=\"profile.jpg\"")
                            }
                        )
                    }
                )
            )
        }
        if (response.status.isSuccess()) {
            response.body<ProfileImageUploadResponseDto>().profileImageUrl
        } else {
            throw response.toHttpApiException("Profil fotoğrafı yüklenemedi", "Could not upload profile photo", json)
        }
    }

    suspend fun getFollowers(): Result<List<FriendUserDto>> = safeApiCall {
        val response = httpClient.get("/users/followers")
        if (response.status.isSuccess()) {
            response.body<List<FriendUserDto>>()
        } else {
            throw response.toHttpApiException("Takipçiler alınamadı", "Could not fetch followers", json)
        }
    }

    suspend fun getFollowing(): Result<List<FriendUserDto>> = safeApiCall {
        val response = httpClient.get("/users/following")
        if (response.status.isSuccess()) {
            response.body<List<FriendUserDto>>()
        } else {
            throw response.toHttpApiException("Takip edilenler alınamadı", "Could not fetch following", json)
        }
    }

    suspend fun removeFollower(userId: Int): Result<Unit> = safeApiCall {
        val response = httpClient.post("/users/$userId/remove-follower")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Takipçi çıkarılamadı", "Could not remove follower", json)
        }
    }

    suspend fun getMutedWorkoutFriendIds(): Result<List<Int>> = safeApiCall {
        val response = httpClient.get("/health/friends/muted-workouts")
        if (response.status.isSuccess()) {
            response.body<List<Int>>()
        } else {
            throw response.toHttpApiException("Sessize alınan arkadaşlar alınamadı", "Could not fetch muted friends", json)
        }
    }

    suspend fun toggleFriendWorkoutNotifications(targetUserId: Int): Result<Boolean> = safeApiCall {
        val response = httpClient.post("/health/friends/$targetUserId/toggle-workout-notifications")
        if (response.status.isSuccess()) {
            val body = response.body<Map<String, Boolean>>()
            body["isMuted"] ?: false
        } else {
            throw response.toHttpApiException("Spor bildirim tercihi güncellenemedi", "Could not update workout notification preference", json)
        }
    }

    suspend fun getFriendHealthProfile(targetUserId: Int): Result<FriendHealthProfileDto> = safeApiCall {
        val response = httpClient.get("/health/friends/$targetUserId/profile")
        if (response.status.isSuccess()) {
            response.body()
        } else {
            throw response.toHttpApiException(
                "Arkadaş sağlık profili alınamadı",
                "Could not load friend health profile",
                json
            )
        }
    }

    suspend fun getHuaweiStatus(): Result<HuaweiConnectionStatusDto> = safeApiCall {
        val response = httpClient.get("/health/huawei/status")
        if (response.status.isSuccess()) {
            response.body<HuaweiConnectionStatusDto>()
        } else {
            throw response.toHttpApiException("Huawei bağlantı durumu alınamadı", "Could not fetch Huawei status", json)
        }
    }

    suspend fun getHuaweiAuthUrl(): Result<HuaweiAuthUrlResponseDto> = safeApiCall {
        val response = httpClient.get("/health/huawei/auth-url")
        if (response.status.isSuccess()) {
            response.body<HuaweiAuthUrlResponseDto>()
        } else {
            throw response.toHttpApiException("Huawei yetkilendirme linki alınamadı", "Could not get Huawei authorization URL", json)
        }
    }

    suspend fun syncHuaweiHealth(days: Int = 7): Result<HuaweiSyncResponseDto> = safeApiCall {
        val tzId = runCatching { kotlinx.datetime.TimeZone.currentSystemDefault().id }.getOrDefault("Europe/Istanbul")
        val response = httpClient.get("/health/huawei/sync") {
            parameter("days", days.coerceIn(1, 7))
            parameter("tz", tzId)
        }
        if (response.status.isSuccess()) {
            response.body<HuaweiSyncResponseDto>()
        } else {
            throw response.toHttpApiException("Huawei Sağlık verileri eşitlenemedi", "Could not sync Huawei Health data", json)
        }
    }

    suspend fun disconnectHuaweiHealth(): Result<Unit> = safeApiCall {
        val response = httpClient.delete("/health/huawei/disconnect")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException("Huawei bağlantısı kesilemedi", "Could not disconnect Huawei Health", json)
        }
    }

    // --- Social Challenges ---

    suspend fun getChallengesOverview(): Result<ChallengesOverviewResponseDto> = safeApiCall {
        val response = httpClient.get("/health/challenges")
        if (response.status.isSuccess()) {
            response.body<ChallengesOverviewResponseDto>()
        } else {
            throw response.toHttpApiException(
                "Challenge listesi alınamadı",
                "Could not load challenges",
                json
            )
        }
    }

    suspend fun createChallenge(request: CreateChallengeRequestDto): Result<ChallengeDto> = safeApiCall {
        val response = httpClient.post("/health/challenges") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        if (response.status.isSuccess()) {
            response.body<ChallengeDto>()
        } else {
            throw response.toHttpApiException(
                "Challenge oluşturulamadı",
                "Could not create challenge",
                json
            )
        }
    }

    suspend fun getChallengeDetail(challengeId: String): Result<ChallengeDetailDto> = safeApiCall {
        val response = httpClient.get("/health/challenges/$challengeId")
        if (response.status.isSuccess()) {
            response.body<ChallengeDetailDto>()
        } else {
            throw response.toHttpApiException(
                "Challenge detayı alınamadı",
                "Could not load challenge details",
                json
            )
        }
    }

    suspend fun respondToChallenge(challengeId: String, accept: Boolean): Result<ChallengeDto> = safeApiCall {
        val response = httpClient.post("/health/challenges/$challengeId/respond") {
            contentType(ContentType.Application.Json)
            setBody(RespondChallengeRequestDto(accept = accept))
        }
        if (response.status.isSuccess()) {
            response.body<ChallengeDto>()
        } else {
            throw response.toHttpApiException(
                "Challenge yanıtı gönderilemedi",
                "Could not respond to challenge invite",
                json
            )
        }
    }

    suspend fun leaveChallenge(challengeId: String): Result<Unit> = safeApiCall {
        val response = httpClient.post("/health/challenges/$challengeId/leave")
        if (!response.status.isSuccess()) {
            throw response.toHttpApiException(
                "Challenge'dan ayrılınamadı",
                "Could not leave challenge",
                json
            )
        }
    }

    suspend fun nudgeChallenge(challengeId: String): Result<ChallengeNudgeResponseDto> = safeApiCall {
        val response = httpClient.post("/health/challenges/$challengeId/nudge")
        if (response.status.isSuccess()) {
            response.body<ChallengeNudgeResponseDto>()
        } else {
            throw response.toHttpApiException(
                "Hatırlatma gönderilemedi",
                "Could not send challenge nudge",
                json
            )
        }
    }

    suspend fun claimChallengeReward(challengeId: String): Result<ChallengeDto> = safeApiCall {
        val response = httpClient.post("/health/challenges/$challengeId/claim-reward")
        if (response.status.isSuccess()) {
            response.body<ChallengeDto>()
        } else {
            throw response.toHttpApiException(
                "Ödül kutlandı olarak işaretlenemedi",
                "Could not mark challenge reward as celebrated",
                json
            )
        }
    }
}
