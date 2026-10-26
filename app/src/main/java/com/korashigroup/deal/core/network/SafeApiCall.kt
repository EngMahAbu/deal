package com.korashigroup.deal.core.network

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import retrofit2.HttpException

/** Runs one Retrofit call and maps every failure to [DataError] in one place. */
suspend fun <T> safeApiCall(json: Json, call: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.Failure(e.toDataError(json))
} catch (_: IOException) {
    ApiResult.Failure(DataError.Network)
} catch (_: SerializationException) {
    ApiResult.Failure(DataError.Unknown)
}

internal fun HttpException.toDataError(json: Json): DataError {
    val body = response()?.errorBody()?.string().orEmpty()
    val parsed = ErrorBodyParser.parse(json, body)
    return when (val status = code()) {
        401 -> DataError.Unauthorized
        404 -> DataError.NotFound(parsed.message)
        400, 409, 422 -> DataError.Validation(parsed.fieldErrors, parsed.message)
        else -> DataError.Server(status, parsed.message)
    }
}

internal data class ParsedErrorBody(
    val message: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap()
)

/**
 * The live API answers errors with `{"message": "...", "errors": ["Field: text", ...]}` (checked 2026-10-26).
 * ASP.NET ProblemDetails (`{"title": "...", "errors": {"Field": ["text"]}}`) is accepted too, in case some
 * endpoints still use it.
 */
internal object ErrorBodyParser {
    private const val NO_FIELD = ""

    fun parse(json: Json, body: String): ParsedErrorBody {
        if (body.isBlank()) return ParsedErrorBody()
        val root =
            runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
                ?: return ParsedErrorBody()
        val message = root.string("message") ?: root.string("detail") ?: root.string("title")
        return ParsedErrorBody(message = message, fieldErrors = fieldErrors(root["errors"]))
    }

    private fun fieldErrors(errors: JsonElement?): Map<String, List<String>> = when (errors) {
        is JsonArray ->
            errors
                .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                .map(::splitFieldMessage)
                .groupBy({ it.first }, { it.second })

        is JsonObject -> errors.mapValues { (_, value) ->
            when (value) {
                is JsonArray -> value.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                is JsonPrimitive -> listOfNotNull(value.contentOrNull)
                else -> emptyList()
            }
        }

        else -> emptyMap()
    }

    private fun splitFieldMessage(raw: String): Pair<String, String> {
        val separator = raw.indexOf(": ")
        return if (separator > 0 && raw.substring(0, separator).none(Char::isWhitespace)) {
            raw.substring(0, separator) to raw.substring(separator + 2)
        } else {
            NO_FIELD to raw
        }
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull
}
