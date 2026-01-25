package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.project.command.ProjectCommand
import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectQuery
import io.iqpizza6349.schemaplayground.project.query.ProjectRow
import java.util.concurrent.atomic.AtomicLong

class FakeProjectRepository : ProjectCommand, ProjectQuery {

    private val storage = mutableMapOf<Long, Project>()
    private val idSequence = AtomicLong(1)

    fun clear() {
        storage.clear()
        idSequence.set(1)
    }

    fun addProject(project: Project): Project {
        val id = project.id ?: idSequence.getAndIncrement()
        val savedProject = project.copy(id = id)
        storage[id] = savedProject
        return savedProject
    }

    // ProjectCommand implementation

    override fun insert(project: Project): Project {
        val id = idSequence.getAndIncrement()
        val savedProject = project.copy(id = id)
        storage[id] = savedProject
        return savedProject
    }

    override fun update(project: Project): Project {
        val id = project.id ?: throw IllegalArgumentException("Project ID is required for update")
        if (!storage.containsKey(id)) {
            throw IllegalArgumentException("Project with id $id does not exist")
        }
        storage[id] = project
        return project
    }

    override fun deleteById(id: Long) {
        storage.remove(id)
    }

    // ProjectQuery implementation

    override fun findByName(name: String): Project? {
        return storage.values.find { it.name == name }
    }

    override fun existsByName(name: String): Boolean {
        return storage.values.any { it.name == name }
    }

    override fun findById(id: Long): Project? {
        return storage[id]
    }

    override fun findAll(pageRequest: PageRequest): Page<ProjectRow> {
        return findAll(pageRequest, null)
    }

    override fun findAll(pageRequest: PageRequest, searchName: String?): Page<ProjectRow> {
        val filtered = if (searchName.isNullOrBlank()) {
            storage.values.toList()
        } else {
            storage.values.filter { it.name.contains(searchName, ignoreCase = true) }
        }

        val sorted = applySorting(filtered, pageRequest)
        val totalElements = sorted.size.toLong()
        val content = sorted
            .drop(pageRequest.offset.toInt())
            .take(pageRequest.size)
            .mapIndexed { index, project ->
                ProjectRow(
                    id = project.id!!,
                    name = project.name,
                    targetDialect = project.targetDialect.name
                ).apply {
                    no = totalElements - pageRequest.offset - index
                }
            }

        return Page(content, pageRequest, totalElements)
    }

    override fun existsById(id: Long): Boolean {
        return storage.containsKey(id)
    }

    private fun applySorting(projects: List<Project>, pageRequest: PageRequest): List<Project> {
        val sort = pageRequest.sort ?: return projects

        if (sort.orders.isEmpty()) return projects

        var result = projects.toList()
        for (order in sort.orders.reversed()) {
            result = when (order.property.lowercase()) {
                "id" -> if (order.direction == io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort.Direction.ASC) {
                    result.sortedBy { it.id }
                } else {
                    result.sortedByDescending { it.id }
                }
                "name" -> if (order.direction == io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort.Direction.ASC) {
                    result.sortedBy { it.name }
                } else {
                    result.sortedByDescending { it.name }
                }
                else -> result
            }
        }
        return result
    }
}
