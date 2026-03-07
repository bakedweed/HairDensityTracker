package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.SkinMeasurement
import com.hairdensity.tracker.domain.repository.SkinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSkinHistoryUseCase @Inject constructor(
    private val repository: SkinRepository
) {
    operator fun invoke(profileId: Long): Flow<List<SkinMeasurement>> =
        repository.getAllByProfile(profileId)

    fun latest(profileId: Long): Flow<SkinMeasurement?> =
        repository.getLatestByProfile(profileId)
}
