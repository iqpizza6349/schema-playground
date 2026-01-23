package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef

abstract class AbstractDDLGenerator : DDLGenerator {

    override fun generateCreateTable(table: TableDef): String {
        val ddlBuilder = StringBuilder()
        ddlBuilder.append("CREATE TABLE IF NOT EXISTS ${table.name} (${System.lineSeparator()}")

        val columns = table.columns.map { column ->
            buildColumnDefinition(column)
        }

        val allDefinitions = mutableListOf<String>()
        allDefinitions.addAll(columns)

        if (table.primaryKey != null && table.primaryKey.columnNames.isNotEmpty()) {
            val pkColumns = table.primaryKey.columnNames.joinToString(", ")
            allDefinitions.add("\tCONSTRAINT ${table.name}_PK PRIMARY KEY ($pkColumns)")
        }

        // UK Index 를 입히는 건 고민해봐야할 듯
        table.uniqueConstraints.forEach { uk ->
            val ukColumns = uk.columnNames.joinToString(", ")
            val constraintName = uk.name ?: "UK_${table.name}_${uk.columnNames.joinToString("_")}"
            allDefinitions.add("\tCONSTRAINT $constraintName UNIQUE ($ukColumns)")
        }

        ddlBuilder.append(allDefinitions.joinToString(",${System.lineSeparator()}"))
        ddlBuilder.append("${System.lineSeparator()});")

        return ddlBuilder.toString()
    }

    private fun buildColumnDefinition(column: ColumnDef) : String {
        val ddlBuilder = StringBuilder()
        ddlBuilder.append("\t${column.name} ")
        ddlBuilder.append(mapLogicalType(column.logicalType, column.length, column.scale))

        if (!column.nullable) {
            ddlBuilder.append(" NOT NULL")
        }

        if (column.defaultValue != null) {
            ddlBuilder.append(" DEFAULT ${column.defaultValue}")
        }

        return ddlBuilder.toString()
    }

    override fun generateCreateIndex(table: TableDef): List<String> {
        return table.indexes.map { index ->
            val uniqueKeyword = if (index.unique) "UNIQUE" else ""
            val columns = index.columnNames.joinToString(", ")
            "CREATE ${uniqueKeyword} INDEX ${index.name} ON ${table.name} ($columns);"
        }
    }

    override fun generateDropTable(tableName: String): String {
        return "DROP TABLE IF EXISTS ${tableName};"
    }


}