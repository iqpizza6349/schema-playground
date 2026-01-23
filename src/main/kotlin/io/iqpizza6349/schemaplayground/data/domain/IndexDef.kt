package io.iqpizza6349.schemaplayground.data.domain

data class IndexDef(
    val name: String = "",
    val columnNamesStr: String = "",
    val unique: Boolean = false,
) {
    val columnNames: List<String>
        get() = if (columnNamesStr.isEmpty()) emptyList()
                else columnNamesStr.split(",").map { it.trim() }

    companion object {
        fun fromColumnNames(name: String, columns: List<String>, unique: Boolean = false): IndexDef {
            return IndexDef(name, columns.joinToString(","), unique)
        }
    }
}
