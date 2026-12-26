package com.practice.quzzy.di

import com.practice.quzzy.data.repository.AttemptRepositoryImpl
import com.practice.quzzy.data.repository.AuthRepositoryImpl
import com.practice.quzzy.data.repository.QuizRepositoryImpl
import com.practice.quzzy.domain.repository.AttemptRepository
import com.practice.quzzy.domain.repository.AuthRepository
import com.practice.quzzy.domain.repository.QuizRepository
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
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository

    @Binds
    @Singleton
    abstract fun bindAttemptRepository(impl: AttemptRepositoryImpl): AttemptRepository
}
