package edu.cnm.deepdive.chat.client.service.conversion

import com.squareup.moshi.FromJson
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlin.time.Instant

@Singleton
class InstantStringConverter @Inject constructor() {

    fun instantToString(value: Instant?): String? =
    value?.toString()

    @FromJson
    fun instantFromString(value: String?): Instant? =
    value?.let {Instant.parse(it)}
}