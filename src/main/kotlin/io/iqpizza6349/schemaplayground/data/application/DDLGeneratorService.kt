package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DDLGeneratorService(
    private val factory: DDLGeneratorFactory,
    private val tableQuery: TableQuery,
    private val projectQuery: ProjectQuery
) {

    @Transactional(readOnly = true)
    fun generateDDL(
        tableId: Long,
        dialect: DatabaseDialect
    ) : String {
        val table = tableQuery.findById(tableId)
            ?: throw NoSuchElementException("Table with ID $tableId not found")

        val generator = factory.getGenerator(dialect)
        val ddlBuilder = StringBuilder()

        ddlBuilder.append(generator.generateCreateTable(table))
        ddlBuilder.append("${System.lineSeparator()}${System.lineSeparator()}")

        val indexes = generator.generateCreateIndex(table)
        if (indexes.isNotEmpty()) {
            ddlBuilder.append(indexes.joinToString("${System.lineSeparator()}"))
            ddlBuilder.append("${System.lineSeparator()}")
        }

        return ddlBuilder.toString().trim()
    }

    @Transactional(readOnly = true)
    fun generateDDLForProject(
        projectId: Long,
        dialect: DatabaseDialect
    ) : String {
        val project = projectQuery.findById(projectId)
            ?: throw NoSuchElementException("Project with ID $projectId not found")

        val tables = tableQuery.findAllByProject(projectId)
        if (tables.isEmpty()) {
            return "-- No tables defined in this project"
        }

        val generator = factory.getGenerator(dialect)
        val ddlBuilder = StringBuilder()

        ddlBuilder.append("/* DDL for project: ${project.name} */${System.lineSeparator()}")
        ddlBuilder.append("/* Target dialect: ${dialect.name} */${System.lineSeparator()}${System.lineSeparator()}")

        tables.forEachIndexed { index, table ->
            ddlBuilder.append("/* Table: ${table.name} */${System.lineSeparator()}")
            ddlBuilder.append(generator.generateCreateTable(table))
            ddlBuilder.append("${System.lineSeparator()}${System.lineSeparator()}")

            val indexes = generator.generateCreateIndex(table)
            if (indexes.isNotEmpty()) {
                ddlBuilder.append(indexes.joinToString("${System.lineSeparator()}"))
                ddlBuilder.append("${System.lineSeparator()}")
            }

            if (index < tables.size - 1) {
                ddlBuilder.append("${System.lineSeparator()}")
            }
        }

        return ddlBuilder.toString().trim()
    }
}