package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.project.command.ProjectCommand
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import org.springframework.stereotype.Service

@Service
class ProjectCreateService(
    private val command: ProjectCommand,
    private val query: ProjectQuery
) {

    fun createProject(name: String, dialect: DatabaseDialect) {
        if (query.existsByName(name)) {
            throw IllegalArgumentException("Project with name '$name' already exists")
        }

        val project = Project(
            name = name,
            targetDialect = dialect,
        )

        command.save(project)
    }
}