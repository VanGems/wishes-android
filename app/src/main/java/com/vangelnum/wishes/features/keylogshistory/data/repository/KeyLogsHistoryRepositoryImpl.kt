package com.vangelnum.wishes.features.keylogshistory.data.repository

import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.db.KeyLogDao
import com.vangelnum.wishes.core.db.toDomain
import com.vangelnum.wishes.core.db.toEntity
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.keylogshistory.data.api.KeyLogsHistoryApi
import com.vangelnum.wishes.features.keylogshistory.data.model.KeyLogsHistory
import com.vangelnum.wishes.features.keylogshistory.domain.repository.KeyLogsHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject

class KeyLogsHistoryRepositoryImpl @Inject constructor(
    private val api: KeyLogsHistoryApi,
    private val keyLogDao: KeyLogDao,
    private val errorParser: ErrorParser
) : KeyLogsHistoryRepository {
    override fun getKeyLogsHistory(): Flow<UiState<List<KeyLogsHistory>>> = flow {
        val cached = runCatching { keyLogDao.getAll() }.getOrDefault(emptyList())
        if (cached.isNotEmpty()) {
            emit(UiState.Success(cached.map { it.toDomain() }))
        } else {
            emit(UiState.Loading())
        }
        try {
            val fresh = api.getKeyLogsHistory()
            runCatching { keyLogDao.replaceAll(fresh.map { it.toEntity() }) }
                .onFailure { Timber.w(it, "Failed to persist key logs to local cache") }
            emit(UiState.Success(fresh))
        } catch (e: Exception) {
            if (cached.isEmpty()) {
                emit(UiState.Error(errorParser.parseError(e)))
            } else {
                Timber.w(e, "Key logs refresh failed, keeping cached")
            }
        }
    }
}