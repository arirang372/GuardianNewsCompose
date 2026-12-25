package com.john.guardian.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.john.guardian.data.GuardianNewsRepository
import com.john.guardian.models.Article
import com.john.guardian.ui.article.NewsArticlesDestination
import kotlinx.coroutines.flow.Flow

class NewsArticlesViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: GuardianNewsRepository
) : ViewModel() {
    val sectionName: String = checkNotNull(savedStateHandle[NewsArticlesDestination.section])
    private val articleType: String =
        checkNotNull(savedStateHandle[NewsArticlesDestination.articleType])

    val articles: Flow<PagingData<Article>> =
        repository.getSectionNewsArticle(sectionName, articleType).cachedIn(viewModelScope)

    fun onArticleOpened(article: Article) = repository.rememberOpenedArticle(article)
}
