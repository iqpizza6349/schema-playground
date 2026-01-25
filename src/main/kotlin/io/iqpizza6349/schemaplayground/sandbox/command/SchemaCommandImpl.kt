package io.iqpizza6349.schemaplayground.sandbox.command

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component

@Component
class SchemaCommandImpl(
    @param:Qualifier("sandboxJdbcTemplate") private val jdbcTemplate: JdbcTemplate
) : SchemaCommand {

    override fun execute(ddlScript: String) = jdbcTemplate.execute(ddlScript)

}