package com.nurquran.app.di

import android.content.Context
import com.nurquran.core.database.NurDao
import com.nurquran.core.database.NurDatabase
import com.nurquran.core.network.QuranApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNurDatabase(@ApplicationContext context: Context): NurDatabase {
        return NurDatabase.build(context)
    }

    @Provides
    fun provideNurDao(database: NurDatabase): NurDao {
        return database.nurDao()
    }

    @Provides
    @Singleton
    fun provideQuranApi(): QuranApi {
        return Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuranApi::class.java)
    }
}