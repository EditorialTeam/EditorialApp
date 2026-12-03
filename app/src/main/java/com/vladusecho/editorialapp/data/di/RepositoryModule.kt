package com.vladusecho.editorialapp.data.di

import com.vladusecho.editorialapp.data.repository.AdminRepositoryImpl
import com.vladusecho.editorialapp.data.repository.ArticleRepositoryImpl
import com.vladusecho.editorialapp.data.repository.AuthRepositoryImpl
import com.vladusecho.editorialapp.data.repository.ModerationRepositoryImpl
import com.vladusecho.editorialapp.data.repository.UserRepositoryImpl
import com.vladusecho.editorialapp.domain.repository.AdminRepository
import com.vladusecho.editorialapp.domain.repository.ArticleRepository
import com.vladusecho.editorialapp.domain.repository.AuthRepository
import com.vladusecho.editorialapp.domain.repository.ModerationRepository
import com.vladusecho.editorialapp.domain.repository.UserRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindArticleRepository(impl: ArticleRepositoryImpl): ArticleRepository

    @Binds
    @Singleton
    abstract fun bindModerationRepository(impl: ModerationRepositoryImpl): ModerationRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository
}
