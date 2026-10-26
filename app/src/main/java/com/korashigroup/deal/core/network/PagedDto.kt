package com.korashigroup.deal.core.network

import com.korashigroup.deal.core.model.Paged
import kotlinx.serialization.Serializable

/** Swagger `Paged<T>`: offset pagination. */
@Serializable
data class PagedDto<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 0,
    val totalCount: Int = 0,
    val totalPages: Int = 0,
    val hasNext: Boolean = false
)

inline fun <T, R> PagedDto<T>.toDomain(transform: (T) -> R): Paged<R> = Paged(
    items = items.map(transform),
    page = page,
    pageSize = pageSize,
    totalCount = totalCount,
    totalPages = totalPages,
    hasNext = hasNext
)
