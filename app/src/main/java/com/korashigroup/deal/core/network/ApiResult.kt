package com.korashigroup.deal.core.network

/** What every repository returns. Repositories never throw to the ViewModel (AGENTS.md section 4). */
sealed interface ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>

    data class Failure(val error: DataError) : ApiResult<Nothing>
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Failure -> this
}

inline fun <T> ApiResult<T>.onSuccess(action: (T) -> Unit): ApiResult<T> = apply {
    if (this is ApiResult.Success) action(data)
}

inline fun <T> ApiResult<T>.onFailure(action: (DataError) -> Unit): ApiResult<T> = apply {
    if (this is ApiResult.Failure) action(error)
}
