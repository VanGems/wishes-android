package com.vangelnum.wishes.features.comments.di

import com.vangelnum.wishes.features.comments.data.repository.CommentsRepositoryImpl
import com.vangelnum.wishes.features.comments.domain.repository.CommentsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CommentsRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindsCommentsRepository(impl: CommentsRepositoryImpl): CommentsRepository
}
