package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.utilities.prompt.parcel.ParcelApi
import com.baidaidai.anycloud.utilities.prompt.parcel.ParcelApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideParcelApiModule {

    @Binds
    @Singleton
    abstract fun ProvideParcelApi(
        implementation: ParcelApiImpl
    ): ParcelApi

}
