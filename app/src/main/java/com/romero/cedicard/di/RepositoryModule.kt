package com.romero.cedicard.di

import com.romero.cedicard.data.repository.DuenoRepositoryImpl
import com.romero.cedicard.data.repository.MascotaRepositoryImpl
import com.romero.cedicard.domain.repository.DuenoRepository
import com.romero.cedicard.domain.repository.MascotaRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMascotaRepository(impl: MascotaRepositoryImpl): MascotaRepository

    @Binds
    @Singleton
    abstract fun bindDuenoRepository(impl: DuenoRepositoryImpl): DuenoRepository
}
