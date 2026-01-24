package io.iqpizza6349.schemaplayground.project.command

import io.iqpizza6349.schemaplayground.project.domain.Project

interface ProjectCommand {

    fun insert(project: Project): Project

    fun update(project: Project): Project

    fun save(project: Project): Project =
        if (project.isNew()) insert(project) else update(project)

    fun deleteById(id: Long)
}