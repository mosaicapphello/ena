package io.mosaic.ai.analytics

import com.amplitude.android.Amplitude
import javax.inject.Inject

class AmplitudeAnalyticsTracker @Inject constructor(
    private val amplitude: Amplitude
) : AnalyticsTracker {
    
    override fun track(event: String, params: Map<String, String>) {
        amplitude.track(event, params)
    }
} 