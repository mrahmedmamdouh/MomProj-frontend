package com.evelolvetech.momproj.features.doctor.profile.data.datasources.local

import com.evelolvetech.momproj.features.doctor.shared.data.models.DoctorDto

class LocalDoctorProfileDataSource : ILocalDoctorProfileDataSource {

    private val doctors = mutableMapOf<String, DoctorDto>()

    override suspend fun getDoctorById(id: String): DoctorDto? {
        return doctors[id]
    }

    override suspend fun saveDoctor(doctor: DoctorDto) {
        doctor.id?.let { doctorId ->
            doctors[doctorId] = doctor
        }
    }

    override suspend fun updateDoctor(doctor: DoctorDto) {
        doctor.id?.let { doctorId ->
            if (doctors.containsKey(doctorId)) {
                doctors[doctorId] = doctor
            }
        }
    }
}
