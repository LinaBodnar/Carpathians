package com.bodnar.carpathians.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bodnar.carpathians.domain.recipes.GetRecipesPageUseCase
import com.bodnar.carpathians.domain.recipes.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecipesViewModel(
    getRecipesPage: GetRecipesPageUseCase,
) : ViewModel() {

    val recipes: Flow<PagingData<Recipe>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE * 2,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { RecipesPagingSource(getRecipesPage) },
    ).flow.cachedIn(viewModelScope)

    private val _selected = MutableStateFlow<Recipe?>(null)
    val selected: StateFlow<Recipe?> = _selected.asStateFlow()

    fun select(recipe: Recipe?) {
        _selected.value = recipe
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
