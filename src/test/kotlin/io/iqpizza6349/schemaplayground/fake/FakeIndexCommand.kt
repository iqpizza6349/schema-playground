package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.data.command.IndexCommand
import io.iqpizza6349.schemaplayground.data.domain.IndexDef

class FakeIndexCommand : IndexCommand {

    private val storage = mutableMapOf<Long, MutableList<IndexDef>>()

    fun clear() {
        storage.clear()
    }

    fun getIndexes(tableId: Long): List<IndexDef> {
        return storage[tableId] ?: emptyList()
    }

    fun addIndex(tableId: Long, index: IndexDef) {
        storage.getOrPut(tableId) { mutableListOf() }.add(index)
    }

    override fun insert(tableId: Long, index: IndexDef): IndexDef {
        storage.getOrPut(tableId) { mutableListOf() }.add(index)
        return index
    }

    override fun delete(tableId: Long, index: IndexDef) {
        storage[tableId]?.removeIf { it.name == index.name }
    }

    override fun deleteByTableId(tableId: Long) {
        storage.remove(tableId)
    }
}
