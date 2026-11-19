package com.example.newsaggregatormobile

import android.app.Application
import com.example.newsaggregatormobile.data.remote.RetrofitClient

class NewslyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}