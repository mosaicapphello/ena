package io.mosaic.ai.di

import android.content.Context
import com.amplitude.android.Amplitude
import com.amplitude.android.Configuration
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.mosaic.ai.analytics.AmplitudeAnalyticsTracker
import io.mosaic.ai.analytics.AnalyticsTracker
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideAmplitude(@ApplicationContext context: Context): Amplitude {
        return Amplitude(
            Configuration(
                apiKey = "TODO",
                context = context,
            )
        )
    }

    @Provides
    @Singleton
    fun provideAnalyticsTracker(amplitudeAnalyticsTracker: AmplitudeAnalyticsTracker): AnalyticsTracker {
        return amplitudeAnalyticsTracker
    }
} 