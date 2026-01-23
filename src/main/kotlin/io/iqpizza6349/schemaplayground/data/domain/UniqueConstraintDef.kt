package io.iqpizza6349.schemaplayground.data.domain

data class UniqueConstraintDef(
    val name: String? = null,
    val columnNamesStr: String = ""
) {
    val columnNames: List<String>
        get() = if (columnNamesStr.isEmpty()) emptyList()
                else columnNamesStr.split(",").map { it.trim() }

    companion object {
        fun fromColumnNames(name: String?, columns: List<String>) : UniqueConstraintDef {
            return UniqueConstraintDef(name, columns.joinToString(","))
        }
    }
}
