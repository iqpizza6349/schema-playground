package io.iqpizza6349.schemaplayground.app.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort

class SuccessResponseFactory private constructor() {

    companion object {
        fun <T : Any?> of(
            result: T,
            requestContext: RequestContext,
            message: String = "Request was successfully processed"
        ) : SuccessResponse<T> {
            return SuccessResponse(result = result, requestContext = requestContext, message = message)
        }

        fun <T : PaginatedRow> of(
            pageResult: Page<T>,
            requestContext: RequestContext,
            page: Int = 0,
            size: Int = 10,
            message: String = "Request was successfully processed"
        ) : SuccessResponse<PaginatedResult> {
            val lastRowNumber = if (pageResult.isEmpty) {
                0
            } else {
                pageResult.lastRowNumber
            }

            val content = pageResult.content.apply { fillNumber(this, lastRowNumber) }

            return SuccessResponse(
                result = PaginatedResult(
                    contents = content,
                    totalPages = pageResult.totalPages,
                    totalCount = pageResult.totalElements,
                    isFirst = pageResult.isFirst,
                    isLast = pageResult.isLast,
                    page = page,
                    size = size,
                    isEmpty = pageResult.isEmpty,
                ),
                message = message,
                requestContext = requestContext
            )
        }

        fun <T : PaginatedRow> fillNumber(
            content: List<T>,
            lastRowNumber: Long = content.size.toLong(),
            direction: Sort.Direction = Sort.Direction.DESC,
        ) {
            when (direction) {
                Sort.Direction.ASC -> {
                    var no = 1L
                    content.forEach { it.no = no++ }
                }

                Sort.Direction.DESC -> {
                    var no = 1L
                    content.forEach { it.no = no-- }
                }
            }
        }
    }
}