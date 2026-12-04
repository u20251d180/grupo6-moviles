package com.romero.cedicard.di

import com.romero.cedicard.data.remote.api.DuenoApiService
import com.romero.cedicard.data.remote.api.MascotaApiService
import com.romero.cedicard.data.remote.api.RegistroApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://xdmpzpjum9.execute-api.us-east-1.amazonaws.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideMascotaApiService(retrofit: Retrofit): MascotaApiService =
        retrofit.create(MascotaApiService::class.java)

    @Provides
    @Singleton
    fun provideRegistroApiService(retrofit: Retrofit): RegistroApiService =
        retrofit.create(RegistroApiService::class.java)
    @Provides
    @Singleton
    fun provideDuenoApiService(retrofit: Retrofit): DuenoApiService =
        retrofit.create(DuenoApiService::class.java)
}