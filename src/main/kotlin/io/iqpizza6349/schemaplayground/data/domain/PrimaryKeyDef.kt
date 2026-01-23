package io.iqpizza6349.schemaplayground.data.domain

data class PrimaryKeyDef(
    val columnNamesStr: String = "",
) {
    val columnNames: List<String>
        get() = if (columnNamesStr.isEmpty()) emptyList()
                else columnNamesStr.split(",").map { it.trim() }

    companion object {
        fun fromColumnNames(columns: List<String>): PrimaryKeyDef {
            return PrimaryKeyDef(columns.joinToString(","))
        }
    }
}
