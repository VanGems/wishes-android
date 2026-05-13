package com.vangelnum.wishes.features.friends.di

import com.vangelnum.wishes.features.friends.data.repository.FriendsRepositoryImpl
import com.vangelnum.wishes.features.friends.domain.repository.FriendsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FriendsRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindsFriendsRepository(impl: FriendsRepositoryImpl): FriendsRepository
}
