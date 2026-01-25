package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.data.command.UniqueConstraintCommand
import io.iqpizza6349.schemaplayground.data.domain.UniqueConstraintDef

class FakeUniqueConstraintCommand : UniqueConstraintCommand {

    private val storage = mutableMapOf<Long, MutableList<UniqueConstraintDef>>()

    fun clear() {
        storage.clear()
    }

    fun getUniqueConstraints(tableId: Long): List<UniqueConstraintDef> {
        return storage[tableId] ?: emptyList()
    }

    fun addUniqueConstraint(tableId: Long, uniqueConstraint: UniqueConstraintDef) {
        storage.getOrPut(tableId) { mutableListOf() }.add(uniqueConstraint)
    }

    override fun insert(tableId: Long, uniqueConstraint: UniqueConstraintDef): UniqueConstraintDef {
        storage.getOrPut(tableId) { mutableListOf() }.add(uniqueConstraint)
        return uniqueConstraint
    }

    override fun delete(tableId: Long, uniqueConstraint: UniqueConstraintDef) {
        storage[tableId]?.removeIf { it.name == uniqueConstraint.name }
    }

    override fun deleteByTableId(tableId: Long) {
        storage.remove(tableId)
    }
}
