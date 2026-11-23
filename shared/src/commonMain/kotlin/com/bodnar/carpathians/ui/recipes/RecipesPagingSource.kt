package com.bodnar.carpathians.ui.recipes

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.recipes.GetRecipesPageUseCase
import com.bodnar.carpathians.domain.recipes.Recipe

class RecipesLoadException(val error: AuthError) : Exception(error.name)

class RecipesPagingSource(
    private val getRecipesPage: GetRecipesPageUseCase,
) : PagingSource<Int, Recipe>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Recipe> {
        val offset = params.key ?: 0
        return when (val result = getRecipesPage(limit = params.loadSize, offset = offset)) {
            is AuthResult.Success -> {
                val page = result.data
                val nextOffset = offset + page.items.size
                LoadResult.Page(
                    data = page.items,
                    prevKey = if (offset == 0) null else (offset - params.loadSize).coerceAtLeast(0),
                    nextKey = if (page.items.isEmpty() || nextOffset >= page.total) null else nextOffset,
                )
            }

            is AuthResult.Failure -> LoadResult.Error(RecipesLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Recipe>): Int? {
        val anchor = state.anchorPosition ?: return null
        val closest = state.closestPageToPosition(anchor) ?: return null
        return closest.prevKey?.plus(state.config.pageSize)
            ?: closest.nextKey?.minus(state.config.pageSize)
    }
}
