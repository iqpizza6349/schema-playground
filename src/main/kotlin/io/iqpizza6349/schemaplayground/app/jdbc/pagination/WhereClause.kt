package io.iqpizza6349.schemaplayground.app.jdbc.pagination

/**
 * 동적 WHERE 절과 파라미터를 캡슐화
 */
data class WhereClause(
    val clause: String,
    val params: Map<String, Any?>
) {
    val hasCondition: Boolean get() = clause.isNotBlank()

    companion object {
        fun empty(): WhereClause = WhereClause("", emptyMap())

        fun of(clause: String, params: Map<String, Any?> = emptyMap()): WhereClause =
            WhereClause(clause, params)
    }
}

/**
 * WHERE 절 빌더
 */
class WhereClauseBuilder {
    private val conditions = mutableListOf<String>()
    private val params = mutableMapOf<String, Any?>()

    /**
     * 조건 추가 (값이 null이 아닐 때만)
     */
    fun condition(clause: String, paramName: String, value: Any?) {
        if (value != null) {
            conditions.add(clause)
            params[paramName] = value
        }
    }

    /**
     * 조건 추가 (항상)
     */
    fun condition(clause: String) {
        conditions.add(clause)
    }

    /**
     * 파라미터 추가
     */
    fun param(name: String, value: Any?) {
        params[name] = value
    }

    /**
     * LIKE 검색 조건 추가 (양쪽 % 자동 추가)
     */
    fun like(column: String, paramName: String, value: String?) {
        if (!value.isNullOrBlank()) {
            conditions.add("$column LIKE :$paramName")
            params[paramName] = "%$value%"
        }
    }

    /**
     * LIKE 검색 조건 추가 (시작 부분만)
     */
    fun likeStart(column: String, paramName: String, value: String?) {
        if (!value.isNullOrBlank()) {
            conditions.add("$column LIKE :$paramName")
            params[paramName] = "$value%"
        }
    }

    /**
     * 동등 조건 추가
     */
    fun eq(column: String, paramName: String, value: Any?) {
        if (value != null) {
            conditions.add("$column = :$paramName")
            params[paramName] = value
        }
    }

    /**
     * 부등 조건 추가
     */
    fun ne(column: String, paramName: String, value: Any?) {
        if (value != null) {
            conditions.add("$column <> :$paramName")
            params[paramName] = value
        }
    }

    /**
     * IN 조건 추가
     */
    fun <T> inValues(column: String, paramName: String, values: Collection<T>?) {
        if (!values.isNullOrEmpty()) {
            conditions.add("$column IN (:$paramName)")
            params[paramName] = values
        }
    }

    /**
     * 크거나 같음 조건
     */
    fun gte(column: String, paramName: String, value: Any?) {
        if (value != null) {
            conditions.add("$column >= :$paramName")
            params[paramName] = value
        }
    }

    /**
     * 작거나 같음 조건
     */
    fun lte(column: String, paramName: String, value: Any?) {
        if (value != null) {
            conditions.add("$column <= :$paramName")
            params[paramName] = value
        }
    }

    /**
     * IS NULL 조건
     */
    fun isNull(column: String) {
        conditions.add("$column IS NULL")
    }

    /**
     * IS NOT NULL 조건
     */
    fun isNotNull(column: String) {
        conditions.add("$column IS NOT NULL")
    }

    fun build(): WhereClause {
        val clause = if (conditions.isEmpty()) {
            ""
        } else {
            "WHERE " + conditions.joinToString(" AND ")
        }
        return WhereClause(clause, params.toMap())
    }
}

/**
 * DSL 진입점
 */
inline fun whereClause(block: WhereClauseBuilder.() -> Unit): WhereClause =
    WhereClauseBuilder().apply(block).build()
