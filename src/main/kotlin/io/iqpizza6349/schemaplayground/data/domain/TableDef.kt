package io.iqpizza6349.schemaplayground.data.domain

data class TableDef(
    val id: Long? = null,
    val projectId: Long,
    val name: String,
    val columns: List<ColumnDef> = emptyList(),
    val primaryKey: PrimaryKeyDef? = null,
    val uniqueConstraints: List<UniqueConstraintDef> = emptyList(),
    val indexes: List<IndexDef> = emptyList(),
) {
}