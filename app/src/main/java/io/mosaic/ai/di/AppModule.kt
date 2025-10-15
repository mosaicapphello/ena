package io.mosaic.ai.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.mosaic.ai.api.ApiRepository
import io.mosaic.ai.api.ApiRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApiRepository(
        client: HttpClient
    ): ApiRepository {
        return ApiRepositoryImpl(client)
    }
} 