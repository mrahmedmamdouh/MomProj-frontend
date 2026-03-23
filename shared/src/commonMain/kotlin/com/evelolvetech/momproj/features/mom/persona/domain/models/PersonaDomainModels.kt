package com.evelolvetech.momproj.features.mom.persona.domain.models

data class PersonaStatusDomainModel(
    val momId: String,
    val fields: List<PersonaFieldDomainModel>,
    val completedFields: Int,
    val totalFields: Int,
    val completionPercentage: Int,
    val isComplete: Boolean,
    val nextQuestion: String?,
    val clusterId: String?
)

data class PersonaFieldDomainModel(
    val field: String,
    val filled: Boolean,
    val currentValue: String?
)

data class CircleDomainModel(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val maxSize: Int,
    val commonInterests: List<String>,
    val commonPregnancyStages: List<String>,
    val city: String?,
    val status: String,
    val overallScore: Double,
    val createdAt: Long
)

data class CircleRecommendationDomainModel(
    val circle: CircleDomainModel,
    val compatibilityScore: Double,
    val matchReasons: List<String>
)
