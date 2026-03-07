package com.hairdensity.tracker.presentation.screen.tips

import androidx.lifecycle.ViewModel
import com.hairdensity.tracker.domain.usecase.GetTrackingTipsUseCase
import com.hairdensity.tracker.domain.usecase.TrackingTip
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TrackingTipsViewModel @Inject constructor(
    getTrackingTipsUseCase: GetTrackingTipsUseCase
) : ViewModel() {
    val tips: List<TrackingTip> = getTrackingTipsUseCase()
}
