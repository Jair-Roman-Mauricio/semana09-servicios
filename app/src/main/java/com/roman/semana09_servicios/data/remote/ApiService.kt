package com.roman.semana09_servicios.data.remote

import com.roman.semana09_servicios.data.model.User
import retrofit2.http.GET

interface ApiService {

    @GET("users")
    suspend fun getUsers(): List<User>
}