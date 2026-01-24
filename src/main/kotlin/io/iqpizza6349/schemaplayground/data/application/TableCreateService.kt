package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.command.TableCommand
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableCreateService(
    private val tableCommand: TableCommand,
    private val tableQuery: TableQuery,
    private val projectQuery: ProjectQuery
) {

    @Transactional
    fun create(projectId: Long, tableName: String): TableDef {
        validateProjectExists(projectId)
        validateTableNameUnique(projectId, tableName)

        val table = TableDef(
            projectId = projectId,
            name = tableName
        )
        return tableCommand.saveAggregate(table)
    }

    private fun validateProjectExists(projectId: Long) {
        if (!projectQuery.existsById(projectId)) {
            throw IllegalArgumentException("Project not found: $projectId")
        }
    }

    private fun validateTableNameUnique(projectId: Long, name: String) {
        if (tableQuery.existsByProjectIdAndName(projectId, name)) {
            throw IllegalArgumentException("Table already exists: $name")
        }
    }
}