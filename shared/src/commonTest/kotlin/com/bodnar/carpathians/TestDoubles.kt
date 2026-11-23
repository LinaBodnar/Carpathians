package com.bodnar.carpathians

import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthRepository
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.auth.AuthTokens
import com.bodnar.carpathians.domain.auth.TokenStorage
import com.bodnar.carpathians.domain.auth.SignUpData
import com.bodnar.carpathians.domain.auth.User
import com.bodnar.carpathians.domain.recipes.Recipe
import com.bodnar.carpathians.domain.recipes.RecipesPage
import com.bodnar.carpathians.domain.recipes.RecipesRepository
import kotlinx.coroutines.flow.MutableSharedFlow

class InMemoryTokenStorage(var tokens: AuthTokens? = null) : TokenStorage {
    override suspend fun getTokens(): AuthTokens? = tokens
    override suspend fun saveTokens(tokens: AuthTokens) {
        this.tokens = tokens
    }

    override suspend fun clear() {
        tokens = null
    }
}

val testUser = User(1, "emilys", "Emily", "Johnson", "emily.johnson@x.dummyjson.com")

class FakeAuthRepository(
    var loginResult: AuthResult<User> = AuthResult.Success(testUser),
    var loggedIn: Boolean = false,
) : AuthRepository {
    var lastLogin: Pair<String, String>? = null
    var lastRegistration: SignUpData? = null
    override val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override suspend fun login(username: String, password: String): AuthResult<User> {
        lastLogin = username to password
        if (loginResult is AuthResult.Success) loggedIn = true
        return loginResult
    }

    override suspend fun register(data: SignUpData): AuthResult<User> {
        lastRegistration = data
        return AuthResult.Success(testUser.copy(id = 209, username = data.username, email = data.email))
    }

    override suspend fun getCurrentUser(): AuthResult<User> =
        if (loggedIn) AuthResult.Success(testUser) else AuthResult.Failure(AuthError.SessionExpired)

    override suspend fun isLoggedIn(): Boolean = loggedIn

    override suspend fun logout() {
        loggedIn = false
    }
}

val testRecipes: List<Recipe> = (1..25).map { i ->
    Recipe(
        id = i,
        name = "Recipe $i",
        image = "",
        cuisine = "Italian",
        difficulty = "Easy",
        prepTimeMinutes = 5,
        cookTimeMinutes = 10,
        servings = 2,
        caloriesPerServing = 300,
        rating = 4.5,
        reviewCount = 10,
        tags = listOf("tag"),
        mealType = listOf("Dinner"),
        ingredients = listOf("Ingredient A", "Ingredient B"),
        instructions = listOf("Step one", "Step two"),
    )
}

class FakeRecipesRepository(
    private val all: List<Recipe> = testRecipes,
    var failWith: AuthError? = null,
) : RecipesRepository {
    override suspend fun getRecipes(limit: Int, offset: Int): AuthResult<RecipesPage> {
        failWith?.let { return AuthResult.Failure(it) }
        val slice = all.drop(offset).take(limit)
        return AuthResult.Success(RecipesPage(items = slice, total = all.size))
    }
}
