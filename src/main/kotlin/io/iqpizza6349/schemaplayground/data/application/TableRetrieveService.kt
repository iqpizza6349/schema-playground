package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.query.TableQuery
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TableRetrieveService(
    private val tableQuery: TableQuery
) {

    fun findById(id: Long): TableDef {
        return tableQuery.findById(id)
            ?: throw NoSuchElementException("Table with id $id does not exist")
    }

    fun getById(id: Long): TableDef {
        return tableQuery.findById(id)
            ?: throw NoSuchElementException("Table not found: $id")
    }

    fun findAllByProject(projectId: Long): List<TableDef> {
        return tableQuery.findAllByProject(projectId)
    }

    fun findByProjectAndName(project: Project, name: String): TableDef? {
        return tableQuery.findByProjectAndName(project, name)
    }

    fun existsByProjectIdAndName(projectId: Long, name: String): Boolean {
        return tableQuery.existsByProjectIdAndName(projectId, name)
    }
}