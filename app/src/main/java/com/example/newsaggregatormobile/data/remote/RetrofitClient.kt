package com.example.newsaggregatormobile.data.remote
import com.example.newsaggregatormobile.data.remote.api.AuthApi
import com.example.newsaggregatormobile.data.remote.api.TopicsApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.103:8088/"
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val topicsApi: TopicsApi by lazy {
        retrofit.create(TopicsApi::class.java)
    }
    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}