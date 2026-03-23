package com.evelolvetech.momproj.features.mom.profile.domain.repositories

import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel

interface IMomProfileRepository {
    suspend fun getMomProfile(): Result<MomProfileDomainModel?>
    suspend fun updateMomProfile(
        fullName: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String? = null
    ): Result<MomProfileDomainModel>
}
