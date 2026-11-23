package com.bodnar.carpathians.data.recipes

import com.bodnar.carpathians.data.recipes.remote.RecipesApi
import com.bodnar.carpathians.data.recipes.remote.toDomain
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.recipes.RecipesPage
import com.bodnar.carpathians.domain.recipes.RecipesRepository
import com.bodnar.carpathians.logging.AppLogger
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

class RecipesRepositoryImpl(
    private val api: RecipesApi,
) : RecipesRepository {

    private val log = AppLogger.withTag("RecipesRepository")

    override suspend fun getRecipes(limit: Int, offset: Int): AuthResult<RecipesPage> = try {
        val page = api.getRecipes(limit = limit, skip = offset).toDomain()
        log.i { "Loaded ${page.items.size} recipes at offset $offset of ${page.total}" }
        AuthResult.Success(page)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val error = e.toAuthError()
        log.w(e) { "Recipes request failed: $error" }
        AuthResult.Failure(error)
    }

    private fun Exception.toAuthError(): AuthError = when (this) {
        is ClientRequestException -> when (response.status) {
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> AuthError.SessionExpired
            else -> AuthError.Unknown
        }
        is ServerResponseException -> AuthError.Server
        is SerializationException -> AuthError.Unknown
        else -> AuthError.Network
    }
}
