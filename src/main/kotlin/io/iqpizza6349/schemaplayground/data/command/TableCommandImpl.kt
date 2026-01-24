package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.app.jdbc.insertAndReturnKey
import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.data.command.strategy.TablePersistStrategy
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class TableCommandImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate,
    private val persistStrategy: TablePersistStrategy
) : TableCommand {

    override fun insert(table: TableDef): TableDef {
        val generatedId = jdbcTemplate.insertAndReturnKey(
            """
                INSERT INTO table_definition (project_id, name)
                VALUES (:project_id, :name)
            """.trimIndent(),
            params {
                put("project_id", table.projectId)
                put("name", table.name)
            }
        )
        return table.copy(id = generatedId)
    }

    override fun update(table: TableDef): TableDef {
        jdbcTemplate.update(
            """
                UPDATE table_definition
                SET name = :name, pk_column_names = :pk_column_names
                WHERE id = :id
            """.trimIndent(),
            params {
                put("name", table.name)
                put("pk_column_names", table.primaryKey?.columnNames?.joinToString(","))
                put("id", table.id)
            }
        )
        return table
    }

    override fun updateByUniqueKey(table: TableDef) {
        jdbcTemplate.update(
            """
                UPDATE table_definition
                SET pk_column_names = :pk_column_names
                WHERE project_id = :project_id
                  AND name = :name
            """.trimIndent(),
            params {
                put("pk_column_names", table.primaryKey?.columnNames?.joinToString(","))
                put("project_id", table.projectId)
                put("name", table.name)
            }
        )
    }

    override fun deleteById(id: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM table_definition
                WHERE id = :id
            """.trimIndent(),
            params {
                put("id", id)
            }
        )
    }

    override fun saveAggregate(table: TableDef): TableDef {
        val saved = save(table)
        val tableId = saved.id ?: throw IllegalStateException("Table ID is null after save")
        persistStrategy.persistChildren(tableId, saved)
        return saved
    }
}