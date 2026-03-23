package com.evelolvetech.momproj.features.doctor.profile.domain.usecases

import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel
import com.evelolvetech.momproj.features.doctor.profile.domain.repositories.IDoctorProfileRepository

class UpdateDoctorProfileUseCase(
    private val repository: IDoctorProfileRepository
) {
    suspend fun execute(
        name: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String?
    ): Result<DoctorProfileDomainModel> {
        val validationErrors = mutableListOf<String>()
        
        if (name.isBlank()) {
            validationErrors.add("Name is required")
        }
        
        if (phone.isBlank()) {
            validationErrors.add("Phone number is required")
        } else if (!isValidPhone(phone)) {
            validationErrors.add("Please enter a valid phone number")
        }
        
        if (specialization.isBlank()) {
            validationErrors.add("Specialization is required")
        }
        
        if (validationErrors.isNotEmpty()) {
            return Result.failure(Exception(validationErrors.joinToString(", ")))
        }
        
        return repository.updateDoctorProfile(
            name = name,
            phone = phone,
            specialization = specialization,
            doctorPhotoBase64 = doctorPhotoBase64
        )
    }
    
    private fun isValidPhone(phone: String): Boolean {
        val cleanPhone = phone.replace("[^\\d+]".toRegex(), "")
        return cleanPhone.length >= 10 && cleanPhone.all { it.isDigit() || it == '+' }
    }
}
