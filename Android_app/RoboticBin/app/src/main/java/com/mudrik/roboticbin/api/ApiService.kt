package com.mudrik.roboticbin.api

import com.mudrik.roboticbin.model.WasteData
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET("/api/waste/latest")
    fun getLatest(): Call<WasteData>


    @GET("/api/waste")
    fun getAll(): Call<List<WasteData>>


    @DELETE("/api/waste/delete/{id}")
    fun deleteById(@Path("id") id: Long): Call<Void>

    @DELETE("/api/waste/delete/all")
    fun deleteAll(): Call<Void>

    @DELETE("/api/waste/delete/date/{start}/{end}")
    fun deleteByDate(@Path("start") start: String, @Path("end") end: String): Call<Void>


}
