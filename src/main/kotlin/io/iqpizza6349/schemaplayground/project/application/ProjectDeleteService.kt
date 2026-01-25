package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.project.command.ProjectCommand
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import io.iqpizza6349.schemaplayground.sandbox.application.SandboxSchemaService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectDeleteService(
    private val command: ProjectCommand,
    private val query: ProjectQuery,
    private val sandboxSchemaService: SandboxSchemaService
) {

    @Transactional
    fun deleteById(id: Long) {
        // 버그 수정: 존재하지 않으면 예외
        if (!query.existsById(id)) {
            throw NoSuchElementException("Project with id $id not found")
        }

        // 프로젝트 이름 조회 (스키마 삭제용)
        val project = query.findById(id)
            ?: throw NoSuchElementException("Project with id $id not found")

        // 1. sandbox 스키마 삭제 (CASCADE로 하위 테이블 모두 삭제)
        sandboxSchemaService.dropSchema(project.name)

        // 2. metadata에서 프로젝트 삭제
        command.deleteById(id)
    }
}