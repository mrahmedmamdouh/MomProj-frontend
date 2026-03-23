package com.evelolvetech.momproj.features.mom.profile.data.repositories

import com.evelolvetech.momproj.features.mom.profile.data.datasources.remote.IRemoteMomProfileDataSource
import com.evelolvetech.momproj.features.mom.profile.data.models.response.toDomain
import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel
import com.evelolvetech.momproj.features.mom.profile.domain.repositories.IMomProfileRepository
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class MomProfileRepositoryImpl(
    private val remoteDataSource: IRemoteMomProfileDataSource
) : IMomProfileRepository {

    override suspend fun getMomProfile(): Result<MomProfileDomainModel?> {
        return try {
            val result = remoteDataSource.getMomProfile()
            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success && baseResponse.data != null) {
                        val momProfile = baseResponse.data.toDomain()
                        Result.success(momProfile)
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

    override suspend fun updateMomProfile(
        fullName: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String?
    ): Result<MomProfileDomainModel> {
        return try {
            val result = remoteDataSource.updateMomProfile(
                fullName = fullName,
                phone = phone,
                maritalStatus = maritalStatus,
                momPhotoBase64 = momPhotoBase64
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
