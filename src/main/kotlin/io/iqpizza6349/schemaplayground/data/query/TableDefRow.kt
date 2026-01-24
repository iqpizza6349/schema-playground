package io.iqpizza6349.schemaplayground.data.query

import io.iqpizza6349.schemaplayground.data.domain.PrimaryKeyDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef

data class TableDefRow(
    val id: Long,
    val projectId: Long,
    val name: String,
    val pkColumnNames: String?
) {
    fun toDomain(): TableDef = TableDef(
        id = id,
        projectId = projectId,
        name = name,
        primaryKey = pkColumnNames?.let { PrimaryKeyDef.fromColumnNames(it.split(",")) }
    )
}
