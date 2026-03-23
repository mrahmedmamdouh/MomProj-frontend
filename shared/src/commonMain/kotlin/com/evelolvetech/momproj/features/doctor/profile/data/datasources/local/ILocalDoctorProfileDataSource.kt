package com.evelolvetech.momproj.features.doctor.profile.data.datasources.local

import com.evelolvetech.momproj.features.doctor.shared.data.models.DoctorDto

interface ILocalDoctorProfileDataSource {
    suspend fun getDoctorById(id: String): DoctorDto?
    suspend fun saveDoctor(doctor: DoctorDto)
    suspend fun updateDoctor(doctor: DoctorDto)
}
