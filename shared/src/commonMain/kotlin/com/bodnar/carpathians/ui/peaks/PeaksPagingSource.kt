package com.bodnar.carpathians.ui.peaks

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.peaks.GetPeaksPageUseCase
import com.bodnar.carpathians.domain.peaks.Peak

class PeaksLoadException(val error: AuthError) : Exception(error.name)

class PeaksPagingSource(
    private val getPeaksPage: GetPeaksPageUseCase,
) : PagingSource<Int, Peak>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Peak> {
        val offset = params.key ?: 0
        return when (val result = getPeaksPage(limit = params.loadSize, offset = offset)) {
            is AuthResult.Success -> {
                val page = result.data
                val nextOffset = offset + page.items.size
                LoadResult.Page(
                    data = page.items,
                    prevKey = if (offset == 0) null else (offset - params.loadSize).coerceAtLeast(0),
                    nextKey = if (page.items.isEmpty() || nextOffset >= page.total) null else nextOffset,
                )
            }

            is AuthResult.Failure -> LoadResult.Error(PeaksLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Peak>): Int? {
        val anchor = state.anchorPosition ?: return null
        val closest = state.closestPageToPosition(anchor) ?: return null
        return closest.prevKey?.plus(state.config.pageSize)
            ?: closest.nextKey?.minus(state.config.pageSize)
    }
}
