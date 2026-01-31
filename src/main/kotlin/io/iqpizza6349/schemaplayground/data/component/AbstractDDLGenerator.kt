package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef

abstract class AbstractDDLGenerator : DDLGenerator {

    // 스키마 관련 메서드
    override fun generateCreateSchema(schemaName: String): String {
        return "CREATE SCHEMA IF NOT EXISTS $schemaName;"
    }

    override fun generateDropSchema(schemaName: String): String {
        return "DROP SCHEMA IF EXISTS $schemaName CASCADE;"
    }

    override fun generateSetSchema(schemaName: String): String {
        return "SET SCHEMA $schemaName;"
    }

    override fun generateCreateTable(table: TableDef, schemaName: String?): String {
        val qualifiedTableName = if (schemaName != null) "$schemaName.${table.name}" else table.name
        val ddlBuilder = StringBuilder()
        ddlBuilder.append("CREATE TABLE IF NOT EXISTS $qualifiedTableName (${System.lineSeparator()}")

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

    protected open fun buildColumnDefinition(column: ColumnDef) : String {
        val ddlBuilder = StringBuilder()
        ddlBuilder.append("\t${column.name} ")

        if (column.autoIncrement) {
            ddlBuilder.append(buildAutoIncrementType(column))
        } else {
            ddlBuilder.append(mapLogicalType(column.logicalType, column.length, column.scale))
        }

        if (!column.nullable) {
            ddlBuilder.append(" NOT NULL")
        }

        // autoIncrement가 true면 defaultValue 무시
        if (column.defaultValue != null && !column.autoIncrement) {
            ddlBuilder.append(" DEFAULT ${column.defaultValue}")
        }

        return ddlBuilder.toString()
    }

    protected open fun buildAutoIncrementType(column: ColumnDef): String {
        // 기본 구현: 일반 타입 반환 (서브클래스에서 오버라이드)
        return mapLogicalType(column.logicalType, column.length, column.scale)
    }

    override fun generateCreateIndex(table: TableDef, schemaName: String?): List<String> {
        val qualifiedTableName = if (schemaName != null) "$schemaName.${table.name}" else table.name
        return table.indexes.map { index ->
            val uniqueKeyword = if (index.unique) "UNIQUE" else ""
            val columns = index.columnNames.joinToString(", ")
            "CREATE ${uniqueKeyword} INDEX ${index.name} ON $qualifiedTableName ($columns);"
        }
    }

    override fun generateDropTable(tableName: String, schemaName: String?): String {
        val qualifiedTableName = if (schemaName != null) "$schemaName.$tableName" else tableName
        return "DROP TABLE IF EXISTS $qualifiedTableName;"
    }


}