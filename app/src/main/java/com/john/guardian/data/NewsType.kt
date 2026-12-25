package com.john.guardian.data


/** [apiType] is the value of the API's "type" parameter. */
enum class NewsType(val apiType: String) {
    Article("article"), LiveBlog("liveblog")
}
