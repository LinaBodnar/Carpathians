package com.bodnar.carpathians.data.recipes.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class RecipesApi(private val client: HttpClient) {

    suspend fun getRecipes(limit: Int, skip: Int): RecipesResponseDto =
        client.get(RECIPES_PATH) {
            parameter("limit", limit)
            parameter("skip", skip)
        }.body()

    private companion object {
        const val RECIPES_PATH = "auth/recipes"
    }
}
