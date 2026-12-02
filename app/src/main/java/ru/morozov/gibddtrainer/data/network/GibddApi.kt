package ru.morozov.gibddtrainer.data.network

import retrofit2.http.GET

// Описываем, какие данные мы получаем с сервера
data class RemoteQuestion(
    val id: Int,
    val title: String,
    val body: String
)

interface GibddApi {
    @GET("posts") // Тестовый эндпоинт JSONPlaceholder
    suspend fun getRemoteQuestions(): List<RemoteQuestion>
}