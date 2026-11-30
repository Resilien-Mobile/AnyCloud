package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.utilities.prompt.drink.DrinkApi
import com.baidaidai.anycloud.utilities.prompt.drink.DrinkApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideDrinkApiModule {

    @Binds
    @Singleton
    abstract fun ProvideDrinkApi(
        implementation: DrinkApiImpl
    ): DrinkApi

}
