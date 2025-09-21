package com.mudrik.svhc.service

import com.mudrik.svhc.model.*
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @GET("api/mc/device-status")
    fun getDeviceStatus(): Call<DeviceStatus>

    @GET("api/mc/tem-status")
    fun getTemStatus(): Call<TemStatus>

    @PUT("api/mc/fan-status/{state}")
    fun setFan(@Path("state") state: Boolean): Call<Void>

    @PUT("api/mc/light-status/{state}")
    fun setLight(@Path("state") state: Boolean): Call<Void>

    @PUT("api/mc/door-status/{state}")
    fun setDoor(@Path("state") state: Boolean): Call<Void>

    @PUT("api/mc/all-status/{state}")
    fun setAll(@Path("state") state: Boolean): Call<Void>

}
