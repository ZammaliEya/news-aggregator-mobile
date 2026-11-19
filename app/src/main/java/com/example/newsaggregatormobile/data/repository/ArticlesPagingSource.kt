package com.example.newsaggregatormobile.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.remote.api.ArticlesApi
import kotlinx.coroutines.CancellationException

class ArticlesPagingSource(private val api: ArticlesApi) : PagingSource<Int, Article>() {

    override fun getRefreshKey(state: PagingState<Int, Article>): Int? =
        state.anchorPosition?.let { pos ->
            state.closestPageToPosition(pos)?.let { it.prevKey?.plus(1) ?: it.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: 0
        return try {
            val response = api.getFeed(page, params.loadSize)
            val articles = response.safeItems
            LoadResult.Page(
                data = articles,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (response.isLast || articles.isEmpty()) null else page + 1
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}