package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.command.ColumnCommand
import io.iqpizza6349.schemaplayground.data.command.IndexCommand
import io.iqpizza6349.schemaplayground.data.command.TableCommand
import io.iqpizza6349.schemaplayground.data.command.UniqueConstraintCommand
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableDeleteService(
    private val tableCommand: TableCommand,
    private val tableQuery: TableQuery,
    private val columnCommand: ColumnCommand,
    private val uniqueConstraintCommand: UniqueConstraintCommand,
    private val indexCommand: IndexCommand
) {

    @Transactional
    fun delete(tableId: Long) {
        validateTableExists(tableId)
        deleteChildren(tableId)
        tableCommand.deleteById(tableId)
    }

    private fun validateTableExists(tableId: Long) {
        if (tableQuery.findById(tableId) == null) {
            throw IllegalArgumentException("Table not found: $tableId")
        }
    }

    private fun deleteChildren(tableId: Long) {
        columnCommand.deleteByTableId(tableId)
        uniqueConstraintCommand.deleteByTableId(tableId)
        indexCommand.deleteByTableId(tableId)
    }
}