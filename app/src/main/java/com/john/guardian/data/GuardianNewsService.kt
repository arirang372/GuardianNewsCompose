package com.john.guardian.data

import com.john.guardian.BuildConfig
import com.john.guardian.models.Article
import com.john.guardian.models.Section
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface GuardianNewsService {

    @GET("/sections")
    suspend fun getSections(
        @Query(value = "api-key") apiKey: String = BuildConfig.GUARDIAN_API_KEY
    ): GuardianServiceResponse<Section>

    @GET("/{sectionId}")
    suspend fun getArticles(
        @Path("sectionId") sectionId: String,
        @Query("page") page: Int = 1,
        @Query("page-size") pageSize: Int = 10,
        @Query("type") type: String = "article", //type = "article or liveblog"
        @Query("show-fields") showFields: String = LIST_FIELDS,
        @Query("show-most-viewed") showMostViewed: Boolean = true,
        @Query(value = "api-key") apiKey: String = BuildConfig.GUARDIAN_API_KEY
    ): GuardianServiceResponse<Article>

    @GET("/{articleId}")
    suspend fun getArticle(
        @Path("articleId", encoded = true) articleId: String,
        @Query("show-fields") showFields: String = "$LIST_FIELDS,body",
        @Query(value = "api-key") apiKey: String = BuildConfig.GUARDIAN_API_KEY
    ): GuardianArticleResponse

    companion object {
        // Only what the lists show. The body is about 95% of a response, so it is left out here.
        private const val LIST_FIELDS = "headline,trailText,thumbnail,lastModified"
    }
}
