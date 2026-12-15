package com.example.network

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class SnapiResponse(
  val count: Int = 0,
  val results: List<SnapiArticleDto> = emptyList(),
)

data class SnapiArticleDto(
  val id: Long,
  val title: String,
  val authors: List<SnapiAuthorDto> = emptyList(),
  val url: String,
  @Json(name = "image_url") val imageUrl: String? = null,
  @Json(name = "news_site") val newsSite: String = "Spaceflight News",
  val summary: String = "",
  @Json(name = "published_at") val publishedAt: String = "",
)

data class SnapiAuthorDto(
  val name: String = "",
)

data class HnSearchResponse(
  val hits: List<HnHitDto> = emptyList(),
)

data class HnHitDto(
  val objectID: String = "",
  val title: String? = null,
  val url: String? = null,
  val author: String? = null,
  val points: Int? = null,
  @Json(name = "num_comments") val numComments: Int? = null,
  @Json(name = "created_at") val createdAt: String? = null,
  @Json(name = "created_at_i") val createdAtEpoch: Long? = null,
)

interface SpaceflightNewsApi {
  @GET("v4/articles/")
  suspend fun getArticles(
    @Query("limit") limit: Int = 10,
    @Query("title_contains") titleContains: String? = null,
  ): SnapiResponse
}

interface HackerNewsSearchApi {
  @GET("api/v1/search")
  suspend fun searchStories(
    @Query("query") query: String,
    @Query("tags") tags: String = "story",
    @Query("hitsPerPage") hitsPerPage: Int = 10,
  ): HnSearchResponse
}
