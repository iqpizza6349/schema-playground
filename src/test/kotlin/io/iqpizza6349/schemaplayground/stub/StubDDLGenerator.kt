package io.iqpizza6349.schemaplayground.stub

import io.iqpizza6349.schemaplayground.data.component.DDLGenerator
import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.data.domain.TableDef

class StubDDLGenerator : DDLGenerator {

    var createSchemaResult: String = "CREATE SCHEMA IF NOT EXISTS test_schema;"
    var dropSchemaResult: String = "DROP SCHEMA IF EXISTS test_schema CASCADE;"
    var setSchemaResult: String = "SET SCHEMA test_schema;"
    var createTableResult: String = "CREATE TABLE test_table (id BIGINT PRIMARY KEY);"
    var createIndexResult: List<String> = emptyList()
    var dropTableResult: String = "DROP TABLE IF EXISTS test_table;"
    var logicalTypeMapping: Map<LogicalType, String> = mapOf(
        LogicalType.STRING to "VARCHAR(255)",
        LogicalType.INT to "INTEGER",
        LogicalType.LONG to "BIGINT",
        LogicalType.DECIMAL to "DECIMAL(10, 2)",
        LogicalType.DATE to "DATE",
        LogicalType.TIME to "TIME",
        LogicalType.TIMESTAMP to "TIMESTAMP",
        LogicalType.BOOLEAN to "BOOLEAN"
    )

    private val createTableResults = mutableMapOf<String, String>()
    private val createIndexResults = mutableMapOf<String, List<String>>()

    fun setCreateTableResultFor(tableName: String, result: String) {
        createTableResults[tableName] = result
    }

    fun setCreateIndexResultFor(tableName: String, result: List<String>) {
        createIndexResults[tableName] = result
    }

    fun reset() {
        createSchemaResult = "CREATE SCHEMA IF NOT EXISTS test_schema;"
        dropSchemaResult = "DROP SCHEMA IF EXISTS test_schema CASCADE;"
        setSchemaResult = "SET SCHEMA test_schema;"
        createTableResult = "CREATE TABLE test_table (id BIGINT PRIMARY KEY);"
        createIndexResult = emptyList()
        dropTableResult = "DROP TABLE IF EXISTS test_table;"
        createTableResults.clear()
        createIndexResults.clear()
    }

    override fun generateCreateSchema(schemaName: String): String {
        return createSchemaResult.replace("test_schema", schemaName)
    }

    override fun generateDropSchema(schemaName: String): String {
        return dropSchemaResult.replace("test_schema", schemaName)
    }

    override fun generateSetSchema(schemaName: String): String {
        return setSchemaResult.replace("test_schema", schemaName)
    }

    override fun generateCreateTable(table: TableDef, schemaName: String?): String {
        return createTableResults[table.name]
            ?: createTableResult.replace("test_table", table.name)
    }

    override fun generateCreateIndex(table: TableDef, schemaName: String?): List<String> {
        return createIndexResults[table.name] ?: createIndexResult
    }

    override fun generateDropTable(tableName: String, schemaName: String?): String {
        return dropTableResult.replace("test_table", tableName)
    }

    override fun mapLogicalType(logicalType: LogicalType, length: Int?, scale: Int?): String {
        return logicalTypeMapping[logicalType] ?: "VARCHAR(255)"
    }
}
