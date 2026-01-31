package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.IndexDef
import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.data.domain.PrimaryKeyDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.domain.UniqueConstraintDef

data class CreateTableRequest(
    val projectId: Long,
    val name: String
)

data class UpdateTableRequest(
    val columns: List<ColumnRequest> = emptyList(),
    val primaryKey: PrimaryKeyRequest? = null,
    val uniqueConstraints: List<UniqueConstraintRequest> = emptyList(),
    val indexes: List<IndexRequest> = emptyList()
) {
    fun toTableDef(existing: TableDef): TableDef {
        return existing.copy(
            columns = columns.map { it.toDomain() },
            primaryKey = primaryKey?.toDomain(),
            uniqueConstraints = uniqueConstraints.map { it.toDomain() },
            indexes = indexes.map { it.toDomain() }
        )
    }
}

data class ColumnRequest(
    val name: String,
    val logicalType: LogicalType,
    val length: Int? = null,
    val scale: Int? = null,
    val nullable: Boolean = true,
    val defaultValue: String? = null,
    val autoIncrement: Boolean = false,
    val ordinal: Int = 0
) {
    fun toDomain(): ColumnDef = ColumnDef(
        name = name,
        logicalType = logicalType,
        length = length,
        scale = scale,
        nullable = nullable,
        defaultValue = defaultValue,
        autoIncrement = autoIncrement,
        ordinal = ordinal
    )
}

data class PrimaryKeyRequest(
    val columnNames: List<String> = emptyList()
) {
    fun toDomain(): PrimaryKeyDef = PrimaryKeyDef.fromColumnNames(columnNames)
}

data class UniqueConstraintRequest(
    val name: String? = null,
    val columnNames: List<String> = emptyList()
) {
    fun toDomain(): UniqueConstraintDef = UniqueConstraintDef.fromColumnNames(name, columnNames)
}

data class IndexRequest(
    val name: String,
    val columnNames: List<String> = emptyList(),
    val unique: Boolean = false
) {
    fun toDomain(): IndexDef = IndexDef.fromColumnNames(name, columnNames, unique)
}
