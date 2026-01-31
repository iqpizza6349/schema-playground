package io.iqpizza6349.schemaplayground.data.domain

data class ColumnDef(
    val name: String,
    val logicalType: LogicalType,
    val length: Int? = null,
    val scale: Int? = null,
    val nullable: Boolean = true,
    val defaultValue: String? = null,
    val autoIncrement: Boolean = false,
    val ordinal: Int = 0
)
