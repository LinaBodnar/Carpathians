package com.bodnar.carpathians

import androidx.paging.PagingSource
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.peaks.GetPeaksPageUseCase
import com.bodnar.carpathians.ui.peaks.PeaksLoadException
import com.bodnar.carpathians.ui.peaks.PeaksPagingSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class PeaksPagingSourceTest {

    private fun source(repo: FakePeaksRepository = FakePeaksRepository()) =
        PeaksPagingSource(GetPeaksPageUseCase(repo))

    private fun refresh(size: Int) =
        PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = size, placeholdersEnabled = false)

    private fun append(key: Int, size: Int) =
        PagingSource.LoadParams.Append(key = key, loadSize = size, placeholdersEnabled = false)

    @Test
    fun firstPageHasItemsAndNextKey() = runTest {
        val result = source().load(refresh(10))
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(result)
        assertEquals(10, page.data.size)
        assertNull(page.prevKey)
        assertEquals(10, page.nextKey)
    }

    @Test
    fun lastPageHasNullNextKey() = runTest {
        val result = source().load(append(key = 20, size = 10))
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(result)
        assertEquals(5, page.data.size)
        assertNull(page.nextKey)
    }

    @Test
    fun failureBecomesLoadResultError() = runTest {
        val repo = FakePeaksRepository(failWith = AuthError.Network)
        val result = source(repo).load(refresh(10))
        val error = assertIs<PagingSource.LoadResult.Error<Int, *>>(result)
        assertEquals(AuthError.Network, (error.throwable as PeaksLoadException).error)
    }
}
