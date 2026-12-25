package com.john.guardian.ui.article

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.john.guardian.AppViewModelProvider
import com.john.guardian.R
import com.john.guardian.TOOLBAR_HEIGHT
import com.john.guardian.models.Article
import com.john.guardian.ui.components.ArticleImage
import com.john.guardian.ui.components.BackButton
import com.john.guardian.ui.section.ErrorMessage
import com.john.guardian.ui.section.LoadingIndicator
import com.john.guardian.ui.theme.DarkSurface
import com.john.guardian.ui.theme.DarkToolbar
import com.john.guardian.viewmodels.NewsArticlesViewModel

object NewsArticlesDestination {
    const val route = "articles"
    const val section = "section"
    const val articleType = "articleType"
    const val routeWithArgs = "$route/{$section}?$articleType={$articleType}"
}

@Composable
fun NewsArticlesScreen(
    navigateToArticle: (Article) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewsArticlesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val articles = viewModel.articles.collectAsLazyPagingItems()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // The list scrolls behind the toolbar.
        LazyColumn(
            contentPadding = PaddingValues(top = 72.dp),
            modifier = Modifier
                .testTag(stringResource(id = R.string.articles_screen))
                .fillMaxSize()
        ) {
            items(count = articles.itemCount) { index ->
                articles[index]?.let { article ->
                    NewsArticle(
                        article = article,
                        onClick = {
                            viewModel.onArticleOpened(article)
                            navigateToArticle(article)
                        }
                    )
                }
            }
        }

        SectionToolbar(title = viewModel.sectionName, navigateBack = navigateBack)

        if (articles.itemCount == 0) {
            when (val refresh = articles.loadState.refresh) {
                is LoadState.Loading ->
                    LoadingIndicator(modifier = Modifier.align(Alignment.Center))

                is LoadState.Error -> ErrorMessage(
                    error = refresh.error.toString(),
                    modifier = Modifier.align(Alignment.Center)
                )

                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun SectionToolbar(title: String, navigateBack: () -> Unit) {
    // Raised surfaces are lighter in night mode.
    val surface = MaterialTheme.colorScheme.surface
    val background = if (surface == DarkSurface) DarkToolbar else surface
    Box(
        modifier = Modifier
            .shadow(4.dp)
            .background(background)
            .fillMaxWidth()
            .height(TOOLBAR_HEIGHT)
    ) {
        BackButton(onClick = navigateBack)
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 72.dp)
        )
    }
}

@Composable
private fun NewsArticle(article: Article, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 15.dp, top = 15.dp, end = 15.dp)
    ) {
        ArticleImage(
            article = article,
            contentDescription = stringResource(id = R.string.article_list_item_image),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shadow(8.dp, RoundedCornerShape(8.dp))
                .background(
                    if (MaterialTheme.colorScheme.surface == DarkSurface) DarkToolbar else Color.White
                )
        )
        Text(
            text = article.webTitle.orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 15.dp)
        )
        Text(
            text = stringResource(
                id = R.string.updated,
                article.fields?.lastModifiedFormatted().orEmpty()
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
