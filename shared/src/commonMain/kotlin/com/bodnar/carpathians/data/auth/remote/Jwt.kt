package com.bodnar.carpathians.data.auth.remote

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalEncodingApi::class)
fun jwtSubject(accessToken: String): String? {
    val parts = accessToken.split('.')
    if (parts.size < 2) return null
    return try {
        val payload = Base64.UrlSafe
            .withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
            .decode(parts[1])
            .decodeToString()
        AppJson.parseToJsonElement(payload).jsonObject["sub"]?.jsonPrimitive?.contentOrNull
    } catch (e: Exception) {
        null
    }
}
