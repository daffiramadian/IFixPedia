package com.ifixpedia.app.feature.client.estimate.data.repository

import android.util.Base64
import com.ifixpedia.app.BuildConfig
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.data.local.CachedEstimationEntity
import com.ifixpedia.app.domain.model.CostEstimationDto
import com.ifixpedia.app.domain.model.CostEstimationInsertDto
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.domain.model.ProfileDto
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.feature.client.estimate.domain.repository.EstimateRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import java.util.UUID
import javax.inject.Inject

class EstimateRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient,
    private val appLocalDao: AppLocalDao
) : EstimateRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient by lazy {
        HttpClient(CIO) {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000L
                connectTimeoutMillis = 15_000L
                socketTimeoutMillis = 30_000L
            }
        }
    }

    private val groqVisionModels = listOf(
        "meta-llama/llama-4-scout-17b-16e-instruct",
        "meta-llama/llama-4-maverick-17b-128e-instruct"
    )

    private val groqTextModels = listOf(
        "openai/gpt-oss-120b",
        "openai/gpt-oss-20b",
        "meta-llama/llama-4-scout-17b-16e-instruct",
        "meta-llama/llama-4-maverick-17b-128e-instruct"
    )

    private val geminiFallbackModels = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-3-flash-preview",
        "gemini-flash-latest"
    )

    override suspend fun generateAndSaveEstimate(
        category: String,
        brand: String,
        model: String,
        description: String,
        urgency: String,
        contactName: String,
        contactPhone: String,
        photoBytesList: List<ByteArray>
    ): Result<Estimation> = runCatching {
        val groqKey = BuildConfig.GROQ_API_KEY
        val geminiKey = BuildConfig.GEMINI_API_KEY
        check(groqKey.isNotBlank() || geminiKey.isNotBlank()) {
            "GROQ_API_KEY dan GEMINI_API_KEY belum diisi di local.properties."
        }

        val normalizedCategory = if (category == DeviceCategory.HP) DeviceCategory.HP else DeviceCategory.LAPTOP
        val aiOutput = withContext(Dispatchers.IO) {
            requestAiEstimateWithFallback(
                groqApiKey = groqKey,
                geminiApiKey = geminiKey,
                category = normalizedCategory,
                brand = brand,
                model = model,
                description = description,
                urgency = urgency,
                photoBytesList = photoBytesList
            )
        }

        val minPrice = aiOutput.estimatedMin.coerceAtLeast(25_000L)
        val maxPrice = aiOutput.estimatedMax.coerceAtLeast(minPrice)

        val cleanBrand = brand.trim()
        val cleanModel = model.trim()
        val rawDeviceLabel = when {
            cleanModel.isBlank() -> cleanBrand
            cleanBrand.isBlank() || cleanModel.startsWith(cleanBrand, ignoreCase = true) -> cleanModel
            else -> "$cleanBrand $cleanModel"
        }
        val deviceLabelText = collapseDuplicateLeadingBrand(rawDeviceLabel)
        val formattedDescription = buildString {
            append("[$deviceLabelText")
            append(" | Urgensi: $urgency] ")
            append(description.trim())
        }

        var savedId = ""
        var resolvedClientId = ""

        val currentUser = supabase.auth.currentUserOrNull()
        if (currentUser != null && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()) {
            resolvedClientId = currentUser.id
            // Perbarui nama & nomor telepon di profiles agar tersimpan
            runCatching {
                val existing = supabase.from("profiles")
                    .select { filter { eq("id", currentUser.id) } }
                    .decodeSingleOrNull<ProfileDto>()
                supabase.from("profiles").upsert(
                    ProfileDto(
                        id = currentUser.id,
                        fullName = contactName.trim().ifBlank { existing?.fullName ?: "Klien" },
                        email = existing?.email ?: currentUser.email.orEmpty(),
                        phone = contactPhone.trim().ifBlank { existing?.phone },
                        role = existing?.role ?: Role.CLIENT
                    )
                )
            }

            // Simpan estimasi ke tabel cost_estimations
            val inserted = runCatching {
                supabase.from("cost_estimations")
                    .insert(
                        CostEstimationInsertDto(
                            clientId = currentUser.id,
                            category = normalizedCategory,
                            description = formattedDescription,
                            estimatedMin = minPrice,
                            estimatedMax = maxPrice
                        )
                    ) {
                        select()
                    }
                    .decodeSingleOrNull<CostEstimationDto>()
            }.getOrNull()

            if (inserted != null) {
                savedId = inserted.id
            }
        }

        val estimation = Estimation(
            id = savedId.ifBlank { UUID.randomUUID().toString() },
            clientId = resolvedClientId,
            category = normalizedCategory,
            description = description.trim(),
            estimatedMin = minPrice,
            estimatedMax = maxPrice,
            brand = brand.trim(),
            model = model.trim(),
            urgency = urgency,
            problemHeadline = aiOutput.problemHeadline.ifBlank { description.trim() },
            aiSummary = aiOutput.aiSummary,
            costFactors = aiOutput.costFactors,
            contactName = contactName.trim(),
            contactPhone = contactPhone.trim()
        )

        runCatching {
            appLocalDao.insertCachedEstimation(
                estimation.toEntity(createdAtEpochMs = System.currentTimeMillis())
            )
        }

        estimation
    }

    override suspend fun getMyEstimations(): Result<List<Estimation>> = runCatching {
        val uid = supabase.auth.currentUserOrNull()?.id.orEmpty()
        val localCached = runCatching {
            appLocalDao.getCachedEstimations(uid)
        }.getOrDefault(emptyList())
        val cachedById = localCached.associateBy { it.id }

        if (BuildConfig.SUPABASE_ANON_KEY.isBlank() || uid.isBlank()) {
            return@runCatching localCached.map { it.toDomain() }
        }

        val remoteResult = runCatching {
            val rows = supabase.from("cost_estimations")
                .select {
                    filter { eq("client_id", uid) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<CostEstimationDto>()

            val bracketRegex = Regex(
                """^\[(.*?)\s*\|\s*Urgensi:\s*(.*?)\]\s*(.*)$""",
                RegexOption.DOT_MATCHES_ALL
            )
            val nowMs = System.currentTimeMillis()
            val mapped = rows.mapIndexed { index, dto ->
                val match = bracketRegex.find(dto.description.trim())
                val rawDevice = match?.groupValues?.getOrNull(1)?.trim().orEmpty()
                val parsedUrgency = match?.groupValues?.getOrNull(2)?.trim().orEmpty()
                    .ifBlank { "Cukup mendesak" }
                val cleanDesc = match?.groupValues?.getOrNull(3)?.trim()
                    ?.ifBlank { dto.description }
                    ?: dto.description
                val cleanDevice = collapseDuplicateLeadingBrand(rawDevice)
                val cachedDetail = cachedById[dto.id]
                Estimation(
                    id = dto.id,
                    clientId = dto.clientId,
                    category = dto.category,
                    description = cleanDesc,
                    estimatedMin = dto.estimatedMin,
                    estimatedMax = dto.estimatedMax,
                    brand = cleanDevice.ifBlank { cachedDetail?.brand.orEmpty() },
                    model = cachedDetail?.model.orEmpty(),
                    urgency = parsedUrgency,
                    problemHeadline = cachedDetail?.problemHeadline?.ifBlank { cleanDesc } ?: cleanDesc,
                    aiSummary = cachedDetail?.aiSummary.orEmpty(),
                    costFactors = cachedDetail?.costFactorsJoined
                        ?.split("\n")
                        ?.filter { it.isNotBlank() }
                        ?: emptyList()
                )
            }

            runCatching {
                appLocalDao.insertCachedEstimations(
                    mapped.mapIndexed { index, item ->
                        val existingEpoch = cachedById[item.id]?.createdAtEpochMs
                        item.toEntity(createdAtEpochMs = existingEpoch ?: (nowMs - index * 1000L))
                    }
                )
            }
            mapped
        }

        remoteResult.getOrElse {
            localCached.map { it.toDomain() }
        }
    }

    private fun Estimation.toEntity(createdAtEpochMs: Long): CachedEstimationEntity =
        CachedEstimationEntity(
            id = id.ifBlank { UUID.randomUUID().toString() },
            clientId = clientId,
            category = category,
            brand = brand,
            model = model,
            urgency = urgency,
            description = description,
            problemHeadline = problemHeadline,
            aiSummary = aiSummary,
            costFactorsJoined = costFactors.joinToString("\n"),
            estimatedMin = estimatedMin,
            estimatedMax = estimatedMax,
            createdAtEpochMs = createdAtEpochMs
        )

    private fun CachedEstimationEntity.toDomain(): Estimation =
        Estimation(
            id = id,
            clientId = clientId,
            category = category,
            description = description,
            estimatedMin = estimatedMin,
            estimatedMax = estimatedMax,
            brand = brand,
            model = model,
            urgency = urgency,
            problemHeadline = problemHeadline.ifBlank { description },
            aiSummary = aiSummary,
            costFactors = costFactorsJoined.split("\n").filter { it.isNotBlank() }
        )

    private fun collapseDuplicateLeadingBrand(text: String): String {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size >= 2 && words[0].equals(words[1], ignoreCase = true)) {
            return words.drop(1).joinToString(" ")
        }
        return words.joinToString(" ")
    }

    private suspend fun requestAiEstimateWithFallback(
        groqApiKey: String,
        geminiApiKey: String,
        category: String,
        brand: String,
        model: String,
        description: String,
        urgency: String,
        photoBytesList: List<ByteArray>
    ): GeminiEstimatePayload {
        val promptText = buildEstimatePrompt(
            category = category,
            brand = brand,
            model = model,
            description = description,
            urgency = urgency,
            photoCount = photoBytesList.size
        )

        var lastError = "Gagal menghubungi layanan AI."

        if (groqApiKey.isNotBlank()) {
            val groqResult = runCatching {
                requestGroqEstimate(
                    apiKey = groqApiKey,
                    promptText = promptText,
                    photoBytesList = photoBytesList
                )
            }
            groqResult.getOrNull()?.let { return it }
            lastError = groqResult.exceptionOrNull()?.message ?: lastError
        }

        if (geminiApiKey.isNotBlank()) {
            val geminiResult = runCatching {
                requestGeminiEstimate(
                    apiKey = geminiApiKey,
                    promptText = promptText,
                    photoBytesList = photoBytesList
                )
            }
            geminiResult.getOrNull()?.let { return it }
            lastError = "$lastError | Fallback Gemini: ${geminiResult.exceptionOrNull()?.message}"
        }

        error(lastError)
    }

    private fun buildEstimatePrompt(
        category: String,
        brand: String,
        model: String,
        description: String,
        urgency: String,
        photoCount: Int
    ): String {
        val deviceLabel = if (category == DeviceCategory.HP) "HP / Smartphone" else "Laptop"
        return buildString {
            appendLine("Kamu adalah teknisi servis laptop dan HP berpengalaman di Indonesia.")
            appendLine("Berikan estimasi awal biaya servis yang realistis dalam Rupiah (IDR) berdasarkan keluhan klien berikut:")
            appendLine("- Kategori Perangkat: $deviceLabel")
            appendLine("- Merek: ${brand.ifBlank { "Tidak disebutkan" }}")
            appendLine("- Model: ${model.ifBlank { "Tidak disebutkan" }}")
            appendLine("- Tingkat Urgensi: $urgency")
            appendLine("- Deskripsi Kerusakan: $description")
            if (photoCount > 0) {
                appendLine("- Klien melampirkan $photoCount foto kondisi perangkat (lihat gambar terlampir).")
            }
            appendLine()
            appendLine("Aturan output JSON (hanya keluarkan objek JSON valid):")
            appendLine("1. problem_headline: 1 kalimat ringkas bahasa Indonesia (maks 12 kata) merangkum gejala utama.")
            appendLine("2. estimated_min: angka bulat estimasi biaya minimal dalam Rupiah (kelipatan 10000, tanpa titik/Rp).")
            appendLine("3. estimated_max: angka bulat estimasi biaya maksimal dalam Rupiah (lebih besar dari estimated_min).")
            appendLine("4. ai_summary: 2-3 kalimat bahasa Indonesia menjelaskan perkiraan penyebab dan cakupan referensi biaya servis.")
            appendLine("5. cost_factors: array berisi 3 poin singkat faktor utama yang memengaruhi biaya akhir.")
        }
    }

    private suspend fun requestGroqEstimate(
        apiKey: String,
        promptText: String,
        photoBytesList: List<ByteArray>
    ): GeminiEstimatePayload {
        val modelAttempts = if (photoBytesList.isNotEmpty()) {
            groqVisionModels.map { it to true } + groqTextModels.take(2).map { it to false }
        } else {
            groqTextModels.map { it to false }
        }

        var lastError = "Gagal menghubungi Groq AI."
        for ((modelName, includeImages) in modelAttempts) {
            val payload = buildJsonObject {
                put("model", modelName)
                put("temperature", 0.3)
                put("messages", buildJsonArray {
                    addJsonObject {
                        put("role", "system")
                        put(
                            "content",
                            "Kamu adalah asisten estimasi biaya servis perangkat elektronik di Indonesia. Keluarkan HANYA objek JSON valid sesuai format yang diminta tanpa teks pengantar atau penutup."
                        )
                    }
                    addJsonObject {
                        put("role", "user")
                        if (includeImages && photoBytesList.isNotEmpty()) {
                            put("content", buildJsonArray {
                                addJsonObject {
                                    put("type", "text")
                                    put("text", promptText)
                                }
                                photoBytesList.take(2).forEach { bytes ->
                                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                    addJsonObject {
                                        put("type", "image_url")
                                        putJsonObject("image_url") {
                                            put("url", "data:image/jpeg;base64,$base64")
                                        }
                                    }
                                }
                            })
                        } else {
                            put("content", promptText)
                        }
                    }
                })
            }.toString()

            val response = runCatching {
                httpClient.post("https://api.groq.com/openai/v1/chat/completions") {
                    header(HttpHeaders.Authorization, "Bearer $apiKey")
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
            }.getOrElse { ex ->
                lastError = "Koneksi ke Groq gagal: ${ex.message}"
                continue
            }

            val rawBody = response.bodyAsText()
            if (!response.status.isSuccess()) {
                lastError = "Groq ($modelName) merespons ${response.status.value}: $rawBody"
                continue
            }

            val parsed = runCatching {
                val root = json.parseToJsonElement(rawBody).jsonObject
                val content = root["choices"]
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("message")
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonPrimitive
                    ?.contentOrNull
                content?.let { decodeEstimateJson(it) }
            }.getOrElse { ex ->
                lastError = "Format JSON Groq ($modelName) tidak valid: ${ex.message}"
                null
            }

            if (parsed != null) return parsed
        }

        error(lastError)
    }

    private suspend fun requestGeminiEstimate(
        apiKey: String,
        promptText: String,
        photoBytesList: List<ByteArray>
    ): GeminiEstimatePayload {
        val partsJson = buildJsonArray {
            addJsonObject {
                put("text", promptText)
            }
            photoBytesList.take(2).forEach { bytes ->
                addJsonObject {
                    putJsonObject("inlineData") {
                        put("mimeType", "image/jpeg")
                        put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))
                    }
                }
            }
        }

        val requestPayload = buildJsonObject {
            put("contents", buildJsonArray {
                addJsonObject {
                    put("parts", partsJson)
                }
            })
            putJsonObject("generationConfig") {
                put("temperature", 0.3)
                put("responseMimeType", "application/json")
                putJsonObject("responseSchema") {
                    put("type", "OBJECT")
                    putJsonObject("properties") {
                        putJsonObject("problem_headline") { put("type", "STRING") }
                        putJsonObject("estimated_min") { put("type", "INTEGER") }
                        putJsonObject("estimated_max") { put("type", "INTEGER") }
                        putJsonObject("ai_summary") { put("type", "STRING") }
                        putJsonObject("cost_factors") {
                            put("type", "ARRAY")
                            putJsonObject("items") { put("type", "STRING") }
                        }
                    }
                    putJsonArray("required") {
                        add("problem_headline")
                        add("estimated_min")
                        add("estimated_max")
                        add("ai_summary")
                        add("cost_factors")
                    }
                }
            }
        }.toString()

        var lastError = "Gagal menghubungi layanan Gemini AI."
        for (modelName in geminiFallbackModels) {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val response = runCatching {
                httpClient.post(url) {
                    contentType(ContentType.Application.Json)
                    setBody(requestPayload)
                }
            }.getOrElse { ex ->
                lastError = "Koneksi ke Gemini gagal: ${ex.message}"
                continue
            }

            val rawBody = response.bodyAsText()
            if (!response.status.isSuccess()) {
                lastError = "Gemini ($modelName) merespons ${response.status.value}: $rawBody"
                continue
            }

            val parsed = runCatching {
                val parsedRoot = json.parseToJsonElement(rawBody).jsonObject
                val candidateText = parsedRoot["candidates"]
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonObject
                    ?.get("parts")
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("text")
                    ?.jsonPrimitive
                    ?.contentOrNull
                candidateText?.let { decodeEstimateJson(it) }
            }.getOrElse { ex ->
                lastError = "Format JSON Gemini ($modelName) tidak valid: ${ex.message}"
                null
            }

            if (parsed != null) return parsed
        }

        error(lastError)
    }

    private fun decodeEstimateJson(rawText: String): GeminiEstimatePayload {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        val jsonSlice = if (start in 0..end) cleaned.substring(start, end + 1) else cleaned
        return json.decodeFromString<GeminiEstimatePayload>(jsonSlice)
    }

    @Serializable
    private data class GeminiEstimatePayload(
        @SerialName("problem_headline") val problemHeadline: String = "",
        @SerialName("estimated_min") val estimatedMin: Long = 200_000L,
        @SerialName("estimated_max") val estimatedMax: Long = 600_000L,
        @SerialName("ai_summary") val aiSummary: String = "",
        @SerialName("cost_factors") val costFactors: List<String> = emptyList()
    )
}
