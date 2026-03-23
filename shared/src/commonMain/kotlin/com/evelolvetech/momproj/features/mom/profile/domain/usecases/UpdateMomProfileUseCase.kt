package com.evelolvetech.momproj.features.mom.profile.domain.usecases

import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel
import com.evelolvetech.momproj.features.mom.profile.domain.repositories.IMomProfileRepository

class UpdateMomProfileUseCase(
    private val repository: IMomProfileRepository
) {
    suspend fun execute(
        fullName: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String?
    ): Result<MomProfileDomainModel> {
        val validationErrors = mutableListOf<String>()
        
        if (fullName.isBlank()) {
            validationErrors.add("Full name is required")
        }
        
        if (phone.isBlank()) {
            validationErrors.add("Phone number is required")
        } else if (!isValidPhone(phone)) {
            validationErrors.add("Please enter a valid phone number")
        }
        
        if (validationErrors.isNotEmpty()) {
            return Result.failure(Exception(validationErrors.joinToString(", ")))
        }
        
        return repository.updateMomProfile(
            fullName = fullName,
            phone = phone,
            maritalStatus = maritalStatus,
            momPhotoBase64 = momPhotoBase64
        )
    }
    
    private fun isValidPhone(phone: String): Boolean {
        val cleanPhone = phone.replace("[^\\d+]".toRegex(), "")
        return cleanPhone.length >= 10 && cleanPhone.all { it.isDigit() || it == '+' }
    }
}
