package io.iqpizza6349.schemaplayground.sandbox

data class QueryResult(
    val columns: List<String> = emptyList(),
    val rows: List<Map<String, Any>> = emptyList(),
    val rowCount: Int = rows.size,
) {
    companion object {
        val EMPTY = QueryResult(
            columns = emptyList(),
            rows = emptyList(),
            rowCount = 0
        )
    }
}

data class UpdateResult(
    val affectedRows: Int = 0
)
