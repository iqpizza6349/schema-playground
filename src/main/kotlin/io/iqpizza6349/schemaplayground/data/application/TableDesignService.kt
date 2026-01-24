package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.stereotype.Service

@Service
class TableDesignService(
    private val createService: TableCreateService,
    private val retrieveService: TableRetrieveService,
    private val updateService: TableUpdateService,
    private val deleteService: TableDeleteService
) {

    // Create
    fun createTable(table: TableDef): TableDef {
        return createService.create(table)
    }

    // Read
    fun findById(id: Long): TableDef? {
        return retrieveService.findById(id)
    }

    fun getById(id: Long): TableDef {
        return retrieveService.getById(id)
    }

    fun findAllByProject(project: Project): List<TableDef> {
        return retrieveService.findAllByProject(project)
    }

    fun findByProjectAndName(project: Project, name: String): TableDef? {
        return retrieveService.findByProjectAndName(project, name)
    }

    fun existsByProjectIdAndName(projectId: Long, name: String): Boolean {
        return retrieveService.existsByProjectIdAndName(projectId, name)
    }

    // Update
    fun updateTable(table: TableDef): TableDef {
        return updateService.update(table)
    }

    // Delete
    fun deleteTable(tableId: Long) {
        deleteService.delete(tableId)
    }
}