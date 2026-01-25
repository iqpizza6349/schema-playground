package io.iqpizza6349.schemaplayground.sandbox.query

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

@Component
class SchemaQueryImpl(
    @param:Qualifier("sandboxJdbcTemplate") private val jdbcTemplate: JdbcTemplate
) : SchemaQuery {

    override fun findTablesFromPublicSchema(): List<String> {
        return jdbcTemplate.queryForList(
            """
                SELECT TABLE_NAME
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = 'PUBLIC' 
            """.trimIndent(),
            String::class.java
        )
    }
}