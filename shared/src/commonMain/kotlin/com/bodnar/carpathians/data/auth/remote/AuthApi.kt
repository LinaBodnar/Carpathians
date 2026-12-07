package com.bodnar.carpathians.data.auth.remote

import com.bodnar.carpathians.domain.auth.AuthTokens
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.setCookie

class AuthApi(private val client: HttpClient) {

    suspend fun login(login: String, password: String): AuthSession {
        val response = client.post(LOGIN_PATH) {
            setBody(LoginRequestDto(login, password))
        }
        return response.toAuthSession()
    }

    suspend fun register(request: RegisterRequestDto): RegisterResponseDto =
        client.post(REGISTER_PATH) { setBody(request) }.body()

    suspend fun currentUser(userId: String): UserDto =
        client.get("$USERS_PATH/$userId").body()

    companion object {
        const val LOGIN_PATH = "auth/login"
        const val REFRESH_PATH = "auth/refresh-token"
        const val REGISTER_PATH = "auth/register"
        const val USERS_PATH = "users"
        const val REFRESH_COOKIE = "refreshToken"
    }
}

suspend fun HttpResponse.toAuthSession(): AuthSession {
    val dto = body<TokenResponseDto>()
    val refreshToken = refreshCookie().orEmpty()
    return AuthSession(dto.user.toUser(), AuthTokens(dto.accessToken, refreshToken))
}

fun HttpResponse.refreshCookie(): String? =
    setCookie().firstOrNull { it.name == AuthApi.REFRESH_COOKIE }?.value
