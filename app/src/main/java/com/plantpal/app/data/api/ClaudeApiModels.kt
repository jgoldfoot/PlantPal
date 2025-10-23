package com.plantpal.app.data.api

import com.google.gson.annotations.SerializedName

// Request models
data class ClaudeMessageRequest(
    val model: String = "claude-3-5-sonnet-20241022",
    val messages: List<ClaudeMessage>,
    @SerializedName("max_tokens")
    val maxTokens: Int = 1024,
    val temperature: Double = 1.0,
    val system: String? = null
)

data class ClaudeMessage(
    val role: String, // "user" or "assistant"
    val content: Any // Can be String or List<ContentBlock>
)

sealed class ContentBlock {
    data class Text(val type: String = "text", val text: String) : ContentBlock()
    data class Image(
        val type: String = "image",
        val source: ImageSource
    ) : ContentBlock()
}

data class ImageSource(
    val type: String = "base64",
    @SerializedName("media_type")
    val mediaType: String, // "image/jpeg", "image/png", etc.
    val data: String // base64 encoded image
)

// Response models
data class ClaudeMessageResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<ContentResponse>,
    val model: String,
    @SerializedName("stop_reason")
    val stopReason: String?,
    @SerializedName("stop_sequence")
    val stopSequence: String?,
    val usage: Usage
)

data class ContentResponse(
    val type: String,
    val text: String?
)

data class Usage(
    @SerializedName("input_tokens")
    val inputTokens: Int,
    @SerializedName("output_tokens")
    val outputTokens: Int
)

// Plant care research response (parsed from Claude's response)
data class PlantCareResearch(
    val species: String,
    val wateringFrequencyDays: Int?,
    val minSoilMoisturePercent: Int?,
    val maxSoilMoisturePercent: Int?,
    val sunlightRequirement: String?, // "full_sun", "partial_shade", "low_light"
    val minLightLux: Int?,
    val minTemperatureCelsius: Float?,
    val maxTemperatureCelsius: Float?,
    val summerWateringAdjustment: Float?,
    val winterWateringAdjustment: Float?,
    val careNotes: String?,
    val specificTips: String?
)
