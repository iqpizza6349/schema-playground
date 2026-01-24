package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.command.TableCommand
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableUpdateService(
    private val tableCommand: TableCommand,
    private val tableQuery: TableQuery
) {

    @Transactional
    fun update(table: TableDef): TableDef {
        validateTableExists(table.id)
        validateTableNameUniqueForUpdate(table)
        return tableCommand.saveAggregate(table)
    }

    private fun validateTableExists(tableId: Long?) {
        if (tableId == null) {
            throw IllegalArgumentException("Table ID is required for update")
        }
        if (tableQuery.findById(tableId) == null) {
            throw IllegalArgumentException("Table not found: $tableId")
        }
    }

    private fun validateTableNameUniqueForUpdate(table: TableDef) {
        val existingTable = tableQuery.existsByProjectIdAndName(table.projectId, table.name)
        if (existingTable) {
            val currentTable = tableQuery.findById(table.id!!)
            if (currentTable?.name != table.name) {
                throw IllegalArgumentException("Table name already exists: ${table.name}")
            }
        }
    }
}