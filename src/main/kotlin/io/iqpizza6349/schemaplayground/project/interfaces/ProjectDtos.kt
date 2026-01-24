package io.iqpizza6349.schemaplayground.project.interfaces

import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect

data class CreateProjectRequest(
    val name: String,
    val targetDialect: DatabaseDialect,
)
