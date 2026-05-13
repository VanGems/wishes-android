package com.vangelnum.wishes.features.userwishsendinghistory.data.repository

import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.db.WishDao
import com.vangelnum.wishes.core.db.toDomain
import com.vangelnum.wishes.core.db.toEntity
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.features.userwishsendinghistory.data.api.UserWishesHistoryApi
import com.vangelnum.wishes.features.userwishsendinghistory.data.model.WishUpdateRequest
import com.vangelnum.wishes.features.userwishsendinghistory.domain.repository.UserWishesHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject

class UserWishesHistoryRepositoryImpl @Inject constructor(
    private val api: UserWishesHistoryApi,
    private val wishDao: WishDao,
    private val errorParser: ErrorParser
) : UserWishesHistoryRepository {

    override fun getMyWishes(): Flow<UiState<List<Wish>>> = flow {
        val cached = runCatching { wishDao.getAll() }.getOrDefault(emptyList())
        if (cached.isNotEmpty()) {
            emit(UiState.Success(cached.map { it.toDomain() }))
        } else {
            emit(UiState.Loading())
        }
        try {
            val fresh = api.getMyWishes()
            runCatching { wishDao.replaceAll(fresh.map { it.toEntity() }) }
                .onFailure { Timber.w(it, "Failed to persist wishes to local cache") }
            emit(UiState.Success(fresh))
        } catch (e: Exception) {
            if (cached.isEmpty()) {
                emit(UiState.Error(errorParser.parseError(e)))
            } else {
                Timber.w(e, "Refresh failed, keeping cached wishes")
            }
        }
    }

    override suspend fun deleteWish(id: Int): Response<Unit> {
        val response = api.deleteWish(id)
        if (response.isSuccessful) {
            runCatching { wishDao.deleteById(id) }
                .onFailure { Timber.w(it, "Failed to delete wish from cache") }
        }
        return response
    }

    override suspend fun updateWish(id: Int, request: WishUpdateRequest): Wish {
        val updated = api.updateWish(id, request)
        runCatching { wishDao.upsert(updated.toEntity()) }
            .onFailure { Timber.w(it, "Failed to persist updated wish to cache") }
        return updated
    }
}
