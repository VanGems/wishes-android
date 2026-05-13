package com.vangelnum.wishes.features.auth.register.data.repository

import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.auth.register.data.api.RegisterApi
import com.vangelnum.wishes.features.auth.register.data.model.RegistrationRequest
import com.vangelnum.wishes.features.auth.register.domain.repository.RegisterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RegisterRepositoryImpl @Inject constructor(
    private val registerApi: RegisterApi,
    private val errorParser: ErrorParser
) : RegisterRepository {

    override fun register(registrationRequest: RegistrationRequest): Flow<UiState<String>> = flow {
        emit(UiState.Loading())
        try {
            val response = registerApi.register(registrationRequest)
            emit(UiState.Success(response))
        } catch (e: Exception) {
            emit(UiState.Error(errorParser.parseError(e)))
        }
    }
}
