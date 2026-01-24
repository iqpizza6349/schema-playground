package io.iqpizza6349.schemaplayground.data.query

import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.project.domain.Project

interface TableQuery {

    fun findAllByProject(project: Project): List<TableDef>

    fun findByProjectAndName(project: Project, name: String): TableDef?

    fun findById(id: Long): TableDef?

    fun existsByProjectIdAndName(projectId: Long, name: String): Boolean
}