package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef

data class TableResponse(
    val id: Long?,
    val name: String,
    val columns: List<ColumnDef>,
    val primaryKey: PrimaryKeyResponse?,
    val uniqueConstraints: List<UniqueConstraintResponse>,
    val indexes: List<IndexResponse>
) {
    companion object {
        fun fromEntity(table: TableDef) : TableResponse {
            return TableResponse(
                id = table.id,
                name = table.name,
                columns = table.columns,
                primaryKey = table.primaryKey?.let {
                    PrimaryKeyResponse(it.columnNames)
                },
                uniqueConstraints = table.uniqueConstraints.map {
                    UniqueConstraintResponse(it.name, it.columnNames)
                },
                indexes = table.indexes.map {
                    IndexResponse(it.name, it.columnNames, it.unique)
                }
            )
        }
    }
}

data class PrimaryKeyResponse(
    val columnNames: List<String>
)

data class UniqueConstraintResponse(
    val name: String?,
    val columnNames: List<String>
)

data class IndexResponse(
    val name: String,
    val columnNames: List<String>,
    val unique: Boolean
)
