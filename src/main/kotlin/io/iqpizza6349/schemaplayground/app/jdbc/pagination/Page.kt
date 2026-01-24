package io.iqpizza6349.schemaplayground.app.jdbc.pagination

/**
 * 페이지네이션 결과
 * @param content 현재 페이지의 데이터 목록
 * @param pageRequest 요청된 페이지 정보
 * @param totalElements 전체 데이터 개수
 */
data class Page<T>(
    val content: List<T>,
    val pageRequest: PageRequest,
    val totalElements: Long
) {
    /** 전체 페이지 수 */
    val totalPages: Int
        get() = if (totalElements == 0L) 0
        else ((totalElements - 1) / pageRequest.size + 1).toInt()

    /** 현재 페이지 번호 (0-based) */
    val number: Int get() = pageRequest.page

    /** 페이지당 크기 */
    val size: Int get() = pageRequest.size

    /** 현재 페이지의 항목 수 */
    val numberOfElements: Int get() = content.size

    /** 현재 페이지의 마지막 행 번호 (1-based) */
    val lastRowNumber: Long
        get() = if (isEmpty) 0L else totalElements - (number * size)

    /** 첫 페이지 여부 */
    val isFirst: Boolean get() = number == 0

    /** 마지막 페이지 여부 */
    val isLast: Boolean get() = number >= totalPages - 1

    /** 다음 페이지 존재 여부 */
    val hasNext: Boolean get() = !isLast

    /** 이전 페이지 존재 여부 */
    val hasPrevious: Boolean get() = !isFirst

    /** 비어있는지 여부 */
    val isEmpty: Boolean get() = content.isEmpty()

    /** 내용이 있는지 여부 */
    val hasContent: Boolean get() = content.isNotEmpty()

    /** 다음 페이지 요청 생성 */
    fun nextPageRequest(): PageRequest? =
        if (hasNext) PageRequest(number + 1, size, pageRequest.sort) else null

    /** 이전 페이지 요청 생성 */
    fun previousPageRequest(): PageRequest? =
        if (hasPrevious) PageRequest(number - 1, size, pageRequest.sort) else null

    /** 내용 변환 */
    fun <R> map(converter: (T) -> R): Page<R> =
        Page(content.map(converter), pageRequest, totalElements)

    companion object {
        fun <T> empty(pageRequest: PageRequest = PageRequest.first()): Page<T> =
            Page(emptyList(), pageRequest, 0)

        fun <T> of(content: List<T>, pageRequest: PageRequest, totalElements: Long): Page<T> =
            Page(content, pageRequest, totalElements)
    }
}
