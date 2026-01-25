package io.iqpizza6349.schemaplayground.sandbox.application

import io.iqpizza6349.schemaplayground.app.extension.sanitizeSchemaName
import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import io.iqpizza6349.schemaplayground.sandbox.command.SchemaCommand
import io.iqpizza6349.schemaplayground.sandbox.query.SchemaQuery
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class SchemaExecutorService(
    private val schemaCommand: SchemaCommand,
    private val schemaQuery: SchemaQuery,
    private val ddlGeneratorFactory: DDLGeneratorFactory,
    private val projectQuery: ProjectQuery,
    private val tableQuery: TableQuery,
    command: SchemaCommand,
    query: SchemaQuery
) {

    private val logger = LoggerFactory.getLogger(SchemaExecutorService::class.java)

    fun executeDDL(
        projectId: Long
    ) : List<String> {
        val project = projectQuery.findById(projectId)
            ?: throw NoSuchElementException("Project with id: $projectId")

        val tables = tableQuery.findAllByProject(projectId)
        if (tables.isEmpty()) {
            throw NoSuchElementException("No tables defined in this project")
        }

        // sandbox 는 H2 이므로
        val generator = ddlGeneratorFactory.getGenerator(DatabaseDialect.H2)
        val tablesCreated = mutableListOf<String>()

        try {
            val schemaName = sanitizeSchemaName(project.name)
            schemaCommand.execute(generator.generateCreateSchema(schemaName))
            schemaCommand.execute(generator.generateSetSchema(schemaName))

            tables.forEach { table ->
                try {
                    schemaCommand.execute(generator.generateDropTable(table.name))
                    logger.info("Dropped table is exists: ${table.name}")
                } catch (e: Exception) {
                    logger.debug("Table ${table.name} did not exist, continuing...")
                }

                val createTableDDL = generator.generateCreateTable(table)
                schemaCommand.execute(createTableDDL)
                logger.info("Created table: ${table.name}")
                tablesCreated.add(table.name)

                val indexes = generator.generateCreateIndex(table)
                indexes.forEach { indexDDL ->
                    schemaCommand.execute(indexDDL)
                    logger.info("Created index for table: ${table.name}")
                }
            }

            return tablesCreated
        } catch (e: Exception) {
            logger.error("Error while executing DDL", e)
            throw e
        }
    }

    fun resetSandbox() {
        val tables = schemaQuery.findTablesFromPublicSchema()

        tables.forEach { tableName ->
            schemaCommand.execute("DROP TABLE IF EXISTS $tableName")
            logger.info("Dropped table: $tableName")
        }
    }
}