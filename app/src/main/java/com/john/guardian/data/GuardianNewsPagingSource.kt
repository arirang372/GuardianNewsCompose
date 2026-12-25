package com.john.guardian.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.john.guardian.data.GuardianNewsRepository.Companion.DEFAULT_PAGE_SIZE
import com.john.guardian.models.Article

private const val STARTING_PAGE_INDEX = 1

class GuardianNewsPagingSource(
    private val service: GuardianNewsService,
    private val sectionName: String,
    private val pageType: String,
) : PagingSource<Int, Article>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: STARTING_PAGE_INDEX
        return try {
            val response =
                service.getArticles(sectionName, page, DEFAULT_PAGE_SIZE, pageType).response
            response.results.forEach { it.mostViewed = response.mostViewed }
            LoadResult.Page(
                data = response.results,
                prevKey = if (page == STARTING_PAGE_INDEX) null else page - 1,
                nextKey = if (page >= response.pages) null else page + 1
            )
        } catch (exception: Exception) {
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Article>): Int? {
        return state.anchorPosition?.let {
            state.closestPageToPosition(it)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(it)?.nextKey?.minus(1)
        }
    }
}
