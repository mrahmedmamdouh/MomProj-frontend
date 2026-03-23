package com.evelolvetech.momproj.features.doctor.profile.domain.repositories

import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel

interface IDoctorProfileRepository {
    suspend fun getDoctorProfile(): Result<DoctorProfileDomainModel?>
    suspend fun updateDoctorProfile(
        name: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String? = null
    ): Result<DoctorProfileDomainModel>
}
