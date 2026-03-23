package com.evelolvetech.momproj.features.mom.register.domain.repositories

import com.evelolvetech.momproj.features.mom.register.domain.models.MomRegisterDomainModel

interface IMomRegisterRepository {
    suspend fun registerMom(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<MomRegisterDomainModel>
}
