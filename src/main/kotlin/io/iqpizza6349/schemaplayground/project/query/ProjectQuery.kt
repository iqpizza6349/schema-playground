package io.iqpizza6349.schemaplayground.project.query

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.project.domain.Project

interface ProjectQuery {

    fun findByName(name: String): Project?

    fun existsByName(name: String): Boolean

    fun findById(id: Long): Project?

    fun findAll(pageRequest: PageRequest): Page<ProjectRow>

    fun findAll(pageRequest: PageRequest, searchName: String?): Page<ProjectRow>

    fun existsById(id: Long): Boolean

}