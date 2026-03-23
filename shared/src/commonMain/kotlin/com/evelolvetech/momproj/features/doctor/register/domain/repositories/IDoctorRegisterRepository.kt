package com.evelolvetech.momproj.features.doctor.register.domain.repositories

import com.evelolvetech.momproj.features.doctor.register.domain.models.DoctorRegisterDomainModel

interface IDoctorRegisterRepository {
    suspend fun registerDoctor(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<DoctorRegisterDomainModel>
}
