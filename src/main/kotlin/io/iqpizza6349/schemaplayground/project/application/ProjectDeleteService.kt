package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.project.command.ProjectCommand
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import org.springframework.stereotype.Service

@Service
class ProjectDeleteService(
    private val command: ProjectCommand,
    private val query: ProjectQuery
) {

    fun deleteById(id: Long) {
        if (query.existsById(id)) {
            throw NoSuchElementException("Project with id $id not found")
        }
        command.deleteById(id)
    }

}