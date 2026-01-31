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
                INSERT INTO table_column (table_id, name, logical_type, column_length, column_scale, is_nullable, default_value, auto_increment, ordinal)
                VALUES (:table_id, :name, :logical_type, :length, :scale, :nullable, :default_value, :auto_increment, :ordinal)
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
                put("logical_type", column.logicalType.name)
                put("length", column.length)
                put("scale", column.scale)
                put("nullable", column.nullable)
                put("default_value", column.defaultValue)
                put("auto_increment", column.autoIncrement)
                put("ordinal", column.ordinal)
            }
        )
        return column
    }

    override fun update(tableId: Long, column: ColumnDef) {
        jdbcTemplate.update(
            """
                UPDATE table_column
                SET logical_type = :logical_type, column_length = :length, column_scale = :scale,
                    is_nullable = :nullable, default_value = :default_value, auto_increment = :auto_increment
                WHERE table_id = :table_id
                  AND name = :name
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
                put("logical_type", column.logicalType.name)
                put("length", column.length)
                put("scale", column.scale)
                put("nullable", column.nullable)
                put("default_value", column.defaultValue)
                put("auto_increment", column.autoIncrement)
            }
        )
    }

    override fun updateColumnName(tableId: Long, column: ColumnDef) {
        jdbcTemplate.update(
            """
                UPDATE table_column
                SET name = :name
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
            }
        )
    }

    override fun delete(tableId: Long, column: ColumnDef) {
        jdbcTemplate.update(
            """
                DELETE FROM table_column
                WHERE table_id = :table_id
                  AND name = :name
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", column.name)
            }
        )
    }

    override fun deleteByTableId(tableId: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM table_column
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
            }
        )
    }
}
