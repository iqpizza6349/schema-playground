package io.iqpizza6349.schemaplayground.app.jdbc.pagination

/**
 * 페이지 요청 정보
 * @param page 현재 페이지 (0-based)
 * @param size 페이지당 항목 수
 * @param sort 정렬 정보 (optional)
 */
data class PageRequest(
    val page: Int = 0,
    val size: Int = DEFAULT_SIZE,
    val sort: Sort? = null
) {
    init {
        require(page >= 0) { "Page must be >= 0" }
        require(size > 0) { "Size must be > 0" }
        require(size <= MAX_SIZE) { "Size must be <= $MAX_SIZE" }
    }

    val offset: Long get() = (page * size).toLong()

    companion object {
        const val DEFAULT_SIZE = 20
        const val MAX_SIZE = 100

        fun of(page: Int, size: Int): PageRequest = PageRequest(page, size)

        fun of(page: Int, size: Int, sort: Sort): PageRequest = PageRequest(page, size, sort)

        fun first(size: Int = DEFAULT_SIZE): PageRequest = PageRequest(0, size)
    }
}
