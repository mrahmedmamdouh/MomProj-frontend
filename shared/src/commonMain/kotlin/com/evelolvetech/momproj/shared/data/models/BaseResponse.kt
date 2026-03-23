package com.evelolvetech.momproj.shared.data.models

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val success: Boolean = true,
    val data: T? = null,
    val message: String? = null,
    val errorCode: String? = null,
    val timestamp: Long? = null
)
