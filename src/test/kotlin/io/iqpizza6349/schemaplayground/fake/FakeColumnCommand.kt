package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.data.command.ColumnCommand
import io.iqpizza6349.schemaplayground.data.domain.ColumnDef

class FakeColumnCommand : ColumnCommand {

    private val storage = mutableMapOf<Long, MutableList<ColumnDef>>()

    fun clear() {
        storage.clear()
    }

    fun getColumns(tableId: Long): List<ColumnDef> {
        return storage[tableId] ?: emptyList()
    }

    fun addColumn(tableId: Long, column: ColumnDef) {
        storage.getOrPut(tableId) { mutableListOf() }.add(column)
    }

    override fun insert(tableId: Long, column: ColumnDef): ColumnDef {
        storage.getOrPut(tableId) { mutableListOf() }.add(column)
        return column
    }

    override fun update(tableId: Long, column: ColumnDef) {
        val columns = storage[tableId] ?: return
        val index = columns.indexOfFirst { it.name == column.name }
        if (index >= 0) {
            columns[index] = column
        }
    }

    override fun updateColumnName(tableId: Long, column: ColumnDef) {
        // In tests, this behaves the same as update
        update(tableId, column)
    }

    override fun delete(tableId: Long, column: ColumnDef) {
        storage[tableId]?.removeIf { it.name == column.name }
    }

    override fun deleteByTableId(tableId: Long) {
        storage.remove(tableId)
    }
}
