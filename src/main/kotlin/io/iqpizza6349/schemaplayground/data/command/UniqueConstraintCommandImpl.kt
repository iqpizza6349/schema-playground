package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.data.domain.UniqueConstraintDef
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class UniqueConstraintCommandImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : UniqueConstraintCommand {

    override fun insert(tableId: Long, uniqueConstraint: UniqueConstraintDef): UniqueConstraintDef {
        jdbcTemplate.update(
            """
                INSERT INTO unique_constraint_definition (table_id, name, column_names)
                VALUES (:table_id, :name, :column_names)
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", uniqueConstraint.name)
                put("column_names", uniqueConstraint.columnNamesStr)
            }
        )
        return uniqueConstraint
    }

    override fun delete(uniqueConstraint: UniqueConstraintDef) {
        jdbcTemplate.update(
            """
                DELETE FROM unique_constraint_definition
                WHERE name = :name
            """.trimIndent(),
            params {
                put("name", uniqueConstraint.name)
            }
        )
    }

    override fun deleteByTableId(tableId: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM unique_constraint_definition
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
            }
        )
    }
}
