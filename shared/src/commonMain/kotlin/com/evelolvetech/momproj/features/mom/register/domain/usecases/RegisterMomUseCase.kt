package com.evelolvetech.momproj.features.mom.register.domain.usecases

import com.evelolvetech.momproj.features.mom.register.domain.models.MomRegisterDomainModel
import com.evelolvetech.momproj.features.mom.register.domain.repositories.IMomRegisterRepository
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus

class RegisterMomUseCase(
    private val repository: IMomRegisterRepository
) {
    suspend fun execute(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        maritalStatus: MaritalStatus,
        photoUrl: String,
        nidFrontPhotoUrl: String,
        nidBackPhotoUrl: String
    ): Result<MomRegisterDomainModel> {
        return repository.registerMom(
            fullName = fullName.trim(),
            email = email.lowercase().trim(),
            password = password,
            phone = phone.trim(),
            maritalStatus = maritalStatus.name,
            momPhotoBase64 = photoUrl,
            nidFrontPhotoBase64 = nidFrontPhotoUrl,
            nidBackPhotoBase64 = nidBackPhotoUrl
        )
    }
}
