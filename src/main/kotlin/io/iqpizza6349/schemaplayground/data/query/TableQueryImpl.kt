package io.iqpizza6349.schemaplayground.data.query

import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.app.jdbc.queryForDataClass
import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.IndexDef
import io.iqpizza6349.schemaplayground.data.domain.LogicalType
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

    override fun findAllByProject(projectId: Long): List<TableDef> {
        val tables = jdbcTemplate.query(
            """
                SELECT id, project_id, name, pk_column_names
                FROM table_definition
                WHERE project_id = :project_id
            """.trimIndent(),
            params { put("project_id", projectId) }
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
                SELECT name, logical_type, column_length, column_scale, is_nullable, default_value, auto_increment
                FROM table_column
                WHERE table_id = :table_id
                order by ordinal
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            ColumnDef(
                name = rs.getString("name"),
                logicalType = LogicalType.valueOf(rs.getString("logical_type")),
                length = rs.getObject("column_length") as? Int,
                scale = rs.getObject("column_scale") as? Int,
                nullable = rs.getBoolean("is_nullable"),
                defaultValue = rs.getString("default_value"),
                autoIncrement = rs.getBoolean("auto_increment")
            )
        }
    }

    private fun findUniqueConstraintsByTableId(tableId: Long): List<UniqueConstraintDef> {
        return jdbcTemplate.query(
            """
                SELECT constraint_name, uk_column_names
                FROM table_unique_constraint
                WHERE table_id = :table_id
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            UniqueConstraintDef(
                name = rs.getString("constraint_name"),
                columnNamesStr = rs.getString("uk_column_names")
            )
        }
    }

    private fun findIndexesByTableId(tableId: Long): List<IndexDef> {
        return jdbcTemplate.query(
            """
                SELECT index_name, idx_column_names, is_unique
                FROM table_index
                WHERE table_id = :table_id
            """.trimIndent(),
            params { put("table_id", tableId) }
        ) { rs, _ ->
            IndexDef(
                name = rs.getString("index_name"),
                columnNamesStr = rs.getString("idx_column_names"),
                unique = rs.getBoolean("is_unique")
            )
        }
    }
}
