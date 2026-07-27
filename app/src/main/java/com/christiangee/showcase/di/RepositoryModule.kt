package com.christiangee.showcase.di

import com.christiangee.showcase.data.local.session.EncryptedSessionStorage
import com.christiangee.showcase.data.local.session.SessionStorage
import com.christiangee.showcase.data.repository.AuthRepositoryImpl
import com.christiangee.showcase.data.repository.ProductsRepositoryImpl
import com.christiangee.showcase.domain.repository.AuthRepository
import com.christiangee.showcase.domain.repository.ProductsRepository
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
    abstract fun bindProductsRepository(
        productsRepositoryImpl: ProductsRepositoryImpl
    ): ProductsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSessionStorage(
        encryptedSessionStorage: EncryptedSessionStorage
    ): SessionStorage
}