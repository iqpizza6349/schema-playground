package io.iqpizza6349.schemaplayground.data.query

import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.app.jdbc.queryForDataClass
import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.IndexDef
import io.iqpizza6349.schemaplayground.data.domain.PrimaryKeyDef
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import io.iqpizza6349.schemaplayground.data.domain.UniqueConstraintDef
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class TableQueryImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : TableQuery {

    override fun findAllByProject(project: Project): List<TableDef> {
        val tables = jdbcTemplate.query(
            """
                SELECT id, project_id, name, pk_column_names
                FROM table_definition
                WHERE project_id = :project_id
            """.trimIndent(),
            params { put("project_id", project.id) }
        ) { rs, _ ->
            TableDef(
                id = rs.getLong("id"),
                projectId = rs.getLong("project_id"),
                name = rs.getString("name"),
                primaryKey = rs.getString("pk_column_names")?.let { PrimaryKeyDef.fromColumnNames(it.split(",")) }
            )
        }

        return tables.map { table ->
            table.copy(
                columns = findColumnsByTableId(table.id!!),
                uniqueConstraints = findUniqueConstraintsByTableId(table.id),
                indexes = findIndexesByTableId(table.id)
            )
        }
    }

    override fun findByProjectAndName(project: Project, name: String): TableDef? {
        val table = jdbcTemplate.queryForDataClass<TableDefRow>(
            """
                SELECT id, project_id, name, pk_column_names
                FROM table_definition
                WHERE project_id = :project_id AND name = :name
            """.trimIndent(),
            params {
                put("project_id", project.id)
                put("name", name)
            }
        ) ?: return null

        return table.toDomain().copy(
            columns = findColumnsByTableId(table.id),
            uniqueConstraints = findUniqueConstraintsByTableId(table.id),
            indexes = findIndexesByTableId(table.id)
        )
    }

    override fun findById(id: Long): TableDef? {
        val table = jdbcTemplate.queryForDataClass<TableDefRow>(
            """
                SELECT id, project_id, name, pk_column_names
                FROM table_definition
                WHERE id = :id
            """.trimIndent(),
            params { put("id", id) }
        ) ?: return null

        return table.toDomain().copy(
            columns = findColumnsByTableId(table.id),
            uniqueConstraints = findUniqueConstraintsByTableId(table.id),
            indexes = findIndexesByTableId(table.id)
        )
    }

    override fun existsByProjectIdAndName(projectId: Long, name: String): Boolean {
        val count = jdbcTemplate.queryForObject(
            """
                SELECT COUNT(*)
                FROM table_definition
                WHERE project_id = :project_id AND name = :name
            """.trimIndent(),
            params {
                put("project_id", projectId)
                put("name", name)
            },
            Int::class.java
        ) ?: 0
        return count > 0
    }

    private fun findColumnsByTableId(tableId: Long): List<ColumnDef> {
        return jdbcTemplate.query(
            """
                SELECT name, logical_type, length, scale, nullable, default_value
                FROM column_definition
                WHERE table_id = :table_id
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            ColumnDef(
                name = rs.getString("name"),
                logicalType = io.iqpizza6349.schemaplayground.data.domain.LogicalType.valueOf(rs.getString("logical_type")),
                length = rs.getObject("length") as? Int,
                scale = rs.getObject("scale") as? Int,
                nullable = rs.getBoolean("nullable"),
                defaultValue = rs.getString("default_value")
            )
        }
    }

    private fun findUniqueConstraintsByTableId(tableId: Long): List<UniqueConstraintDef> {
        return jdbcTemplate.query(
            """
                SELECT name, column_names
                FROM unique_constraint_definition
                WHERE table_id = :table_id
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            UniqueConstraintDef(
                name = rs.getString("name"),
                columnNamesStr = rs.getString("column_names")
            )
        }
    }

    private fun findIndexesByTableId(tableId: Long): List<IndexDef> {
        return jdbcTemplate.query(
            """
                SELECT name, column_names, is_unique
                FROM index_definition
                WHERE table_id = :table_id
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            IndexDef(
                name = rs.getString("name"),
                columnNamesStr = rs.getString("column_names"),
                unique = rs.getBoolean("is_unique")
            )
        }
    }

    private data class TableDefRow(
        val id: Long,
        val projectId: Long,
        val name: String,
        val pkColumnNames: String?
    ) {
        fun toDomain(): TableDef = TableDef(
            id = id,
            projectId = projectId,
            name = name,
            primaryKey = pkColumnNames?.let { PrimaryKeyDef.fromColumnNames(it.split(",")) }
        )
    }
}
