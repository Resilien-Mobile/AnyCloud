package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.utilities.prompt.movie.MovieApi
import com.baidaidai.anycloud.utilities.prompt.movie.MovieApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideMovieApiModule {

    @Binds
    @Singleton
    abstract fun ProvideMovieApi(
        implementation: MovieApiImpl
    ): MovieApi

}
