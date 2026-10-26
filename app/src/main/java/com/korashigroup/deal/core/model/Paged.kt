package com.korashigroup.deal.core.model

data class Paged<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val totalPages: Int,
    val hasNext: Boolean
)
