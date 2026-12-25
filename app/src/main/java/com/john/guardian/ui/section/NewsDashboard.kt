package com.john.guardian.ui.section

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.john.guardian.AppViewModelProvider
import com.john.guardian.DASHBOARD_TOP_BAR_HEIGHT
import com.john.guardian.R
import com.john.guardian.TOOLBAR_HEIGHT
import com.john.guardian.models.Article
import com.john.guardian.models.Section
import com.john.guardian.ui.components.ArticleImage
import com.john.guardian.ui.components.NightModeMenu
import com.john.guardian.ui.theme.NightMode
import com.john.guardian.viewmodels.NewsDashboardViewModel

private const val LOAD_MORE_THRESHOLD = 3

object NewsDashboardDestination {
    const val route = "sections"
    const val articleType = "articleType"
}

@Composable
fun NewsDashboardScreen(
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit,
    navigateToSection: (Section) -> Unit,
    navigateToArticle: (Article) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewsDashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.dashboardState.collectAsState()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val expandedHeightPx = with(density) { DASHBOARD_TOP_BAR_HEIGHT.toPx() }
    val collapsedHeightPx = with(density) { TOOLBAR_HEIGHT.toPx() }
    // The list lies behind the top bar, which shrinks as the list scrolls up under it.
    val topBarHeight by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                collapsedHeightPx
            } else {
                (expandedHeightPx - listState.firstVisibleItemScrollOffset)
                    .coerceAtLeast(collapsedHeightPx)
            }
        }
    }
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                    listState.firstVisibleItemScrollOffset > expandedHeightPx
        }
    }

    // Load the next sections shortly before the end of the list is reached.
    LaunchedEffect(listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            layout.totalItemsCount > 0 && listState.isScrollInProgress &&
                    lastVisible >= layout.totalItemsCount - LOAD_MORE_THRESHOLD
        }.collect { nearEnd -> if (nearEnd) viewModel.loadMoreSections() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = DASHBOARD_TOP_BAR_HEIGHT, bottom = 72.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.sections, key = { it.sectionName.orEmpty() }) { section ->
                NewsSection(
                    section = section,
                    onSectionClick = { navigateToSection(section) },
                    onArticleClick = { article ->
                        viewModel.onArticleOpened(article)
                        navigateToArticle(article)
                    }
                )
            }
        }

        DashboardTopBar(
            isScrolled = isScrolled,
            nightMode = nightMode,
            onNightModeSelected = onNightModeSelected,
            modifier = Modifier.height(with(density) { topBarHeight.toDp() })
        )

        val error = state.error
        if (state.sections.isEmpty()) {
            if (state.isLoading) {
                LoadingIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null) {
                ErrorMessage(error = error, modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun DashboardTopBar(
    isScrolled: Boolean,
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(if (isScrolled) 5.dp else 0.dp)
            .background(MaterialTheme.colorScheme.surface)
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TOOLBAR_HEIGHT)
        ) {
            Text(
                text = stringResource(id = R.string.app_name),
                style = if (isScrolled) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = if (isScrolled) 20.dp else 16.dp)
            )
            NightModeMenu(
                nightMode = nightMode,
                onNightModeSelected = onNightModeSelected,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
    )
}

@Composable
fun ErrorMessage(error: String, modifier: Modifier = Modifier) {
    Text(
        text = error,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(16.dp)
    )
}

/** A section's name with its articles in a row that scrolls sideways. */
@Composable
private fun NewsSection(
    section: Section,
    onSectionClick: () -> Unit,
    onArticleClick: (Article) -> Unit
) {
    Column(modifier = Modifier.padding(top = 15.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = section.titleCapitalize(section.sectionName.orEmpty()),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 15.dp, top = 15.dp)
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_forward_arrow),
                contentDescription = stringResource(id = R.string.section),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 15.dp)
                    .size(24.dp)
                    .clickable(onClick = onSectionClick)
            )
        }
        LazyRow(
            contentPadding = PaddingValues(top = 5.dp),
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(200.dp)
                .clipToBounds()
        ) {
            items(section.articles.orEmpty()) { article ->
                SectionArticle(article = article, onClick = { onArticleClick(article) })
            }
        }
    }
}

@Composable
private fun SectionArticle(article: Article, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(320.dp)
            .clickable(onClick = onClick)
            // The row cuts off tall articles instead of shrinking their image.
            .wrapContentHeight(align = Alignment.Top, unbounded = true)
            .padding(start = 15.dp)
    ) {
        Text(
            text = article.fields?.headline.orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!article.fields?.thumbnail.isNullOrEmpty()) {
            ArticleImage(
                article = article,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .padding(top = 15.dp)
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .shadow(8.dp, RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
    }
}
