package com.john.guardian.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.john.guardian.R
import com.john.guardian.data.NewsType
import com.john.guardian.ui.section.NewsDashboardDestination

/** A bottom navigation tab. Each one is a navigation graph with its own back stack. */
enum class NewsTab(
    val route: String,
    val newsType: NewsType,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int
) {
    Home("home", NewsType.Article, R.string.menu_home, R.drawable.ic_home),
    Live("live", NewsType.LiveBlog, R.string.live, R.drawable.ic_live);

    val dashboardRoute = "$route/${NewsDashboardDestination.route}"
}
