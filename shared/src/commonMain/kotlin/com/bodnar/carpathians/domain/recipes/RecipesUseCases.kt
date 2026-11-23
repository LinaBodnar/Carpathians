package com.bodnar.carpathians.domain.recipes

import com.bodnar.carpathians.domain.auth.AuthResult

class GetRecipesPageUseCase(private val repository: RecipesRepository) {
    suspend operator fun invoke(limit: Int, offset: Int): AuthResult<RecipesPage> =
        repository.getRecipes(limit = limit, offset = offset)
}
