package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.project.command.ProjectCommand
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import io.iqpizza6349.schemaplayground.sandbox.application.SandboxSchemaService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectCreateService(
    private val command: ProjectCommand,
    private val query: ProjectQuery,
    private val sandboxSchemaService: SandboxSchemaService
) {

    @Transactional
    fun createProject(name: String, dialect: DatabaseDialect) {
        if (query.existsByName(name)) {
            throw IllegalArgumentException("Project with name '$name' already exists")
        }

        val project = Project(
            name = name,
            targetDialect = dialect,
        )

        // 1. metadata에 프로젝트 저장
        command.save(project)

        // 2. sandbox에 스키마 생성
        sandboxSchemaService.createSchema(name)
    }
}