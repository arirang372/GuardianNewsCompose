package com.john.guardian.viewmodels

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.john.guardian.data.GuardianNewsRepository
import com.john.guardian.data.NewsDashboardState
import com.john.guardian.models.Article
import com.john.guardian.models.Section
import com.john.guardian.ui.section.NewsDashboardDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * Loads news sections a few at a time, in order, instead of fetching the articles of every
 * section up front. The Guardian API has 80+ sections and allows 60 requests per minute.
 */
class NewsDashboardViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: GuardianNewsRepository
) : ViewModel() {
    private val articleType: String =
        checkNotNull(savedStateHandle[NewsDashboardDestination.articleType])
    private val _dashboardState = MutableStateFlow(NewsDashboardState())
    val dashboardState: StateFlow<NewsDashboardState> = _dashboardState

    private var pending: ArrayDeque<Section>? = null
    private var loadJob: Job? = null

    init {
        loadMoreSections()
    }

    fun onArticleOpened(article: Article) = repository.rememberOpenedArticle(article)

    fun loadMoreSections() {
        if (loadJob?.isActive == true || pending?.isEmpty() == true) return
        loadJob = viewModelScope.launch {
            _dashboardState.update { it.copy(isLoading = true, error = null) }
            var error: String? = null
            try {
                loadNextSections()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Sections that are already shown stay; scrolling retries the rest.
                Log.w("Sections", "Could not load sections", exception)
                error = exception.toString()
            }
            _dashboardState.update { it.copy(isLoading = false, error = error) }
        }
    }

    private suspend fun loadNextSections() {
        val queue = pending
            ?: ArrayDeque(repository.getSections().response.results).also { pending = it }
        val target = _dashboardState.value.sections.size + MIN_NEW_SECTIONS
        while (queue.isNotEmpty() && _dashboardState.value.sections.size < target) {
            val batch = queue.take(BATCH_SIZE)
            val results = batch.map { section ->
                viewModelScope.async { runCatching { loadArticles(section) } }
            }.awaitAll()

            // Sections before the first failure are done; the rest are retried later, in order.
            val failedAt = results.indexOfFirst { it.isFailure }
            val done = if (failedAt == -1) batch.size else failedAt
            repeat(done) { queue.removeFirst() }
            val newSections = batch.take(done).filter { !it.articles.isNullOrEmpty() }
            _dashboardState.update { it.copy(sections = it.sections + newSections) }
            results.firstOrNull { it.isFailure }?.getOrThrow()
        }
    }

    private suspend fun loadArticles(section: Section) {
        val name = section.sectionName ?: return
        try {
            section.articles = repository.getArticles(name, articleType).data
        } catch (exception: HttpException) {
            // Some listed sections don't exist (404): skip those. Rate limiting and server
            // errors are temporary, so let them be retried.
            if (exception.code() == 429 || exception.code() >= 500) throw exception
        }
    }

    companion object {
        private const val BATCH_SIZE = 6
        private const val MIN_NEW_SECTIONS = 4
    }
}
