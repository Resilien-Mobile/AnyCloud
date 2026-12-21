package com.baidaidai.anycloud.data.hilt

import android.content.Context
import androidx.room.Room
import com.baidaidai.anycloud.data.database.AnyCloudDataBase
import com.baidaidai.anycloud.data.database.migration.Migration1To2
import com.baidaidai.anycloud.data.database.migration.Migration2To3
import com.baidaidai.anycloud.data.database.migration.Migration3To4
import com.baidaidai.anycloud.data.intelligentprompt.database.AssistantProviderDatabaseCallback
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnyCloudDataBaseProvider {

    @Provides
    @Singleton
    fun provideAnyCloudDataBase(
        @ApplicationContext
        context: Context
    ): AnyCloudDataBase{
        return Room.databaseBuilder(
            context = context,
            klass = AnyCloudDataBase::class.java,
            name = "AnyCloudDataBase"
        ).addCallback(
            AssistantProviderDatabaseCallback
        ).addMigrations(
            Migration1To2,
            Migration2To3,
            Migration3To4
        ).build()
    }

}
