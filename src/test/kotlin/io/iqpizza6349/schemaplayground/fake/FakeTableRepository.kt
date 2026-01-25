package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.data.command.TableCommand
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import io.iqpizza6349.schemaplayground.project.domain.Project
import java.util.concurrent.atomic.AtomicLong

class FakeTableRepository : TableCommand, TableQuery {

    private val storage = mutableMapOf<Long, TableDef>()
    private val idSequence = AtomicLong(1)

    fun clear() {
        storage.clear()
        idSequence.set(1)
    }

    fun addTable(table: TableDef): TableDef {
        val id = table.id ?: idSequence.getAndIncrement()
        val savedTable = table.copy(id = id)
        storage[id] = savedTable
        return savedTable
    }

    // TableCommand implementation

    override fun insert(table: TableDef): TableDef {
        val id = idSequence.getAndIncrement()
        val savedTable = table.copy(id = id)
        storage[id] = savedTable
        return savedTable
    }

    override fun update(table: TableDef): TableDef {
        val id = table.id ?: throw IllegalArgumentException("Table ID is required for update")
        if (!storage.containsKey(id)) {
            throw IllegalArgumentException("Table with id $id does not exist")
        }
        storage[id] = table
        return table
    }

    override fun saveAggregate(table: TableDef): TableDef {
        return if (table.isNew()) {
            insert(table)
        } else {
            update(table)
        }
    }

    override fun updateByUniqueKey(table: TableDef) {
        val existing = storage.values.find {
            it.projectId == table.projectId && it.name == table.name
        }
        if (existing != null) {
            storage[existing.id!!] = table.copy(id = existing.id)
        }
    }

    override fun deleteById(id: Long) {
        storage.remove(id)
    }

    // TableQuery implementation

    override fun findAllByProject(projectId: Long): List<TableDef> {
        return storage.values.filter { it.projectId == projectId }
    }

    override fun findByProjectAndName(project: Project, name: String): TableDef? {
        return storage.values.find { it.projectId == project.id && it.name == name }
    }

    override fun findById(id: Long): TableDef? {
        return storage[id]
    }

    override fun existsByProjectIdAndName(projectId: Long, name: String): Boolean {
        return storage.values.any { it.projectId == projectId && it.name == name }
    }
}
