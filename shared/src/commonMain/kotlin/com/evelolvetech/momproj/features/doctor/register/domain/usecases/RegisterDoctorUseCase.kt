package com.evelolvetech.momproj.features.doctor.register.domain.usecases

import com.evelolvetech.momproj.features.doctor.register.domain.models.DoctorRegisterDomainModel
import com.evelolvetech.momproj.features.doctor.register.domain.repositories.IDoctorRegisterRepository

class RegisterDoctorUseCase(
    private val repository: IDoctorRegisterRepository
) {
    suspend fun execute(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<DoctorRegisterDomainModel> {
        if (fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Full name cannot be blank"))
        }

        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Valid email is required"))
        }

        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }

        if (phone.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone number cannot be blank"))
        }

        if (specialization.isBlank()) {
            return Result.failure(IllegalArgumentException("Specialization cannot be blank"))
        }

        return repository.registerDoctor(
            fullName = fullName,
            email = email,
            password = password,
            phone = phone,
            specialization = specialization,
            doctorPhotoBase64 = doctorPhotoBase64,
            nidFrontPhotoBase64 = nidFrontPhotoBase64,
            nidBackPhotoBase64 = nidBackPhotoBase64
        )
    }
}
