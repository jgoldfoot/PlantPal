package com.plantpal.app.data.repository

import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.plantpal.app.data.api.*
import com.plantpal.app.data.local.entity.CarePlan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClaudeRepository(
    private val apiService: ClaudeApiService
) {

    suspend fun identifyPlant(imageData: ByteArray, mimeType: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val base64Image = Base64.encodeToString(imageData, Base64.NO_WRAP)

            val content = listOf(
                mapOf(
                    "type" to "image",
                    "source" to mapOf(
                        "type" to "base64",
                        "media_type" to mimeType,
                        "data" to base64Image
                    )
                ),
                mapOf(
                    "type" to "text",
                    "text" to """Identify this plant and provide ONLY the species name (common name and scientific name if known).
                        |Be concise - just the name, nothing else.
                        |Format: "Common Name (Scientific Name)" or just "Common Name" if scientific name is uncertain.
                    """.trimMargin()
                )
            )

            val request = ClaudeMessageRequest(
                model = "claude-3-5-sonnet-20241022",
                messages = listOf(
                    ClaudeMessage(
                        role = "user",
                        content = content
                    )
                ),
                maxTokens = 200
            )

            // This would need the API key - will be passed from caller
            Result.success("Mock identification - implement with actual API key")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun researchPlantCare(
        apiKey: String,
        species: String
    ): Result<PlantCareResearch> = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = """You are a plant care expert. Provide detailed care information for plants in a structured format.
                |Always respond with a JSON object containing the following fields (use null for unknown values):
                |{
                |  "wateringFrequencyDays": <number of days between waterings, e.g., 7>,
                |  "minSoilMoisturePercent": <minimum soil moisture %, e.g., 20>,
                |  "maxSoilMoisturePercent": <maximum soil moisture %, e.g., 60>,
                |  "sunlightRequirement": <one of: "full_sun", "partial_shade", "low_light">,
                |  "minLightLux": <minimum light in lux, e.g., 1000>,
                |  "minTemperatureCelsius": <min temp in C, e.g., 15.0>,
                |  "maxTemperatureCelsius": <max temp in C, e.g., 27.0>,
                |  "summerWateringAdjustment": <multiplier for summer, e.g., 1.3 for 30% more>,
                |  "winterWateringAdjustment": <multiplier for winter, e.g., 0.6 for 40% less>,
                |  "careNotes": <general care notes as a string>,
                |  "specificTips": <specific tips for this plant as a string>
                |}
            """.trimMargin()

            val userPrompt = """Research care requirements for: $species
                |
                |Provide comprehensive care information including watering schedule, soil moisture preferences,
                |sunlight requirements, temperature ranges, and seasonal adjustments.
                |Respond ONLY with the JSON object, no additional text.
            """.trimMargin()

            val request = ClaudeMessageRequest(
                model = "claude-3-5-sonnet-20241022",
                messages = listOf(
                    ClaudeMessage(role = "user", content = userPrompt)
                ),
                maxTokens = 1500,
                system = systemPrompt
            )

            val response = apiService.sendMessage(apiKey = apiKey, request = request)
            val responseText = response.content.firstOrNull()?.text
                ?: throw Exception("No response from Claude API")

            // Parse JSON response
            val gson = Gson()
            val jsonResponse = gson.fromJson(responseText, JsonObject::class.java)

            val plantCareResearch = PlantCareResearch(
                species = species,
                wateringFrequencyDays = jsonResponse.get("wateringFrequencyDays")?.asInt,
                minSoilMoisturePercent = jsonResponse.get("minSoilMoisturePercent")?.asInt,
                maxSoilMoisturePercent = jsonResponse.get("maxSoilMoisturePercent")?.asInt,
                sunlightRequirement = jsonResponse.get("sunlightRequirement")?.asString,
                minLightLux = jsonResponse.get("minLightLux")?.asInt,
                minTemperatureCelsius = jsonResponse.get("minTemperatureCelsius")?.asFloat,
                maxTemperatureCelsius = jsonResponse.get("maxTemperatureCelsius")?.asFloat,
                summerWateringAdjustment = jsonResponse.get("summerWateringAdjustment")?.asFloat,
                winterWateringAdjustment = jsonResponse.get("winterWateringAdjustment")?.asFloat,
                careNotes = jsonResponse.get("careNotes")?.asString,
                specificTips = jsonResponse.get("specificTips")?.asString
            )

            Result.success(plantCareResearch)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun convertToCarePlan(plantId: Long, research: PlantCareResearch): CarePlan {
        return CarePlan(
            plantId = plantId,
            wateringFrequencyDays = research.wateringFrequencyDays,
            minSoilMoisturePercent = research.minSoilMoisturePercent,
            maxSoilMoisturePercent = research.maxSoilMoisturePercent,
            sunlightRequirement = research.sunlightRequirement,
            minLightLux = research.minLightLux,
            minTemperatureCelsius = research.minTemperatureCelsius,
            maxTemperatureCelsius = research.maxTemperatureCelsius,
            summerWateringAdjustment = research.summerWateringAdjustment,
            winterWateringAdjustment = research.winterWateringAdjustment,
            careNotes = research.careNotes,
            specificTips = research.specificTips,
            isUserCustomized = false
        )
    }
}
