package io.iqpizza6349.schemaplayground.app.jdbc.pagination

/**
 * 정렬 정보
 */
data class Sort(
    val orders: List<Order> = emptyList()
) {
    data class Order(
        val property: String,
        val direction: Direction = Direction.ASC
    ) {
        fun toSql(): String = "${property.toSnakeCase()} ${direction.name}"

        private fun String.toSnakeCase(): String =
            replace(Regex("([a-z])([A-Z])")) { "${it.groupValues[1]}_${it.groupValues[2]}" }
                .lowercase()
    }

    enum class Direction { ASC, DESC }

    fun toOrderByClause(): String {
        if (orders.isEmpty()) return ""
        return "ORDER BY ${orders.joinToString(", ") { it.toSql() }}"
    }

    companion object {
        fun by(vararg orders: Order): Sort = Sort(orders.toList())

        fun by(property: String, direction: Direction = Direction.ASC): Sort =
            Sort(listOf(Order(property, direction)))

        fun unsorted(): Sort = Sort(emptyList())
    }
}
