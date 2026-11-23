package com.bodnar.carpathians.domain.recipes

import com.bodnar.carpathians.domain.auth.AuthResult

interface RecipesRepository {
    suspend fun getRecipes(limit: Int, offset: Int): AuthResult<RecipesPage>
}
