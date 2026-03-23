package com.evelolvetech.momproj.features.mom.streaming.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RoomTokenResponseModel(
    val token: String,
    val serverUrl: String,
    val roomName: String,
    val participantIdentity: String,
    val participantName: String,
    val isHost: Boolean,
    val expiresAt: Long
)

@Serializable
data class RoomInfoResponseModel(
    val roomName: String,
    val sessionId: String,
    val sessionTitle: String,
    val hostDoctorId: String,
    val hostDoctorName: String,
    val maxParticipants: Int,
    val isLive: Boolean,
    val serverUrl: String
)
