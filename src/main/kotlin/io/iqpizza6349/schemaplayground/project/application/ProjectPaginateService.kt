package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort
import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import io.iqpizza6349.schemaplayground.project.query.ProjectRow
import org.springframework.stereotype.Service

@Service
class ProjectPaginateService(
    private val query: ProjectQuery
) {

    fun paginate(pageRequest: PageRequest): Page<ProjectRow> {
        return query.findAll(pageRequest)
    }
}