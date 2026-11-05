package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.Topic
import retrofit2.http.GET

interface TopicsApi {
    @GET("api/topics")
    suspend fun getTopics(): List<Topic>
}
