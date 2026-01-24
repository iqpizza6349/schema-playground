package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class ColumnCommandImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : ColumnCommand {

    override fun insert(tableId: Long, column: ColumnDef): ColumnDef {
        jdbcTemplate.update(
            """
                INSERT INTO column_definition (table_id, name, logical_type, length, scale, nullable, default_value)
                VALUES (:table_id, :name, :logical_type, :length, :scale, :nullable, :default_value)
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
                put("logical_type", column.logicalType.name)
                put("length", column.length)
                put("scale", column.scale)
                put("nullable", column.nullable)
                put("default_value", column.defaultValue)
            }
        )
        return column
    }

    override fun update(column: ColumnDef) {
        jdbcTemplate.update(
            """
                UPDATE column_definition
                SET logical_type = :logical_type, length = :length, scale = :scale,
                    nullable = :nullable, default_value = :default_value
                WHERE name = :name
            """.trimIndent(),
            params {
                put("name", column.name)
                put("logical_type", column.logicalType.name)
                put("length", column.length)
                put("scale", column.scale)
                put("nullable", column.nullable)
                put("default_value", column.defaultValue)
            }
        )
    }

    override fun updateColumnName(tableId: Long, column: ColumnDef) {
        jdbcTemplate.update(
            """
                UPDATE column_definition
                SET name = :name
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
            }
        )
    }

    override fun delete(column: ColumnDef) {
        jdbcTemplate.update(
            """
                DELETE FROM column_definition
                WHERE name = :name
            """.trimIndent(),
            params {
                put("name", column.name)
            }
        )
    }

    override fun deleteByTableId(tableId: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM column_definition
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
            }
        )
    }
}
