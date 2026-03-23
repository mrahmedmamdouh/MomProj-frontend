package com.evelolvetech.momproj.features.doctor.profile.data.repositories

import com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote.IRemoteDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.data.models.response.toDomain
import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel
import com.evelolvetech.momproj.features.doctor.profile.domain.repositories.IDoctorProfileRepository
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class DoctorProfileRepositoryImpl(
    private val remoteDataSource: IRemoteDoctorProfileDataSource
) : IDoctorProfileRepository {

    override suspend fun getDoctorProfile(): Result<DoctorProfileDomainModel?> {
        return try {
            val result = remoteDataSource.getDoctorProfile()
            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success && baseResponse.data != null) {
                        val doctorProfile = baseResponse.data.toDomain()
                        Result.success(doctorProfile)
                    } else if (!baseResponse.success) {
                        return Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.USER_001.code,
                            message = baseResponse.message
                        ))
                    } else {
                        Result.success(null)
                    }
                },
                onFailure = { throwable ->
                    Result.failure(throwable)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateDoctorProfile(
        name: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String?
    ): Result<DoctorProfileDomainModel> {
        return try {
            val result = remoteDataSource.updateDoctorProfile(
                name = name,
                phone = phone,
                specialization = specialization,
                doctorPhotoBase64 = doctorPhotoBase64
            )
            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success && baseResponse.data != null) {
                        val updatedProfile = baseResponse.data.toDomain()
                        Result.success(updatedProfile)
                    } else {
                        Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.USER_002.code,
                            message = baseResponse.message
                        ))
                    }
                },
                onFailure = { throwable ->
                    Result.failure(throwable)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
