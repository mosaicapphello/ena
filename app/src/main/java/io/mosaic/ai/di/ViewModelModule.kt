package io.mosaic.ai.di

import androidx.lifecycle.ViewModel
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.multibindings.IntoMap
import io.mosaic.ai.features.ProjectsViewModel

@Module
@InstallIn(ViewModelComponent::class)
abstract class ViewModelModule {

    @Binds
    @ViewModelScoped
    @IntoMap
    @ViewModelKey(ProjectsViewModel::class)
    abstract fun bindProjects(viewModel: ProjectsViewModel): ViewModel
} 