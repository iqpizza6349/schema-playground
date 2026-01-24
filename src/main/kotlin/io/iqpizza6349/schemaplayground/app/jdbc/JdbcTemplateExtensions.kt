package io.iqpizza6349.schemaplayground.app.jdbc

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PaginationExecutor
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.WhereClause
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.support.GeneratedKeyHolder

/**
 * 단일 객체 조회 (결과가 없으면 null 반환)
 */
inline fun <reified T : Any> NamedParameterJdbcTemplate.queryForObjectOrNull(
    sql: String,
    params: Map<String, Any?> = emptyMap(),
    rowMapper: RowMapper<T>
) : T? {
    return try {
        this.queryForObject(sql, params, rowMapper)
    } catch (e: EmptyResultDataAccessException) {
        null
    }
}

/**
 * data class 자동 매핑으로 단일 객체 조회
 */
inline fun <reified T : Any> NamedParameterJdbcTemplate.queryForDataClass(
    sql: String,
    params: Map<String, Any?> = emptyMap()
) : T? {
    return this.queryForObject(sql, params, DataClassRowMapper.create<T>())
}

/**
 * data class 자동 매핑으로 목록 조회
 */
inline fun <reified T : Any> NamedParameterJdbcTemplate.queryListForDataClass(
    sql: String,
    params: Map<String, Any?> = emptyMap()
) : List<T> {
    return this.query(sql, params, DataClassRowMapper.create<T>())
}

/**
 * params 를 DSL 스타일로 구성
 */
inline fun params(block: MutableMap<String, Any?>.() -> Unit) : Map<String, Any?> {
    return mutableMapOf<String, Any?>().apply(block)
}

/**
 * INSERT 후 AUTO_INCREMENT로 생성된 키를 반환
 */
fun NamedParameterJdbcTemplate.insertAndReturnKey(
    sql: String,
    params: Map<String, Any?>,
    keyColumnName: String = "id"
): Long {
    val keyHolder = GeneratedKeyHolder()
    val paramSource = MapSqlParameterSource(params)

    this.update(sql, paramSource, keyHolder, arrayOf(keyColumnName))

    return keyHolder.key?.toLong()
        ?: throw IllegalStateException("Failed to retrieve generated key")
}

/**
 * 커스텀 쿼리 페이지네이션
 *
 * @param pageRequest 페이지 요청 정보
 * @param countQuery 전체 개수 조회 쿼리 제공 함수 (whereClause를 받아서 쿼리 반환)
 * @param fetchQuery 페이지 데이터 조회 쿼리 제공 함수 (whereClause, orderBy, limit, offset을 받아서 쿼리 반환)
 * @param whereClause 동적 WHERE 조건 생성 함수
 * @param baseParams 기본 파라미터
 */
inline fun <reified T : Any> NamedParameterJdbcTemplate.queryPageCustom(
    pageRequest: PageRequest,
    noinline countQuery: (whereClause: String) -> String,
    noinline fetchQuery: (whereClause: String, orderBy: String, limit: Long, offset: Long) -> String,
    noinline whereClause: () -> WhereClause = { WhereClause.empty() },
    baseParams: Map<String, Any?> = emptyMap()
): Page<T> {
    return PaginationExecutor.create<T>(this).execute(
        pageRequest = pageRequest,
        countQuery = countQuery,
        fetchQuery = fetchQuery,
        whereClause = whereClause,
        baseParams = baseParams
    )
}
