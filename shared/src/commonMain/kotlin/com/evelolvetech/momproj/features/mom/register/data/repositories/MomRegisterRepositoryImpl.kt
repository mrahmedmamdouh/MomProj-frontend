package com.evelolvetech.momproj.features.mom.register.data.repositories

import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.IRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.data.models.request.MomRegisterApiRequest
import com.evelolvetech.momproj.features.mom.register.data.models.response.toDomain
import com.evelolvetech.momproj.features.mom.register.domain.models.MomRegisterDomainModel
import com.evelolvetech.momproj.features.mom.register.domain.repositories.IMomRegisterRepository
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class MomRegisterRepositoryImpl(
    private val remoteDataSource: IRemoteMomRegisterDataSource,
) : IMomRegisterRepository {

    override suspend fun registerMom(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<MomRegisterDomainModel> {
        return try {
            val request = MomRegisterApiRequest(
                fullName = fullName,
                email = email,
                password = password,
                phone = phone,
                maritalStatus = maritalStatus,
                profilePhotoUrl = momPhotoBase64,
                nidFrontPhotoUrl = nidFrontPhotoBase64,
                nidBackPhotoUrl = nidBackPhotoBase64
            )

            val result = remoteDataSource.registerMom(request)

            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success) {
                        val data = baseResponse.data
                        if (data != null) {
                            val domainModel = data.toDomain()
                            Result.success(domainModel)
                        } else {
                            Result.failure(ErrorCodeException(
                                errorCode = ErrorCode.SYS_001,
                                message = ErrorCode.SYS_001.code
                            ))
                        }
                    } else {
                        Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.USER_003.code,
                            message = baseResponse.message ?: ErrorCode.USER_003.code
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
