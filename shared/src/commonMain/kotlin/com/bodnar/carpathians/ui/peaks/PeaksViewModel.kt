package com.bodnar.carpathians.ui.peaks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bodnar.carpathians.domain.peaks.GetPeaksPageUseCase
import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PeaksViewModel(
    getPeaksPage: GetPeaksPageUseCase,
) : ViewModel() {

    val peaks: Flow<PagingData<Peak>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE * 2,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { PeaksPagingSource(getPeaksPage) },
    ).flow.cachedIn(viewModelScope)

    private val _selected = MutableStateFlow<Peak?>(null)
    val selected: StateFlow<Peak?> = _selected.asStateFlow()

    fun select(peak: Peak?) {
        _selected.value = peak
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
