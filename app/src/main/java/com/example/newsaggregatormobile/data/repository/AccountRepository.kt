package com.example.newsaggregatormobile.data.repository

import com.example.newsaggregatormobile.data.model.Category
import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.model.UpdateCategoriesRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.remote.api.AccountApi
import com.example.newsaggregatormobile.data.remote.api.CategoryApi

class AccountRepository(
    private val api: AccountApi,
    private val categoryApi: CategoryApi = RetrofitClient.categoryApi
) {
    suspend fun changePassword(request: ChangePasswordRequest) = api.changePassword(request)

    suspend fun getProfile(): ReaderProfile = api.getProfile()

    suspend fun getAllCategories(): List<Category> {
        val response = categoryApi.getAllCategories()
        if (!response.isSuccessful) throw Exception("Erreur HTTP : ${response.code()}")
        return response.body() ?: emptyList()
    }

    suspend fun updateCategories(categoryIds: List<String>): ReaderProfile =
        api.updateCategories(UpdateCategoriesRequest(categoryIds))
}