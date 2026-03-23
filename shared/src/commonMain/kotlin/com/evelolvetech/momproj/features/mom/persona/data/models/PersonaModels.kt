package com.evelolvetech.momproj.features.mom.persona.data.models

import kotlinx.serialization.Serializable

@Serializable
data class PersonaStatusResponseModel(
    val momId: String,
    val fields: List<PersonaFieldStatusModel>,
    val completedFields: Int,
    val totalFields: Int,
    val completionPercentage: Int,
    val isComplete: Boolean,
    val nextQuestion: String? = null,
    val clusterId: String? = null
)

@Serializable
data class PersonaFieldStatusModel(
    val field: String,
    val filled: Boolean,
    val currentValue: String? = null
)

@Serializable
data class UpdatePersonaFieldRequestModel(
    val field: String,
    val value: String
)

@Serializable
data class ExtractPersonaRequestModel(
    val message: String
)

@Serializable
data class CircleResponseModel(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val maxSize: Int,
    val commonInterests: List<String> = emptyList(),
    val commonPregnancyStages: List<String> = emptyList(),
    val city: String? = null,
    val status: String,
    val qualityMetrics: CircleQualityMetricsModel = CircleQualityMetricsModel(),
    val createdAt: Long = 0
)

@Serializable
data class CircleQualityMetricsModel(
    val averageCompatibility: Double = 0.0,
    val geographicCohesion: Double = 0.0,
    val interestOverlap: Double = 0.0,
    val stageAlignment: Double = 0.0,
    val overallScore: Double = 0.0
)

@Serializable
data class CircleRecommendationModel(
    val circle: CircleResponseModel,
    val compatibilityScore: Double,
    val matchReasons: List<String> = emptyList()
)
