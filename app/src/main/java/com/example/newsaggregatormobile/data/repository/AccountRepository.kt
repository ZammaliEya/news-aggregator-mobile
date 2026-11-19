package com.example.newsaggregatormobile.data.repository

import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
import com.example.newsaggregatormobile.data.remote.api.AccountApi

class AccountRepository(private val api: AccountApi) {
    suspend fun changePassword(request: ChangePasswordRequest) = api.changePassword(request)
}