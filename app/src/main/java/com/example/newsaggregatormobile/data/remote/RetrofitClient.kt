package com.example.newsaggregatormobile.data.remote

import android.content.Context
import java.util.concurrent.TimeUnit
import com.example.newsaggregatormobile.data.remote.api.ArticlesApi
import com.example.newsaggregatormobile.data.remote.api.AuthApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.newsaggregatormobile.data.remote.api.AccountApi
import com.example.newsaggregatormobile.data.remote.api.CategoryApi
import com.example.newsaggregatormobile.data.remote.api.FavoritesApi

object RetrofitClient {

    private const val BASE_URL = "http://192.168.1.12:8088/"
    //private const val BASE_URL = "http://172.16.13.70:8088/"

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // Le modèle d'IA peut mettre du temps à répondre
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor {
                appContext
                    ?.getSharedPreferences("newsly_session", Context.MODE_PRIVATE)
                    ?.getString("token", null)
            })
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val categoryApi: CategoryApi by lazy { retrofit.create(CategoryApi::class.java) }
    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val articlesApi: ArticlesApi by lazy { retrofit.create(ArticlesApi::class.java) }
    val accountApi: AccountApi by lazy { retrofit.create(AccountApi::class.java) }
    val favoritesApi: FavoritesApi by lazy { retrofit.create(FavoritesApi::class.java) }
}