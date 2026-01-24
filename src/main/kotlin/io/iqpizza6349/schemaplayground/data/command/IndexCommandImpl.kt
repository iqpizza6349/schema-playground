package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.data.domain.IndexDef
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class IndexCommandImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : IndexCommand {

    override fun insert(tableId: Long, index: IndexDef): IndexDef {
        jdbcTemplate.update(
            """
                INSERT INTO table_index (table_id, index_name, idx_column_names, is_unique)
                VALUES (:table_id, :name, :column_names, :is_unique)
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", index.name)
                put("column_names", index.columnNamesStr)
                put("is_unique", index.unique)
            }
        )
        return index
    }

    override fun delete(tableId: Long, index: IndexDef) {
        jdbcTemplate.update(
            """
                DELETE FROM table_index
                WHERE table_id = :table_id
                  AND index_name = :name
            """.trimIndent(),
            params {
                put("table_id", tableId)
                put("name", index.name)
            }
        )
    }

    override fun deleteByTableId(tableId: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM table_index
                WHERE table_id = :table_id
            """.trimIndent(),
            params {
                put("table_id", tableId)
            }
        )
    }
}
