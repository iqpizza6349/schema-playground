package io.iqpizza6349.schemaplayground.project.domain

import io.iqpizza6349.schemaplayground.data.domain.TableDef

data class Project(
    val id: Long? = null,
    val name: String,
    val targetDialect: DatabaseDialect,
    val tables: List<TableDef> = emptyList()
)
