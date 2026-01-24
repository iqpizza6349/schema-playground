package io.iqpizza6349.schemaplayground.app.interfaces

class PaginatedResult(
    val contents: List<PaginatedRow>,
    val totalPages: Int,
    val totalCount: Long,
    val isFirst: Boolean,
    val isLast: Boolean,
    val page: Int,
    val size: Int,
    val isEmpty: Boolean
)
