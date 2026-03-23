package com.evelolvetech.momproj.shared.error.domain.usecases

import shared.error.domain.ErrorCategory
import shared.error.domain.ErrorCode

interface IGlobalErrorUseCase {
    suspend fun mapErrorCodeToKeys(errorCode: String): ErrorMappingResult
    suspend fun isRetriableError(errorCode: ErrorCode): Boolean
    suspend fun getErrorCategory(errorCode: String): ErrorCategory
}