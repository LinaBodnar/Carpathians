package com.bodnar.carpathians

import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthRepository
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.auth.AuthTokens
import com.bodnar.carpathians.domain.auth.TokenStorage
import com.bodnar.carpathians.domain.auth.SignUpData
import com.bodnar.carpathians.domain.auth.User
import com.bodnar.carpathians.domain.peaks.Peak
import com.bodnar.carpathians.domain.peaks.PeaksPage
import com.bodnar.carpathians.domain.peaks.PeaksRepository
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

val testUser = User("1", "emilys", "Emily", "Johnson", "emily.johnson@x.dummyjson.com")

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
        return AuthResult.Success(testUser.copy(id = "209", username = data.username, email = data.email))
    }

    override suspend fun getCurrentUser(): AuthResult<User> =
        if (loggedIn) AuthResult.Success(testUser) else AuthResult.Failure(AuthError.SessionExpired)

    override suspend fun isLoggedIn(): Boolean = loggedIn

    override suspend fun logout() {
        loggedIn = false
    }
}

val testPeaks: List<Peak> = (1..25).map { i ->
    Peak(
        id = i,
        name = "Peak $i",
        range = "Чорногора",
        region = "Івано-Франківська",
        heightMeters = 2000,
        difficulty = "hard",
        routeLengthKm = 8.0,
        ascentHours = 3.5,
        bestSeason = "червень – вересень",
        description = "Тестовий опис вершини.",
        highlights = listOf("Особливість A", "Особливість B"),
        nearbyTrails = listOf("Маршрут A", "Маршрут B"),
    )
}

class FakePeaksRepository(
    private val all: List<Peak> = testPeaks,
    var failWith: AuthError? = null,
) : PeaksRepository {
    override suspend fun getPeaks(limit: Int, offset: Int): AuthResult<PeaksPage> {
        failWith?.let { return AuthResult.Failure(it) }
        val slice = all.drop(offset).take(limit)
        return AuthResult.Success(PeaksPage(items = slice, total = all.size))
    }
}
