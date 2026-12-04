package com.hfad.tasks

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TaskApiService {

    @GET("api/tasks")
    suspend fun getAllTasks(): Response<List<TaskDto>>

    @GET("api/tasks/{id}")
    suspend fun getTask(@Path("id") taskId: Long): Response<TaskDto>

    @POST("api/tasks")
    suspend fun insertTask(@Body task: TaskDto): Response<TaskDto>

    @PUT("api/tasks/{id}")
    suspend fun updateTask(@Path("id") taskId: Long, @Body task: TaskDto): Response<Unit>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") taskId: Long): Response<Unit>
}

object TaskApi {
    // 10.0.2.2 is the loopback address for the host machine in Android Emulator
    private const val BASE_URL = "http://10.0.2.2:3000/"

    val retrofitService: TaskApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TaskApiService::class.java)
    }
}
