package com.bodnar.carpathians

import androidx.paging.PagingSource
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.recipes.GetRecipesPageUseCase
import com.bodnar.carpathians.ui.recipes.RecipesLoadException
import com.bodnar.carpathians.ui.recipes.RecipesPagingSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class RecipesPagingSourceTest {

    private fun source(repo: FakeRecipesRepository = FakeRecipesRepository()) =
        RecipesPagingSource(GetRecipesPageUseCase(repo))

    private fun refresh(size: Int) =
        PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = size, placeholdersEnabled = false)

    private fun append(key: Int, size: Int) =
        PagingSource.LoadParams.Append(key = key, loadSize = size, placeholdersEnabled = false)

    @Test
    fun firstPageHasItemsAndNextKey() = runTest {
        // 25 рецептів у фейку, беремо 10
        val result = source().load(refresh(10))
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(result)
        assertEquals(10, page.data.size)
        assertNull(page.prevKey)
        assertEquals(10, page.nextKey)
    }

    @Test
    fun lastPageHasNullNextKey() = runTest {
        // offset 20, лишилось 5 з 25 -> даних більше немає
        val result = source().load(append(key = 20, size = 10))
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(result)
        assertEquals(5, page.data.size)
        assertNull(page.nextKey)
    }

    @Test
    fun failureBecomesLoadResultError() = runTest {
        val repo = FakeRecipesRepository(failWith = AuthError.Network)
        val result = source(repo).load(refresh(10))
        val error = assertIs<PagingSource.LoadResult.Error<Int, *>>(result)
        assertEquals(AuthError.Network, (error.throwable as RecipesLoadException).error)
    }
}
