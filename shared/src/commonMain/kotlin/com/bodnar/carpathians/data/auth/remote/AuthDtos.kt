package com.bodnar.carpathians.data.auth.remote

import com.bodnar.carpathians.domain.auth.AuthTokens
import com.bodnar.carpathians.domain.auth.User
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val login: String,
    val password: String,
)

@Serializable
data class TokenResponseDto(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresAt: String = "",
    val expiresIn: Int = 0,
    val user: UserDto,
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String,
)

@Serializable
data class RegisterRequestDto(
    val userName: String,
    val email: String,
    val password: String,
    val displayName: String? = null,
)

@Serializable
data class RegisterResponseDto(
    val userId: String,
    val userName: String,
    val email: String = "",
    val emailConfirmationRequired: Boolean = false,
)

@Serializable
data class UserDto(
    val id: String,
    val userName: String,
    val email: String = "",
    val displayName: String? = null,
    val roles: List<String> = emptyList(),
)

data class AuthSession(
    val user: User,
    val tokens: AuthTokens,
)

fun UserDto.toUser(): User {
    val display = (displayName ?: userName).trim()
    return User(
        id = id,
        username = userName,
        firstName = display.substringBefore(' '),
        lastName = display.substringAfter(' ', ""),
        email = email,
    )
}
