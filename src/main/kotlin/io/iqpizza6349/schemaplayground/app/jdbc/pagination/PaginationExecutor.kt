package io.iqpizza6349.schemaplayground.app.jdbc.pagination

import io.iqpizza6349.schemaplayground.app.jdbc.DataClassRowMapper
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate

/**
 * 페이지네이션 쿼리 실행기
 * count, fetch, whereClause 함수를 받아서 유연하게 동작
 */
class PaginationExecutor<T : Any>(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
    private val rowMapper: RowMapper<T>
) {
    /**
     * 페이지네이션 실행
     *
     * @param pageRequest 페이지 요청 정보
     * @param countQuery 전체 개수 조회 쿼리 제공 함수 (whereClause를 받아서 쿼리 반환)
     * @param fetchQuery 페이지 데이터 조회 쿼리 제공 함수 (whereClause, orderBy, limit, offset을 받아서 쿼리 반환)
     * @param whereClause 동적 WHERE 조건 생성 함수
     * @param baseParams 기본 파라미터
     */
    fun execute(
        pageRequest: PageRequest,
        countQuery: (whereClause: String) -> String,
        fetchQuery: (whereClause: String, orderBy: String, limit: Long, offset: Long) -> String,
        whereClause: () -> WhereClause = { WhereClause.empty() },
        baseParams: Map<String, Any?> = emptyMap()
    ): Page<T> {
        val where = whereClause()
        val allParams = baseParams + where.params + mapOf(
            "limit" to pageRequest.size.toLong(),
            "offset" to pageRequest.offset
        )

        // 1. Count 쿼리 실행
        val totalElements = jdbcTemplate.queryForObject(
            countQuery(where.clause),
            where.params + baseParams,
            Long::class.java
        ) ?: 0L

        // 빈 결과 조기 반환
        if (totalElements == 0L) {
            return Page.empty(pageRequest)
        }

        // 2. Fetch 쿼리 실행
        val orderBy = pageRequest.sort?.toOrderByClause() ?: ""
        val content = jdbcTemplate.query(
            fetchQuery(where.clause, orderBy, pageRequest.size.toLong(), pageRequest.offset),
            allParams,
            rowMapper
        )

        return Page(content, pageRequest, totalElements)
    }

    companion object {
        inline fun <reified T : Any> create(
            jdbcTemplate: NamedParameterJdbcTemplate
        ): PaginationExecutor<T> {
            return PaginationExecutor(jdbcTemplate, DataClassRowMapper.create<T>())
        }

        fun <T : Any> create(
            jdbcTemplate: NamedParameterJdbcTemplate,
            rowMapper: RowMapper<T>
        ): PaginationExecutor<T> {
            return PaginationExecutor(jdbcTemplate, rowMapper)
        }
    }
}
