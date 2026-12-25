package com.john.guardian.viewmodels

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.john.guardian.data.GuardianNewsRepository
import com.john.guardian.models.Article
import com.john.guardian.ui.article.SingleArticleScreenDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SingleArticleState(
    val article: Article? = null,
    val body: String? = null,
    val loadFailed: Boolean = false
)

class SingleArticleViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: GuardianNewsRepository
) : ViewModel() {
    private val articleId: String =
        checkNotNull(savedStateHandle[SingleArticleScreenDestination.articleId])
    private val _state =
        MutableStateFlow(SingleArticleState(article = repository.getOpenedArticle(articleId)))
    val state: StateFlow<SingleArticleState> = _state

    init {
        viewModelScope.launch {
            try {
                val loaded = repository.getArticleWithBody(articleId)
                _state.update {
                    it.copy(article = it.article ?: loaded, body = loaded?.fields?.body)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("Article", "Could not load article body", exception)
                _state.update { it.copy(loadFailed = true) }
            }
        }
    }

    fun onArticleOpened(article: Article) = repository.rememberOpenedArticle(article)
}
