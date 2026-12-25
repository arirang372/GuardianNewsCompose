package com.john.guardian.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.john.guardian.models.Article
import com.john.guardian.models.Section
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.ConcurrentHashMap

class GuardianNewsRepository(private val service: GuardianNewsService) {

    // Articles that were opened, so the article screen can show them before its body is loaded.
    private val openedArticles = ConcurrentHashMap<String, Article>()

    suspend fun getSections(): GuardianServiceResponse<Section> {
        return service.getSections()
    }

    suspend fun getArticles(
        sectionId: String,
        articleType: String = ""
    ): GuardianServiceResponseResult<List<Article>> {
        val serviceResponse = service.getArticles(sectionId, 1, 10, articleType)
        val articles: List<Article> = serviceResponse.response.results
        articles.forEach { article ->
            article.mostViewed = serviceResponse.response.mostViewed
        }
        return GuardianServiceResponseResult.success(articles)
    }

    fun rememberOpenedArticle(article: Article) {
        article.resourceName?.let { openedArticles[it] = article }
    }

    fun getOpenedArticle(articleId: String): Article? = openedArticles[articleId]

    /** Article lists are loaded without the (large) body, so it is fetched when one is opened. */
    suspend fun getArticleWithBody(articleId: String): Article? {
        return service.getArticle(articleId).response.content
    }

    fun getSectionNewsArticle(
        sectionName: String,
        pageType: String
    ): Flow<PagingData<Article>> {
        return Pager(
            config = PagingConfig(enablePlaceholders = false, pageSize = DEFAULT_PAGE_SIZE),
            pagingSourceFactory = {
                GuardianNewsPagingSource(service, sectionName, pageType)
            }
        ).flow
    }

    companion object {
        const val DEFAULT_PAGE_SIZE = 5
    }
}
