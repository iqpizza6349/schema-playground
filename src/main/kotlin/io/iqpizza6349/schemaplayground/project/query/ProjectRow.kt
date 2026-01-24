package io.iqpizza6349.schemaplayground.project.query

import io.iqpizza6349.schemaplayground.app.interfaces.PaginatedRow

data class ProjectRow(
    val id: Long,
    val name: String,
    val targetDialect: String,
) : PaginatedRow()
