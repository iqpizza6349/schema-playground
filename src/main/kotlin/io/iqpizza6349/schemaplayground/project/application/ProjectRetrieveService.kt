package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import org.springframework.stereotype.Service

@Service
class ProjectRetrieveService(
    private val query: ProjectQuery
) {

    fun retrieveProject(id: Long): Project {
        return query.findById(id)
            ?: throw IllegalArgumentException("Project with id $id does not exist")
    }

    fun retrieveByName(name: String): Project {
        return query.findByName(name)
            ?: throw IllegalArgumentException("Project with name: $name does not exist")
    }

}