package com.bodnar.carpathians.domain.recipes

data class Recipe(
    val id: Int,
    val name: String,
    val image: String,
    val cuisine: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val rating: Double,
    val reviewCount: Int,
    val tags: List<String>,
    val mealType: List<String>,
    val ingredients: List<String>,
    val instructions: List<String>,
) {
    val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes
}

data class RecipesPage(
    val items: List<Recipe>,
    val total: Int,
)
