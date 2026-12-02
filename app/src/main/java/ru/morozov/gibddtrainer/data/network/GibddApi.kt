package ru.morozov.gibddtrainer.data.network

import retrofit2.http.GET

// Список надежных ссылок на разные дорожные знаки (Википедия)
val roadSigns = listOf(
    "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/3.1_Russian_road_sign.svg/200px-3.1_Russian_road_sign.svg.png",
    "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a5/2.1_Russian_road_sign.svg/200px-2.1_Russian_road_sign.svg.png",
    "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0e/1.1_Russian_road_sign.svg/200px-1.1_Russian_road_sign.svg.png",
    "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1b/4.1.1_Russian_road_sign.svg/200px-4.1.1_Russian_road_sign.svg.png",
    "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/3.2_Russian_road_sign.svg/200px-3.2_Russian_road_sign.svg.png",
    "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5f/2.3.1_Russian_road_sign.svg/200px-2.3.1_Russian_road_sign.svg.png"
)

data class RemoteQuestion(
    val id: Int,
    val title: String,
    val body: String
) {
    // Берем картинку из списка по кругу (остаток от деления)
    val imageUrl: String = roadSigns[id % roadSigns.size]
}

interface GibddApi {
    @GET("posts")
    suspend fun getRemoteQuestions(): List<RemoteQuestion>
}