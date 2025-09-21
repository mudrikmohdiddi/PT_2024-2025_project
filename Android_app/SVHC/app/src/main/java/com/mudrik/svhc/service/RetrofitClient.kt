package com.mudrik.svhc.service

import android.content.Context
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private var retrofit: Retrofit? = null

    fun getInstance(context: Context): ApiService {
        val prefs = context.getSharedPreferences(
            "app_settings", Context.MODE_PRIVATE
        )
        val ip = prefs.getString("backend_ip", "http://10.8.2.126:8080")!!.trim()

        val baseUrl = if (ip.startsWith("http")) {
            if (ip.endsWith("/")) ip else "$ip/"
        } else {
            "http://$ip/"
        }

        if (retrofit == null || retrofit?.baseUrl().toString() != baseUrl) {
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
}