package com.john.guardian.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.john.guardian.models.Article

@Composable
fun ArticleImage(
    article: Article?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    AsyncImage(
        modifier = modifier,
        model = ImageRequest.Builder(context = LocalContext.current)
            .data(article?.fields?.thumbnail?.ifEmpty { null })
            .crossfade(200)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale
    )
}
