package io.mosaic.ai.analytics
 
interface AnalyticsTracker {
    fun track(event: String, params: Map<String, String> = emptyMap())
} 