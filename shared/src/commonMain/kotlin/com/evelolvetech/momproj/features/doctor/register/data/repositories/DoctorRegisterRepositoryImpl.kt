package com.evelolvetech.momproj.features.doctor.register.data.repositories

import com.evelolvetech.momproj.features.doctor.register.data.datasources.remote.IRemoteDoctorRegisterDataSource
import com.evelolvetech.momproj.features.doctor.register.data.models.request.DoctorRegisterApiRequest
import com.evelolvetech.momproj.features.doctor.register.data.models.response.toDomain
import com.evelolvetech.momproj.features.doctor.register.domain.models.DoctorRegisterDomainModel
import com.evelolvetech.momproj.features.doctor.register.domain.repositories.IDoctorRegisterRepository
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class DoctorRegisterRepositoryImpl(
    private val remoteDataSource: IRemoteDoctorRegisterDataSource,
) : IDoctorRegisterRepository {

    override suspend fun registerDoctor(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<DoctorRegisterDomainModel> {
        return try {
            val request = DoctorRegisterApiRequest(
                name = fullName,
                email = email,
                password = password,
                phone = phone,
                specialization = specialization,
                doctorPhotoUrl = doctorPhotoBase64,
                nidFrontPhotoUrl = nidFrontPhotoBase64,
                nidBackPhotoUrl = nidBackPhotoBase64
            )

            val result = remoteDataSource.registerDoctor(request)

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
                                message = "Registration response data is null"
                            ))
                        }
                    } else {
                        Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.USER_003.code,
                            message = baseResponse.message ?: "Registration failed"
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
