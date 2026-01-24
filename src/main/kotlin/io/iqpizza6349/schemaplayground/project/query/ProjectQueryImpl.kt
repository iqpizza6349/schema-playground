package io.iqpizza6349.schemaplayground.project.query

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Page
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.whereClause
import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.app.jdbc.queryForDataClass
import io.iqpizza6349.schemaplayground.app.jdbc.queryPageCustom
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class ProjectQueryImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : ProjectQuery {

    companion object {
        private const val TABLE_NAME = "project"
        private const val SELECT_CLAUSE = "SELECT id, name, target_dialect FROM project"
    }

    override fun findByName(name: String): Project? {
        return jdbcTemplate.queryForDataClass<Project>(
            """
                SELECT id, name, target_dialect
                FROM project
                WHERE name = :name
            """.trimIndent(),
            params { put("name", name) }
        )
    }

    override fun existsByName(name: String): Boolean {
        val count = jdbcTemplate.queryForObject(
            """
                SELECT COUNT(*)
                FROM project
                WHERE name = :name
            """.trimIndent(),
            params { put("name", name) },
            Int::class.java
        ) ?: 0
        return count > 0
    }

    override fun findById(id: Long): Project? {
        return jdbcTemplate.queryForDataClass(
            """
                SELECT id, name, target_dialect
                FROM project
                WHERE id = :id
            """.trimIndent(),
            params { put("id", id) }
        )
    }

    override fun findAll(pageRequest: PageRequest): Page<ProjectRow> {
        return findAll(pageRequest, null)
    }

    override fun findAll(pageRequest: PageRequest, searchName: String?): Page<ProjectRow> {
        return jdbcTemplate.queryPageCustom<ProjectRow>(
            pageRequest = pageRequest,
            countQuery = { where ->
                "SELECT COUNT(*) FROM $TABLE_NAME $where"
            },
            fetchQuery = { where, orderBy, _, _ ->
                "$SELECT_CLAUSE $where $orderBy LIMIT :limit OFFSET :offset"
            },
            whereClause = {
                whereClause {
                    like("name", "searchName", searchName)
                }
            }
        )
    }

    override fun existsById(id: Long): Boolean {
        val count = jdbcTemplate.queryForObject(
            """
                SELECT COUNT(*)
                FROM project
                WHERE id = :id
            """.trimIndent(),
            params { put("id", id) },
            Int::class.java
        ) ?: 0
        return count > 0
    }
}