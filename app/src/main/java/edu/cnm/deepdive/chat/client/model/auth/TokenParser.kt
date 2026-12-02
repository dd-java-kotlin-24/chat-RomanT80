package edu.cnm.deepdive.chat.client.model.auth

interface TokenParser {

    fun extractSubject(token: String): String

    fun isExpired(token: String): Boolean

    fun extractName(token: String): String


}