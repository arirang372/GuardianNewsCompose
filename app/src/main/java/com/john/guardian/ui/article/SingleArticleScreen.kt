package com.john.guardian.ui.article

import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.john.guardian.ARTICLE_IMAGE_HEIGHT
import com.john.guardian.ARTICLE_TOP_BAR_HEIGHT
import com.john.guardian.AppViewModelProvider
import com.john.guardian.R
import com.john.guardian.TOOLBAR_HEIGHT
import com.john.guardian.models.Article
import com.john.guardian.ui.components.ArticleImage
import com.john.guardian.ui.components.BackButton
import com.john.guardian.viewmodels.SingleArticleViewModel

object SingleArticleScreenDestination {
    const val route = "article"
    const val articleId = "articleId"
    const val routeWithArgs = "$route?$articleId={$articleId}"
}

@Composable
fun SingleArticleScreen(
    navigateToArticle: (Article) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SingleArticleViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    LaunchedEffect(state.loadFailed) {
        if (state.loadFailed) {
            Toast.makeText(context, R.string.article_load_error, Toast.LENGTH_LONG).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // The article lies behind the top bar, which shrinks as the article scrolls up under it.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(ARTICLE_TOP_BAR_HEIGHT))
            state.article?.let { ArticleHeader(it) }
            state.body?.let { ArticleBody(it) }
            val mostViewed = state.article?.mostViewed.orEmpty()
            if (mostViewed.isNotEmpty()) {
                MostViewedArticles(
                    articles = mostViewed,
                    onArticleClick = { article ->
                        viewModel.onArticleOpened(article)
                        navigateToArticle(article)
                    }
                )
            }
        }
        ArticleTopBar(
            article = state.article,
            scrollOffset = scrollState.value,
            navigateBack = navigateBack
        )
    }
}

/** The article's image, which collapses into a toolbar. The title shrinks along with it. */
@Composable
private fun ArticleTopBar(
    article: Article?,
    scrollOffset: Int,
    navigateBack: () -> Unit
) {
    val density = LocalDensity.current
    val expandedHeight = with(density) { ARTICLE_TOP_BAR_HEIGHT.toPx() }
    val collapsedHeight = with(density) { TOOLBAR_HEIGHT.toPx() }
    val height = (expandedHeight - scrollOffset).coerceAtLeast(collapsedHeight)
    val collapsedFraction = (expandedHeight - height) / (expandedHeight - collapsedHeight)
    val showScrim = height < collapsedHeight * 2
    val scrimAlpha by animateFloatAsState(
        targetValue = if (showScrim) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "scrim"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(with(density) { height.toDp() })
            .clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ArticleImage(
            article = article,
            contentDescription = stringResource(id = R.string.article_list_item_image),
            modifier = Modifier
                .fillMaxSize()
                .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                .height(ARTICLE_IMAGE_HEIGHT)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAlpha }
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(
            text = article?.sectionNameChild.orEmpty(),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            maxLines = 1,
            modifier = Modifier.graphicsLayer {
                val scale = lerp(1f, COLLAPSED_TITLE_SCALE, collapsedFraction)
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = scale
                scaleY = scale
                translationX = lerp(32.dp.toPx(), 60.dp.toPx(), collapsedFraction)
                val expandedY = expandedHeight - 24.dp.toPx() - size.height
                val collapsedY = (collapsedHeight - size.height * COLLAPSED_TITLE_SCALE) / 2
                translationY = lerp(expandedY, collapsedY, collapsedFraction)
            }
        )
        BackButton(onClick = navigateBack)
    }
}

@Composable
private fun ArticleHeader(article: Article) {
    Column(modifier = Modifier.padding(start = 5.dp)) {
        Text(
            text = article.webTitle.orEmpty(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = article.fields?.trailText.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 12.dp)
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

@Composable
private fun ArticleBody(body: String) {
    AndroidView(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            // Keeps the web view from painting over the title above it.
            .clipToBounds(),
        factory = {
            WebView(it).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                // Unlike loadData(), this doesn't cut the text off at a '#'.
                loadDataWithBaseURL(null, body, "text/html", "UTF-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}

@Composable
private fun MostViewedArticles(articles: List<Article>, onArticleClick: (Article) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
    ) {
        Text(
            text = stringResource(id = R.string.most_viewed),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyColumn(
            modifier = Modifier
                .padding(top = 24.dp)
                .fillMaxSize()
        ) {
            items(articles) { article ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                        .clickable { onArticleClick(article) }
                ) {
                    ArticleImage(
                        article = article,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = article.fields?.headline.orEmpty(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(start = 15.dp)
                            .width(200.dp)
                    )
                }
            }
        }
    }
}

private const val COLLAPSED_TITLE_SCALE = 16f / 34f

private fun lerp(start: Float, stop: Float, fraction: Float) = start + (stop - start) * fraction
