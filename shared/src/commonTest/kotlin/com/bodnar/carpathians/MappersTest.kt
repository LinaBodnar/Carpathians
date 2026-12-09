package com.bodnar.carpathians

import com.bodnar.carpathians.data.auth.remote.UserDto
import com.bodnar.carpathians.data.auth.remote.toUser
import kotlin.test.Test
import kotlin.test.assertEquals

class MappersTest {

    @Test
    fun displayNameIsSplitIntoFirstAndLastName() {
        val user = UserDto(
            id = "a1",
            userName = "admin",
            email = "admin@carpathians.ua",
            displayName = "Ліна Боднар",
            roles = listOf("Admin"),
        ).toUser()

        assertEquals("a1", user.id)
        assertEquals("admin", user.username)
        assertEquals("Ліна", user.firstName)
        assertEquals("Боднар", user.lastName)
        assertEquals("admin@carpathians.ua", user.email)
    }

    @Test
    fun missingDisplayNameFallsBackToUserName() {
        val user = UserDto(id = "7", userName = "lina", displayName = null).toUser()

        assertEquals("lina", user.firstName)
        assertEquals("", user.lastName)
    }

    @Test
    fun displayNameIsTrimmed() {
        val user = UserDto(id = "7", userName = "lina", displayName = "   Адмін   ").toUser()

        assertEquals("Адмін", user.firstName)
        assertEquals("", user.lastName)
    }

    @Test
    fun onlyFirstSpaceSeparatesFirstAndLastName() {
        val user = UserDto(id = "7", userName = "lina", displayName = "Іван Петро Сидір").toUser()

        assertEquals("Іван", user.firstName)
        assertEquals("Петро Сидір", user.lastName)
    }
}
