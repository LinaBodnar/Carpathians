package com.bodnar.carpathians.data.recipes.remote

import com.bodnar.carpathians.domain.recipes.Recipe
import com.bodnar.carpathians.domain.recipes.RecipesPage
import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto> = emptyList(),
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0,
)

@Serializable
data class RecipeDto(
    val id: Int,
    val name: String = "",
    val image: String = "",
    val cuisine: String = "",
    val difficulty: String = "",
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 0,
    val caloriesPerServing: Int = 0,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val tags: List<String> = emptyList(),
    val mealType: List<String> = emptyList(),
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
)

fun RecipeDto.toDomain() = Recipe(
    id = id,
    name = name,
    image = image,
    cuisine = cuisine,
    difficulty = difficulty,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    caloriesPerServing = caloriesPerServing,
    rating = rating,
    reviewCount = reviewCount,
    tags = tags,
    mealType = mealType,
    ingredients = ingredients,
    instructions = instructions,
)

fun RecipesResponseDto.toDomain() = RecipesPage(
    items = recipes.map { it.toDomain() },
    total = total,
)
